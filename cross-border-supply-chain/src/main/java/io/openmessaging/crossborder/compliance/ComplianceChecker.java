/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package io.openmessaging.crossborder.compliance;

import io.openmessaging.KeyValue;
import io.openmessaging.ServiceLifecycle;
import io.openmessaging.message.Message;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 海关合规校验器，负责验证关税编码和筛查禁运品。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class ComplianceChecker implements ServiceLifecycle {

    private KeyValue config;
    private Set<String> prohibitedItems;
    private Pattern hsCodePattern;
    private boolean started = false;

    /**
     * 初始化合规校验器。
     *
     * @param config 配置参数
     */
    public ComplianceChecker(KeyValue config) {
        this.config = config;
        initialize();
    }

    /**
     * 初始化禁运品列表和关税编码正则表达式。
     */
    private void initialize() {
        // 从配置中加载禁运品列表
        prohibitedItems = config.getStringSet("compliance.prohibited.items", 
                Set.of("weapon", "drug", "explosive", "poison"));

        // 关税编码正则表达式（通常为8-10位数字）
        String hsCodeRegex = config.getString("compliance.hs.code.regex", "^\\d{8,10}$");
        hsCodePattern = Pattern.compile(hsCodeRegex);
    }

    /**
     * 对消息进行合规性检查。
     *
     * @param message 要检查的消息
     * @return 合规性检查结果
     */
    public ComplianceResult checkCompliance(Message message) {
        if (!started) {
            throw new IllegalStateException("ComplianceChecker has not been started yet");
        }

        ComplianceResult result = new ComplianceResult();
        KeyValue properties = message.properties();

        // 检查关税编码
        String hsCode = properties.getString("hs_code", "");
        if (hsCode.isEmpty()) {
            result.addViolation(ComplianceViolationType.MISSING_HS_CODE, "关税编码不能为空");
        } else if (!hsCodePattern.matcher(hsCode).matches()) {
            result.addViolation(ComplianceViolationType.INVALID_HS_CODE, "关税编码格式不正确");
        } else {
            result.setHsCodeValid(true);
        }

        // 检查禁运品
        String productName = properties.getString("product_name", "");
        if (productName.isEmpty()) {
            result.addViolation(ComplianceViolationType.MISSING_PRODUCT_NAME, "产品名称不能为空");
        } else {
            boolean containsProhibitedItem = prohibitedItems.stream()
                    .anyMatch(item -> productName.toLowerCase().contains(item.toLowerCase()));
            if (containsProhibitedItem) {
                result.addViolation(ComplianceViolationType.PROHIBITED_ITEM, "产品包含禁运品");
            } else {
                result.setProhibitedItemChecked(true);
            }
        }

        // 检查其他合规性要求（可以根据实际需求添加）
        // 例如：检查产品价值、数量等

        return result;
    }

    /**
     * 启动合规校验器。
     */
    @Override
    public void start() {
        started = true;
        // 这里可以添加启动时的初始化逻辑，例如加载禁运品数据库等
    }

    /**
     * 停止合规校验器。
     */
    @Override
    public void stop() {
        started = false;
        // 这里可以添加停止时的清理逻辑，例如释放数据库连接等
    }

    /**
     * 获取当前服务状态。
     *
     * @return 服务状态
     */
    @Override
    public ServiceLifeState currentState() {
        return started ? ServiceLifeState.STARTED : ServiceLifeState.STOPPED;
    }
}
