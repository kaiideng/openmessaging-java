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

import io.openmessaging.KeyValue;
import io.openmessaging.ServiceLifecycle;
import io.openmessaging.message.Message;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 消息转码器，负责实现多语言消息自动转码功能。
 *
 * @version 1.0.0
 * @since 1.0.0
 */
public class MessageTranscoder implements ServiceLifecycle {

    private KeyValue config;
    private Map<String, Translator> translators = new ConcurrentHashMap<>();
    private boolean started = false;

    /**
     * 初始化消息转码器。
     *
     * @param config 配置参数
     */
    public MessageTranscoder(KeyValue config) {
        this.config = config;
        initializeTranslators();
    }

    /**
     * 初始化翻译器。
     */
    private void initializeTranslators() {
        // 从配置中加载支持的语言
        String[] supportedLanguages = config.getString("transcoding.supported.languages", "en,zh,ja,ko").split(",");

        // 初始化翻译器（这里使用默认的翻译器，实际应用中可以替换为更强大的翻译服务）
        DefaultTranslator defaultTranslator = new DefaultTranslator();
        for (String language : supportedLanguages) {
            translators.put(language.trim().toLowerCase(), defaultTranslator);
        }

        // 可以根据配置加载其他翻译器，例如Google翻译、百度翻译等
        String translatorType = config.getString("transcoding.translator.type", "default");
        if ("google".equals(translatorType)) {
            // 初始化Google翻译器
            GoogleTranslator googleTranslator = new GoogleTranslator(config);
            for (String language : supportedLanguages) {
                translators.put(language.trim().toLowerCase(), googleTranslator);
            }
        } else if ("baidu".equals(translatorType)) {
            // 初始化百度翻译器
            BaiduTranslator baiduTranslator = new BaiduTranslator(config);
            for (String language : supportedLanguages) {
                translators.put(language.trim().toLowerCase(), baiduTranslator);
            }
        }
    }

    /**
     * 将消息转码为目标语言。
     *
     * @param message 要转码的消息
     * @param targetLanguage 目标语言
     * @return 转码后的消息
     */
    public Message transcodeMessage(Message message, String targetLanguage) {
        if (!started) {
            throw new IllegalStateException("MessageTranscoder has not been started yet");
        }

        // 检查目标语言是否支持
        String normalizedTargetLanguage = targetLanguage.trim().toLowerCase();
        if (!translators.containsKey(normalizedTargetLanguage)) {
            throw new IllegalArgumentException("Unsupported target language: " + targetLanguage);
        }

        // 获取原始消息的语言
        KeyValue properties = message.properties();
        String originalLanguage = properties.getString("message_language", "en");
        String normalizedOriginalLanguage = originalLanguage.trim().toLowerCase();

        // 如果原始语言和目标语言相同，则不需要转码
        if (normalizedOriginalLanguage.equals(normalizedTargetLanguage)) {
            return message;
        }

        // 获取翻译器
        Translator translator = translators.get(normalizedTargetLanguage);

        // 翻译消息内容
        byte[] originalData = message.getData();
        String originalText = new String(originalData);
        String translatedText = translator.translate(originalText, normalizedOriginalLanguage, normalizedTargetLanguage);
        byte[] translatedData = translatedText.getBytes();

        // 创建转码后的消息
        Message translatedMessage = new DefaultMessage();
        translatedMessage.header().setQueueName(message.header().getQueueName());
        translatedMessage.header().setMessageId(message.header().getMessageId());

        // 复制所有属性
        KeyValue originalProperties = message.properties();
        KeyValue translatedProperties = translatedMessage.properties();
        for (String key : originalProperties.keySet()) {
            translatedProperties.put(key, originalProperties.getString(key));
        }

        // 更新消息语言属性
        translatedProperties.put("message_language", normalizedTargetLanguage);

        // 设置转码后的消息内容
        translatedMessage.setData(translatedData);

        return translatedMessage;
    }

    /**
     * 启动消息转码器。
     */
    @Override
    public void start() {
        started = true;
        // 这里可以添加启动时的初始化逻辑，例如连接翻译服务等
    }

    /**
     * 停止消息转码器。
     */
    @Override
    public void stop() {
        started = false;
        // 这里可以添加停止时的清理逻辑，例如断开翻译服务连接等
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
