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

package io.openmessaging.government.security;

/**
 * 政务消息密级枚举类
 * 定义消息的分级涉密级别
 */
public enum MessageClassification {
    /**
     * 绝密级：最重要的国家秘密，泄露会使国家安全和利益遭受特别严重的损害
     */
    TOP_SECRET("TOP_SECRET", 1, "绝密"),

    /**
     * 机密级：重要的国家秘密，泄露会使国家安全和利益遭受严重的损害
     */
    SECRET("SECRET", 2, "机密"),

    /**
     * 秘密级：一般的国家秘密，泄露会使国家安全和利益遭受损害
     */
    CONFIDENTIAL("CONFIDENTIAL", 3, "秘密"),

    /**
     * 内部级：内部使用，不对外公开
     */
    INTERNAL("INTERNAL", 4, "内部"),

    /**
     * 公开级：可以公开的信息
     */
    PUBLIC("PUBLIC", 5, "公开");

    private final String code;
    private final int level;
    private final String description;

    MessageClassification(String code, int level, String description) {
        this.code = code;
        this.level = level;
        this.description = description;
    }

    /**
     * 获取密级代码
     *
     * @return 密级代码
     */
    public String getCode() {
        return code;
    }

    /**
     * 获取密级级别（数字越小，密级越高）
     *
     * @return 密级级别
     */
    public int getLevel() {
        return level;
    }

    /**
     * 获取密级描述
     *
     * @return 密级描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 根据密级代码获取密级枚举
     *
     * @param code 密级代码
     * @return 密级枚举，如果没有匹配的代码则返回null
     */
    public static MessageClassification fromCode(String code) {
        for (MessageClassification classification : values()) {
            if (classification.code.equalsIgnoreCase(code)) {
                return classification;
            }
        }
        return null;
    }

    /**
     * 根据密级级别获取密级枚举
     *
     * @param level 密级级别
     * @return 密级枚举，如果没有匹配的级别则返回null
     */
    public static MessageClassification fromLevel(int level) {
        for (MessageClassification classification : values()) {
            if (classification.level == level) {
                return classification;
            }
        }
        return null;
    }

    /**
     * 检查当前密级是否高于或等于目标密级
     *
     * @param target 目标密级
     * @return 如果当前密级高于或等于目标密级则返回true，否则返回false
     */
    public boolean isHigherOrEqual(MessageClassification target) {
        if (target == null) {
            return false;
        }
        return this.level <= target.level;
    }

    /**
     * 检查当前密级是否低于目标密级
     *
     * @param target 目标密级
     * @return 如果当前密级低于目标密级则返回true，否则返回false
     */
    public boolean isLower(MessageClassification target) {
        if (target == null) {
            return false;
        }
        return this.level > target.level;
    }
}