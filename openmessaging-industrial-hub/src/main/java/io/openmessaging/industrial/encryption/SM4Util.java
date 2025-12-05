package io.openmessaging.industrial.encryption;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Hex;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.Security;

/**
 * 国密算法SM4工具类，提供加密和解密功能
 * 支持ECB和CBC两种模式
 */
public class SM4Util {

    static {
        // 添加BouncyCastle安全提供者
        Security.addProvider(new BouncyCastleProvider());
    }

    /**
     * SM4算法名称
     */
    private static final String ALGORITHM_NAME = "SM4";

    /**
     * SM4算法/模式/填充方式
     */
    public static final String ALGORITHM_ECB_PKCS5PADDING = ALGORITHM_NAME + "/ECB/PKCS5Padding";
    public static final String ALGORITHM_CBC_PKCS5PADDING = ALGORITHM_NAME + "/CBC/PKCS5Padding";

    /**
     * 加密模式：ECB
     */
    public static final int MODE_ECB = 1;

    /**
     * 加密模式：CBC
     */
    public static final int MODE_CBC = 2;

    /**
     * SM4加密方法
     * 
     * @param plainText 明文数据
     * @param key        密钥（16字节）
     * @param mode       加密模式（ECB或CBC）
     * @param iv         初始化向量（CBC模式下需要16字节）
     * @return 加密后的密文（十六进制字符串）
     * @throws Exception 加密过程中可能出现的异常
     */
    public static String encrypt(String plainText, byte[] key, int mode, byte[] iv) throws Exception {
        if (plainText == null || plainText.isEmpty()) {
            throw new IllegalArgumentException("明文数据不能为空");
        }

        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("密钥必须是16字节");
        }

        String algorithm = getAlgorithm(mode);

        // 初始化Cipher
        Cipher cipher = Cipher.getInstance(algorithm, "BC");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, ALGORITHM_NAME);

        if (mode == MODE_CBC) {
            if (iv == null || iv.length != 16) {
                throw new IllegalArgumentException("CBC模式下初始化向量必须是16字节");
            }
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
        } else {
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
        }

        // 执行加密
        byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));

        // 将加密后的字节数组转换为十六进制字符串
        return Hex.toHexString(encryptedBytes);
    }

    /**
     * SM4解密方法
     * 
     * @param cipherText 密文数据（十六进制字符串）
     * @param key         密钥（16字节）
     * @param mode        加密模式（ECB或CBC）
     * @param iv          初始化向量（CBC模式下需要16字节）
     * @return 解密后的明文
     * @throws Exception 解密过程中可能出现的异常
     */
    public static String decrypt(String cipherText, byte[] key, int mode, byte[] iv) throws Exception {
        if (cipherText == null || cipherText.isEmpty()) {
            throw new IllegalArgumentException("密文数据不能为空");
        }

        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("密钥必须是16字节");
        }

        String algorithm = getAlgorithm(mode);

        // 将十六进制字符串转换为字节数组
        byte[] encryptedBytes = Hex.decode(cipherText);

        // 初始化Cipher
        Cipher cipher = Cipher.getInstance(algorithm, "BC");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, ALGORITHM_NAME);

        if (mode == MODE_CBC) {
            if (iv == null || iv.length != 16) {
                throw new IllegalArgumentException("CBC模式下初始化向量必须是16字节");
            }
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
        } else {
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
        }

        // 执行解密
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        // 将解密后的字节数组转换为字符串
        return new String(decryptedBytes, "UTF-8");
    }

    /**
     * 根据加密模式获取对应的算法名称
     * 
     * @param mode 加密模式
     * @return 算法名称
     * @throws IllegalArgumentException 如果加密模式无效
     */
    private static String getAlgorithm(int mode) {
        switch (mode) {
            case MODE_ECB:
                return ALGORITHM_ECB_PKCS5PADDING;
            case MODE_CBC:
                return ALGORITHM_CBC_PKCS5PADDING;
            default:
                throw new IllegalArgumentException("无效的加密模式：" + mode);
        }
    }

    /**
     * 生成随机的SM4密钥（16字节）
     * 
     * @return 随机密钥
     */
    public static byte[] generateRandomKey() {
        byte[] key = new byte[16];
        new java.security.SecureRandom().nextBytes(key);
        return key;
    }

    /**
     * 生成随机的初始化向量（16字节）
     * 
     * @return 随机初始化向量
     */
    public static byte[] generateRandomIV() {
        byte[] iv = new byte[16];
        new java.security.SecureRandom().nextBytes(iv);
        return iv;
    }
}
