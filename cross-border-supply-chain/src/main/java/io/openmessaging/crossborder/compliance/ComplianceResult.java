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

import java.util.ArrayList;
import java.util.List;

/**
 * 合规性检查结果。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class ComplianceResult {

    private boolean hsCodeValid = false;
    private boolean prohibitedItemChecked = false;
    private List<ComplianceViolation> violations = new ArrayList<>();

    /**
     * 判断是否通过合规性检查。
     *
     * @return 如果通过返回true，否则返回false
     */
    public boolean isCompliant() {
        return hsCodeValid && prohibitedItemChecked && violations.isEmpty();
    }

    /**
     * 获取关税编码是否有效的标志。
     *
     * @return 关税编码是否有效
     */
    public boolean isHsCodeValid() {
        return hsCodeValid;
    }

    /**
     * 设置关税编码是否有效的标志。
     *
     * @param hsCodeValid 关税编码是否有效
     */
    public void setHsCodeValid(boolean hsCodeValid) {
        this.hsCodeValid = hsCodeValid;
    }

    /**
     * 获取是否检查过禁运品的标志。
     *
     * @return 是否检查过禁运品
     */
    public boolean isProhibitedItemChecked() {
        return prohibitedItemChecked;
    }

    /**
     * 设置是否检查过禁运品的标志。
     *
     * @param prohibitedItemChecked 是否检查过禁运品
     */
    public void setProhibitedItemChecked(boolean prohibitedItemChecked) {
        this.prohibitedItemChecked = prohibitedItemChecked;
    }

    /**
     * 获取违规列表。
     *
     * @return 违规列表
     */
    public List<ComplianceViolation> getViolations() {
        return new ArrayList<>(violations);
    }

    /**
     * 添加违规项。
     *
     * @param violationType 违规类型
     * @param description 违规描述
     */
    public void addViolation(ComplianceViolationType violationType, String description) {
        violations.add(new ComplianceViolation(violationType, description));
    }

    /**
     * 合规性违规项。
     */
    public static class ComplianceViolation {

        private ComplianceViolationType violationType;
        private String description;

        /**
         * 构造合规性违规项。
         *
         * @param violationType 违规类型
         * @param description 违规描述
         */
        public ComplianceViolation(ComplianceViolationType violationType, String description) {
            this.violationType = violationType;
            this.description = description;
        }

        /**
         * 获取违规类型。
         *
         * @return 违规类型
         */
        public ComplianceViolationType getViolationType() {
            return violationType;
        }

        /**
         * 获取违规描述。
         *
         * @return 违规描述
         */
        public String getDescription() {
            return description;
        }
    }
}
