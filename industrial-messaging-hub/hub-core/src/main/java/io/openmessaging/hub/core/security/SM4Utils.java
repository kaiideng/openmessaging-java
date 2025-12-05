package io.openmessaging.hub.core.security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Base64;

/**
 * SM4加密工具类
 * 实现国密算法SM4的加密和解密功能
 */
public class SM4Utils {
    
    static {
        // 添加BouncyCastle安全提供者
        Security.addProvider(new BouncyCastleProvider());
    }
    
    private static final String ALGORITHM_NAME = "SM4";
    private static final String ALGORITHM_NAME_ECB_PADDING = "SM4/ECB/PKCS7Padding";
    private static final int KEY_SIZE = 128;
    
    /**
     * 生成SM4密钥
     * @return 生成的密钥
     * @throws Exception 生成密钥时发生的异常
     */
    public static byte[] generateKey() throws Exception {
        KeyGenerator kg = KeyGenerator.getInstance(ALGORITHM_NAME, "BC");
        kg.init(KEY_SIZE, new SecureRandom());
        SecretKey secretKey = kg.generateKey();
        return secretKey.getEncoded();
    }
    
    /**
     * SM4加密
     * @param data 待加密的数据
     * @param key 加密密钥
     * @return 加密后的数据（Base64编码）
     * @throws Exception 加密时发生的异常
     */
    public static String encrypt(byte[] data, byte[] key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_ECB_PADDING, "BC");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, ALGORITHM_NAME);
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
        byte[] encryptedData = cipher.doFinal(data);
        return Base64.getEncoder().encodeToString(encryptedData);
    }
    
    /**
     * SM4解密
     * @param encryptedData 待解密的数据（Base64编码）
     * @param key 解密密钥
     * @return 解密后的数据
     * @throws Exception 解密时发生的异常
     */
    public static byte[] decrypt(String encryptedData, byte[] key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_ECB_PADDING, "BC");
        SecretKeySpec secretKeySpec = new SecretKeySpec(key, ALGORITHM_NAME);
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
        byte[] decodedData = Base64.getDecoder().decode(encryptedData);
        return cipher.doFinal(decodedData);
    }
    
    /**
     * SM4加密（字符串输入）
     * @param data 待加密的字符串
     * @param key 加密密钥
     * @return 加密后的字符串（Base64编码）
     * @throws Exception 加密时发生的异常
     */
    public static String encryptString(String data, byte[] key) throws Exception {
        return encrypt(data.getBytes("UTF-8"), key);
    }
    
    /**
     * SM4解密（字符串输出）
     * @param encryptedData 待解密的字符串（Base64编码）
     * @param key 解密密钥
     * @return 解密后的字符串
     * @throws Exception 解密时发生的异常
     */
    public static String decryptString(String encryptedData, byte[] key) throws Exception {
        byte[] decryptedData = decrypt(encryptedData, key);
        return new String(decryptedData, "UTF-8");
    }
}