package io.openmessaging.industrial.encryption;

import io.openmessaging.message.Message;
import io.openmessaging.message.Header;
import io.openmessaging.extension.ExtensionHeader;
import io.openmessaging.KeyValue;
import io.openmessaging.consumer.MessageReceipt;
import io.openmessaging.industrial.message.SecureMessage;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.codec.DecoderException;

/**
 * 消息加密服务类，负责将普通消息转换为加密的安全消息
 */
public class MessageEncryptionService {

    private final SM4Util sm4Util;
    private final byte[] globalKey;

    /**
     * 构造函数
     * 
     * @param globalKey 全局SM4加密密钥
     */
    public MessageEncryptionService(byte[] globalKey) {
        this.sm4Util = new SM4Util();
        this.globalKey = globalKey;
    }

    /**
     * 加密消息
     * 
     * @param message 原始消息
     * @param securityLevel 安全级别（绝密/机密/秘密）
     * @return 加密后的安全消息
     * @throws Exception 加密过程中可能出现的异常
     */
    public SecureMessage encryptMessage(Message message, String securityLevel) throws Exception {
        if (message == null) {
            throw new IllegalArgumentException("原始消息不能为空");
        }

        if (securityLevel == null || securityLevel.isEmpty()) {
            throw new IllegalArgumentException("安全级别不能为空");
        }

        // 将原始消息转换为字符串形式以便加密
        String messageContent = new String(message.getData());

        // 生成随机IV
        byte[] iv = SM4Util.generateRandomIV();

        // 使用SM4 CBC模式加密消息
        String encryptedContent = SM4Util.encrypt(messageContent, globalKey, SM4Util.MODE_CBC, iv);

        // 创建安全消息对象
        SecureMessage secureMessage = new SecureMessage();
        secureMessage.setOriginalMessageId(message.header().getMessageId());
        secureMessage.setEncryptedContent(encryptedContent);
        secureMessage.setIv(new String(Hex.encodeHex(iv)));
        secureMessage.setSecurityLevel(securityLevel);
        secureMessage.setEncryptionAlgorithm("SM4");
        secureMessage.setEncryptionMode("CBC");

        return secureMessage;
    }

    /**
     * 加密消息（字符串版本）
     * 
     * @param message 原始消息字符串
     * @param securityLevel 安全级别（绝密/机密/秘密）
     * @return 加密后的安全消息
     * @throws Exception 加密过程中可能出现的异常
     */
    public SecureMessage encryptMessage(String message, String securityLevel) throws Exception {
        if (message == null) {
            throw new IllegalArgumentException("原始消息不能为空");
        }

        if (securityLevel == null || securityLevel.isEmpty()) {
            throw new IllegalArgumentException("安全级别不能为空");
        }

        // 生成随机IV
        byte[] iv = SM4Util.generateRandomIV();

        // 使用SM4 CBC模式加密消息
        String encryptedContent = SM4Util.encrypt(message, globalKey, SM4Util.MODE_CBC, iv);

        // 创建安全消息对象
        SecureMessage secureMessage = new SecureMessage();
        secureMessage.setOriginalMessageId(java.util.UUID.randomUUID().toString());
        secureMessage.setEncryptedContent(encryptedContent);
        secureMessage.setIv(new String(Hex.encodeHex(iv)));
        secureMessage.setSecurityLevel(securityLevel);
        secureMessage.setEncryptionAlgorithm("SM4");
        secureMessage.setEncryptionMode("CBC");

        return secureMessage;
    }

    /**
     * 解密消息
     * 
     * @param secureMessage 加密的安全消息
     * @return 解密后的原始消息
     * @throws Exception 解密过程中可能出现的异常
     */
    public Message decryptMessage(SecureMessage secureMessage) throws Exception {
        if (secureMessage == null) {
            throw new IllegalArgumentException("安全消息不能为空");
        }

        if (secureMessage.getEncryptedContent() == null || secureMessage.getEncryptedContent().isEmpty()) {
            throw new IllegalArgumentException("加密内容不能为空");
        }

        if (secureMessage.getIv() == null || secureMessage.getIv().isEmpty()) {
            throw new IllegalArgumentException("初始化向量不能为空");
        }

        // 将十六进制的IV转换为字节数组
        byte[] iv = Hex.decodeHex(secureMessage.getIv().toCharArray());

        // 使用SM4 CBC模式解密消息
        String decryptedContent = SM4Util.decrypt(secureMessage.getEncryptedContent(), globalKey, SM4Util.MODE_CBC, iv);

        // 将解密后的字符串转换为Message对象
        // 这里直接返回一个Message实例，使用解密后的内容作为数据
        return new Message() {
            private Header header = new Header() {
                private String msgId = secureMessage.getOriginalMessageId();
                private String destination = "";
                private long bornTimestamp = System.currentTimeMillis();
                private String bornHost = "localhost";
                private short priority = 5;
                private short durability = 0;
                private int deliveryCount = 0;
                private short compression = 0;

                @Override
                public Header setDestination(String destination) {
                    this.destination = destination;
                    return this;
                }

                @Override
                public Header setMessageId(String messageId) {
                    this.msgId = messageId;
                    return this;
                }

                @Override
                public Header setBornTimestamp(long bornTimestamp) {
                    this.bornTimestamp = bornTimestamp;
                    return this;
                }

                @Override
                public Header setBornHost(String bornHost) {
                    this.bornHost = bornHost;
                    return this;
                }

                @Override
                public Header setPriority(short priority) {
                    this.priority = priority;
                    return this;
                }

                @Override
                public Header setDurability(short durability) {
                    this.durability = durability;
                    return this;
                }

                @Override
                public Header setDeliveryCount(int deliveryCount) {
                    this.deliveryCount = deliveryCount;
                    return this;
                }

                @Override
                public Header setCompression(short compression) {
                    this.compression = compression;
                    return this;
                }

                @Override
                public String getDestination() {
                    return destination;
                }

                @Override
                public String getMessageId() {
                    return msgId;
                }

                @Override
                public long getBornTimestamp() {
                    return bornTimestamp;
                }

                @Override
                public String getBornHost() {
                    return bornHost;
                }

                @Override
                public short getPriority() {
                    return priority;
                }

                @Override
                public short getDurability() {
                    return durability;
                }

                @Override
                public int getDeliveryCount() {
                    return deliveryCount;
                }

                @Override
                public short getCompression() {
                    return compression;
                }
            };

            private byte[] data = decryptedContent.getBytes();

            @Override
            public Header header() {
                return header;
            }

            @Override
            public ExtensionHeader extensionHeader() {
                return null;
            }

            @Override
            public KeyValue properties() {
                return null;
            }

            @Override
            public byte[] getData() {
                return data;
            }

            @Override
            public void setData(byte[] data) {
                this.data = data;
            }

            @Override
            public MessageReceipt getMessageReceipt() {
                return null;
            }
        };
    }

