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

package io.openmessaging.crossborder.transcoding;

import java.util.HashMap;
import java.util.Map;

/**
 * 默认翻译器实现，提供基本的翻译功能。
 * 注意：这只是一个示例实现，实际应用中应该替换为更强大的翻译服务。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class DefaultTranslator implements Translator {

    private Map<String, Map<String, String>> translationMap = new HashMap<>();

    /**
     * 构造默认翻译器。
     */
    public DefaultTranslator() {
        initializeTranslationMap();
    }

    /**
     * 初始化翻译映射表。
     */
    private void initializeTranslationMap() {
        // 初始化英文到中文的翻译
        Map<String, String> enToZh = new HashMap<>();
        enToZh.put("weapon", "武器");
        enToZh.put("drug", "毒品");
        enToZh.put("explosive", "爆炸物");
        enToZh.put("poison", "毒药");
        enToZh.put("electronics", "电子产品");
        enToZh.put("clothing", "服装");
        enToZh.put("toys", "玩具");
        translationMap.put("en-zh", enToZh);

        // 初始化中文到英文的翻译
        Map<String, String> zhToEn = new HashMap<>();
        zhToEn.put("武器", "weapon");
        zhToEn.put("毒品", "drug");
        zhToEn.put("爆炸物", "explosive");
        zhToEn.put("毒药", "poison");
        zhToEn.put("电子产品", "electronics");
        zhToEn.put("服装", "clothing");
        zhToEn.put("玩具", "toys");
        translationMap.put("zh-en", zhToEn);

        // 初始化英文到日文的翻译
        Map<String, String> enToJa = new HashMap<>();
        enToJa.put("weapon", "武器");
        enToJa.put("drug", "麻薬");
        enToJa.put("explosive", "爆発物");
        enToJa.put("poison", "毒物");
        enToJa.put("electronics", "電子製品");
        enToJa.put("clothing", "衣類");
        enToJa.put("toys", "おもちゃ");
        translationMap.put("en-ja", enToJa);

        // 可以根据需要添加更多语言对的翻译
    }

    /**
     * 将文本从源语言翻译为目标语言。
     *
     * @param text 要翻译的文本
     * @param sourceLanguage 源语言
     * @param targetLanguage 目标语言
     * @return 翻译后的文本
     */
    @Override
    public String translate(String text, String sourceLanguage, String targetLanguage) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        // 构建语言对
        String languagePair = sourceLanguage + "-" + targetLanguage;

        // 检查是否支持该语言对
        if (!translationMap.containsKey(languagePair)) {
            // 如果不支持，则返回原始文本
            return text;
        }

        // 获取翻译映射表
        Map<String, String> translations = translationMap.get(languagePair);

        // 尝试翻译文本
        if (translations.containsKey(text)) {
            return translations.get(text);
        }

        // 如果没有找到对应的翻译，则返回原始文本
        return text;
    }
}
