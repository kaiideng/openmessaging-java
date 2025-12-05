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

/**
 * 合规性违规类型枚举。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public enum ComplianceViolationType {

    /**
     * 缺少关税编码。
     */
    MISSING_HS_CODE,

    /**
     * 无效的关税编码。
     */
    INVALID_HS_CODE,

    /**
     * 缺少产品名称。
     */
    MISSING_PRODUCT_NAME,

    /**
     * 产品包含禁运品。
     */
    PROHIBITED_ITEM,

    /**
     * 产品价值超出限制。
     */
    PRODUCT_VALUE_EXCEEDS_LIMIT,

    /**
     * 产品数量超出限制。
     */
    PRODUCT_QUANTITY_EXCEEDS_LIMIT,

    /**
     * 其他合规性违规。
     */
    OTHER_VIOLATION
}
