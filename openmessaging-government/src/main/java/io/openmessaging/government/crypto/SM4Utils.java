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

package io.openmessaging.government.crypto;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.Security;
import java.util.Base64;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

/**
 * 国密SM4加密工具类
 * 实现SM4算法的加密和解密功能
 */
public class SM4Utils {
    static {
        // 添加BouncyCastle作为安全提供者
        Security.addProvider(new BouncyCastleProvider());
    }

    /**
     * SM4算法名称
     */
    public static final String ALGORITHM_NAME = "SM4";

    /**
     * SM4算法名称-加密模式-填充模式
     * CBC模式，PKCS7填充
     */
    public static final String ALGORITHM_NAME_CBC_PADDING = "SM4/CBC/PKCS7Padding";

    /**
     * SM4算法密钥长度
     */
    public static final int KEY_SIZE = 128;

    /**
     * 加密
     *
     * @param key 密钥（16字节）
     * @param iv 初始化向量（16字节）
     * @param plainText 明文
     * @return 密文（Base64编码）
     * @throws Exception 加密异常
     */
    public static String encrypt(byte[] key, byte[] iv, String plainText) throws Exception {
        byte[] cipherText = encrypt(key, iv, plainText.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(cipherText);
    }

    /**
     * 加密
     *
     * @param key 密钥（16字节）
     * @param iv 初始化向量（16字节）
     * @param plainText 明文字节数组
     * @return 密文字节数组
     * @throws Exception 加密异常
     */
    public static byte[] encrypt(byte[] key, byte[] iv, byte[] plainText) throws Exception {
        validateKeyAndIv(key, iv);
        
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_CBC_PADDING, "BC");
        Key secretKey = new SecretKeySpec(key, ALGORITHM_NAME);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
        
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParameterSpec);
        return cipher.doFinal(plainText);
    }

    /**
     * 解密
     *
     * @param key 密钥（16字节）
     * @param iv 初始化向量（16字节）
     * @param cipherText 密文（Base64编码）
     * @return 明文
     * @throws Exception 解密异常
     */
    public static String decrypt(byte[] key, byte[] iv, String cipherText) throws Exception {
        byte[] plainText = decrypt(key, iv, Base64.getDecoder().decode(cipherText));
        return new String(plainText, StandardCharsets.UTF_8);
    }

    /**
     * 解密
     *
     * @param key 密钥（16字节）
     * @param iv 初始化向量（16字节）
     * @param cipherText 密文字节数组
     * @return 明文字节数组
     * @throws Exception 解密异常
     */
    public static byte[] decrypt(byte[] key, byte[] iv, byte[] cipherText) throws Exception {
        validateKeyAndIv(key, iv);
        
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_CBC_PADDING, "BC");
        Key secretKey = new SecretKeySpec(key, ALGORITHM_NAME);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
        
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec);
        return cipher.doFinal(cipherText);
    }

    /**
     * 生成随机密钥（16字节）
     *
     * @return 随机密钥
     */
    public static byte[] generateRandomKey() {
        byte[] key = new byte[16];
        new java.security.SecureRandom().nextBytes(key);
        return key;
    }

    /**
     * 生成随机初始化向量（16字节）
     *
     * @return 随机初始化向量
     */
    public static byte[] generateRandomIv() {
        byte[] iv = new byte[16];
        new java.security.SecureRandom().nextBytes(iv);
        return iv;
    }

    /**
     * 验证密钥和初始化向量的长度
     *
     * @param key 密钥
     * @param iv 初始化向量
     * @throws IllegalArgumentException 参数异常
     */
    private static void validateKeyAndIv(byte[] key, byte[] iv) {
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("SM4 key must be 16 bytes");
        }
        if (iv == null || iv.length != 16) {
            throw new IllegalArgumentException("SM4 IV must be 16 bytes");
        }
    }

    /**
     * 将密钥转换为Base64编码字符串
     *
     * @param key 密钥字节数组
     * @return Base64编码的密钥字符串
     */
    public static String keyToBase64(byte[] key) {
        return Base64.getEncoder().encodeToString(key);
    }

    /**
     * 将Base64编码的密钥字符串转换为字节数组
     *
     * @param keyBase64 Base64编码的密钥字符串
     * @return 密钥字节数组
     */
    public static byte[] base64ToKey(String keyBase64) {;
        return Base64.getDecoder().decode(keyBase64);
    }

    /**
     * 将初始化向量转换为Base64编码字符串
     *
     * @param iv 初始化向量字节数组
     * @return Base64编码的初始化向量字符串
     */
    public static String ivToBase64(byte[] iv) {
        return Base64.getEncoder().encodeToString(iv);
    }

    /**
     * 将Base64编码的初始化向量字符串转换为字节数组
     *
     * @param ivBase64 Base64编码的初始化向量字符串
     * @return 初始化向量字节数组
     */
    public static byte[] base64ToIv(String ivBase64) {;
        return Base64.getDecoder().decode(ivBase64);
    }
}