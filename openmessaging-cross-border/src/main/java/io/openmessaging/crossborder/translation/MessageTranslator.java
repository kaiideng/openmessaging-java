package io.openmessaging.crossborder.translation;

import io.openmessaging.crossborder.message.CrossBorderMessage;

import java.util.HashMap;
import java.util.Map;

/**
 * 多语言消息翻译器，用于将消息内容在不同语言之间进行转换
 */
public class MessageTranslator {
    
    // 支持的语言列表
    public enum Language {
        ENGLISH("en"),
        CHINESE("zh"),
        SPANISH("es"),
        FRENCH("fr"),
        GERMAN("de"),
        JAPANESE("ja"),
        KOREAN("ko");
        
        private String code;
        
        Language(String code) {
            this.code = code;
        }
        
        public String getCode() {
            return code;
        }
        
        public static Language fromCode(String code) {
            for (Language language : Language.values()) {
                if (language.code.equalsIgnoreCase(code)) {
                    return language;
                }
            }
            return ENGLISH; // 默认返回英语
        }
    }
    
    // 简单的翻译字典（实际项目中应该使用专业的翻译服务API）
    private static final Map<String, Map<String, String>> TRANSLATION_DICTIONARY = new HashMap<>();
    
    static {
        // 初始化英语到其他语言的翻译
        Map<String, String> enToZh = new HashMap<>();
        enToZh.put("Order Created", "订单已创建");
        enToZh.put("Order Shipped", "订单已发货");
        enToZh.put("Order In Transit", "订单运输中");
        enToZh.put("Order Customs Cleared", "订单已清关");
        enToZh.put("Order Delivered", "订单已送达");
        enToZh.put("Order Exception", "订单异常");
        enToZh.put("Customs Declaration", "海关申报");
        enToZh.put("Customs Inspection", "海关查验");
        enToZh.put("Logistics Update", "物流更新");
        enToZh.put("Prohibited Goods", "禁运品");
        enToZh.put("Invalid Tariff Code", "无效的关税编码");
        
        Map<String, String> zhToEn = new HashMap<>();
        zhToEn.put("订单已创建", "Order Created");
        zhToEn.put("订单已发货", "Order Shipped");
        zhToEn.put("订单运输中", "Order In Transit");
        zhToEn.put("订单已清关", "Order Customs Cleared");
        zhToEn.put("订单已送达", "Order Delivered");
        zhToEn.put("订单异常", "Order Exception");
        zhToEn.put("海关申报", "Customs Declaration");
        zhToEn.put("海关查验", "Customs Inspection");
        zhToEn.put("物流更新", "Logistics Update");
        zhToEn.put("禁运品", "Prohibited Goods");
        zhToEn.put("无效的关税编码", "Invalid Tariff Code");
        
        // 添加更多语言翻译...
        
        TRANSLATION_DICTIONARY.put("en-zh", enToZh);
        TRANSLATION_DICTIONARY.put("zh-en", zhToEn);
    }
    
    /**
     * 将消息内容从源语言翻译成目标语言
     * @param message 要翻译的消息
     * @param sourceLanguage 源语言
     * @param targetLanguage 目标语言
     * @return 翻译后的消息
     */
    public CrossBorderMessage translateMessage(
            CrossBorderMessage message,
            Language sourceLanguage,
            Language targetLanguage) {
        
        // 如果源语言和目标语言相同，直接返回原消息
        if (sourceLanguage == targetLanguage) {
            return message;
        }
        
        // 创建新的消息实例
        CrossBorderMessage translatedMessage = message;
        
        // 翻译消息类型
        String translatedMessageType = translateText(
                message.getMessageType().name().replace("_", " "),
                sourceLanguage,
                targetLanguage);
        
        // 翻译状态
        String translatedStatus = translateText(message.getStatus(), sourceLanguage, targetLanguage);
        
        // 翻译额外属性
        message.getExtraProperties().forEach((key, value) -> {
            String translatedValue = translateText(value, sourceLanguage, targetLanguage);
            translatedMessage.setExtraProperty(key, translatedValue);
        });
        
        // 设置翻译后的语言标识
        translatedMessage.setExtraProperty("originalLanguage", sourceLanguage.getCode());
        translatedMessage.setExtraProperty("translatedLanguage", targetLanguage.getCode());
        
        return translatedMessage;
    }
    
    /**
     * 翻译文本内容
     * @param text 要翻译的文本
     * @param sourceLanguage 源语言
     * @param targetLanguage 目标语言
     * @return 翻译后的文本
     */
    public String translateText(String text, Language sourceLanguage, Language targetLanguage) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        // 如果源语言和目标语言相同，直接返回原文本
        if (sourceLanguage == targetLanguage) {
            return text;
        }
        
        // 构建翻译键
        String translationKey = sourceLanguage.getCode() + "-" + targetLanguage.getCode();
        
        // 获取翻译字典
        Map<String, String> translationMap = TRANSLATION_DICTIONARY.get(translationKey);
        
        // 如果没有对应的翻译字典，返回原文本
        if (translationMap == null) {
            return text;
        }
        
        // 尝试翻译文本
        String translatedText = translationMap.get(text);
        
        // 如果没有找到对应的翻译，返回原文本
        return translatedText != null ? translatedText : text;
    }
    
    /**
     * 添加自定义翻译条目
     * @param sourceLanguage 源语言
     * @param targetLanguage 目标语言
     * @param originalText 原始文本
     * @param translatedText 翻译后的文本
     */
    public void addTranslation(
            Language sourceLanguage,
            Language targetLanguage,
            String originalText,
            String translatedText) {
        
        // 构建翻译键
        String translationKey = sourceLanguage.getCode() + "-" + targetLanguage.getCode();
        
        // 获取或创建翻译字典
        Map<String, String> translationMap = TRANSLATION_DICTIONARY.computeIfAbsent(
                translationKey, k -> new HashMap<>());
        
        // 添加翻译条目
        translationMap.put(originalText, translatedText);
    }
    
    /**
     * 批量添加自定义翻译条目
     * @param sourceLanguage 源语言
     * @param targetLanguage 目标语言
     * @param translations 翻译条目映射
     */
    public void addTranslations(
            Language sourceLanguage,
            Language targetLanguage,
            Map<String, String> translations) {
        
        // 构建翻译键
        String translationKey = sourceLanguage.getCode() + "-" + targetLanguage.getCode();
        
        // 获取或创建翻译字典
        Map<String, String> translationMap = TRANSLATION_DICTIONARY.computeIfAbsent(
                translationKey, k -> new HashMap<>());
        
        // 添加翻译条目
        translationMap.putAll(translations);
    }
}