    /**
     * 将Message对象转换为字符串形式
     * 
     * @param message Message对象
     * @return 字符串形式的消息内容
     */
    private String convertMessageToString(Message message) {
        // 这里需要根据实际的Message实现来转换
        // 暂时实现一个简单的转换，将消息头和消息体拼接起来
        StringBuilder sb = new StringBuilder();
        sb.append("messageId:");
        sb.append(message.header().getMessageId());
        sb.append(';');
        sb.append("destination:");
        sb.append(message.header().getDestination());
        sb.append(';');
        sb.append("body:");
        sb.append(new String(message.getData()));
        
        return sb.toString();
    }

    /**
     * 将字符串转换为Message对象
     * 
     * @param messageContent 字符串形式的消息内容
     * @param messageId 消息ID
     * @return Message对象
     */
    private Message convertStringToMessage(String messageContent, String messageId) {
        // 这里需要根据实际的Message实现来转换
        // 暂时实现一个简单的转换，从字符串中解析出消息头和消息体
        // 注意：实际项目中应该使用更健壮的序列化/反序列化方式
        
        // 这里只是一个示例，实际项目中需要替换为真实的Message实现
        return new Message() {
            private Header header = new Header() {
                private String msgId = messageId;
                private String destination = parseField(messageContent, "topic") != null ? parseField(messageContent, "topic") : parseField(messageContent, "queue");
                private long bornTimestamp = System.currentTimeMillis();
                private String bornHost = "localhost";
                private short priority = 5;
                private short durability = 0;
                private int deliveryCount = 0;
                private short compression = 0;

                @Override
                public Header setDestination(String destination) {
                    this.destination = destination;
                    return this;
                }

                @Override
                public Header setMessageId(String messageId) {
                    this.msgId = messageId;
                    return this;
                }

                @Override
                public Header setBornTimestamp(long bornTimestamp) {
                    this.bornTimestamp = bornTimestamp;
                    return this;
                }

                @Override
                public Header setBornHost(String bornHost) {
                    this.bornHost = bornHost;
                    return this;
                }

                @Override
                public Header setPriority(short priority) {
                    this.priority = priority;
                    return this;
                }

                @Override
                public Header setDurability(short durability) {
                    this.durability = durability;
                    return this;
                }

                @Override
                public Header setDeliveryCount(int deliveryCount) {
                    this.deliveryCount = deliveryCount;
                    return this;
                }

                @Override
                public Header setCompression(short compression) {
                    this.compression = compression;
                    return this;
                }

                @Override
                public String getDestination() {
                    return destination;
                }

                @Override
                public String getMessageId() {
                    return msgId;
                }

                @Override
                public long getBornTimestamp() {
                    return bornTimestamp;
                }

                @Override
                public String getBornHost() {
                    return bornHost;
                }

                @Override
                public short getPriority() {
                    return priority;
                }

                @Override
                public short getDurability() {
                    return durability;
                }

                @Override
                public int getDeliveryCount() {
                    return deliveryCount;
                }

                @Override
                public short getCompression() {
                    return compression;
                }
            };

            private byte[] data;

            { 
                // 从messageContent中解析body
                String body = parseField(messageContent, "body");
                data = body != null ? body.getBytes() : new byte[0];
            }

            @Override
            public Header header() {
                return header;
            }

            @Override
            public ExtensionHeader extensionHeader() {
                return null;
            }

            @Override
            public KeyValue properties() {
                return null;
            }

            @Override
            public byte[] getData() {
                return data;
            }

            @Override
            public void setData(byte[] data) {
                this.data = data;
            }

            @Override
            public MessageReceipt getMessageReceipt() {
                return null;
            }
        };
    }

    /**
     * 从消息内容字符串中解析指定字段的值
     * 
     * @param messageContent 消息内容字符串
     * @param fieldName 字段名
     * @return 字段值，如果找不到则返回null
     */
    private String parseField(String messageContent, String fieldName) {
        if (messageContent == null || messageContent.isEmpty() || fieldName == null || fieldName.isEmpty()) {
            return null;
        }

        String prefix = fieldName + ":";
        int startIndex = messageContent.indexOf(prefix);
        if (startIndex == -1) {
            return null;
        }

        startIndex += prefix.length();
        int endIndex = messageContent.indexOf(';', startIndex);
        if (endIndex == -1) {
            endIndex = messageContent.length();
        }

        return messageContent.substring(startIndex, endIndex);
    }
}
