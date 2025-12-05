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
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 国密SM4加密工具类
 * 实现SM4对称加密算法，支持ECB和CBC模式
 */
public class SM4Crypto {
    private static final String ALGORITHM_NAME = "SM4";
    private static final String ALGORITHM_NAME_ECB_PKCS5PADDING = "SM4/ECB/PKCS5Padding";
    private static final String ALGORITHM_NAME_CBC_PKCS5PADDING = "SM4/CBC/PKCS5Padding";
    private static final int DEFAULT_KEY_SIZE = 128;
    private static final byte[] DEFAULT_IV = new byte[16];

    static {
        // 初始化默认IV
        System.arraycopy("OpenMessagingSM4IV".getBytes(), 0, DEFAULT_IV, 0, 16);
    }

    /**
     * 生成SM4密钥
     *
     * @return 生成的密钥
     * @throws NoSuchAlgorithmException 如果不支持SM4算法
     */
    public static SecretKey generateKey() throws NoSuchAlgorithmException {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM_NAME);
        keyGenerator.init(DEFAULT_KEY_SIZE, new SecureRandom());
        return keyGenerator.generateKey();
    }

    /**
     * 从字节数组生成SM4密钥
     *
     * @param keyBytes 密钥字节数组
     * @return SM4密钥
     */
    public static SecretKey generateKey(byte[] keyBytes) {
        return new SecretKeySpec(keyBytes, ALGORITHM_NAME);
    }

    /**
     * 使用ECB模式加密数据
     *
     * @param data 待加密的数据
     * @param key  加密密钥
     * @return 加密后的数据（Base64编码）
     * @throws Exception 加密过程中发生的异常
     */
    public static String encryptECB(String data, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_ECB_PKCS5PADDING);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encrypted = cipher.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * 使用ECB模式解密数据
     *
     * @param encryptedData 加密后的数据（Base64编码）
     * @param key           解密密钥
     * @return 解密后的数据
     * @throws Exception 解密过程中发生的异常
     */
    public static String decryptECB(String encryptedData, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_ECB_PKCS5PADDING);
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
        return new String(decrypted);
    }

    /**
     * 使用CBC模式加密数据
     *
     * @param data 待加密的数据
     * @param key  加密密钥
     * @param iv   初始化向量
     * @return 加密后的数据（Base64编码）
     * @throws Exception 加密过程中发生的异常
     */
    public static String encryptCBC(String data, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_CBC_PKCS5PADDING);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, ivParameterSpec);
        byte[] encrypted = cipher.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(encrypted);
    }

    /**
     * 使用CBC模式解密数据
     *
     * @param encryptedData 加密后的数据（Base64编码）
     * @param key           解密密钥
     * @param iv            初始化向量
     * @return 解密后的数据
     * @throws Exception 解密过程中发生的异常
     */
    public static String decryptCBC(String encryptedData, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_CBC_PKCS5PADDING);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, key, ivParameterSpec);
        byte[] decrypted = cipher.doFinal(Base64.getDecoder().decode(encryptedData));
        return new String(decrypted);
    }

    /**
     * 使用默认IV和CBC模式加密数据
     *
     * @param data 待加密的数据
     * @param key  加密密钥
     * @return 加密后的数据（Base64编码）
     * @throws Exception 加密过程中发生的异常
     */
    public static String encryptCBC(String data, SecretKey key) throws Exception {
        return encryptCBC(data, key, DEFAULT_IV);
    }

    /**
     * 使用默认IV和CBC模式解密数据
     *
     * @param encryptedData 加密后的数据（Base64编码）
     * @param key           解密密钥
     * @return 解密后的数据
     * @throws Exception 解密过程中发生的异常
     */
    public static String decryptCBC(String encryptedData, SecretKey key) throws Exception {
        return decryptCBC(encryptedData, key, DEFAULT_IV);
    }

    /**
     * 加密字节数组（CBC模式）
     *
     * @param data 待加密的字节数组
     * @param key  加密密钥
     * @param iv   初始化向量
     * @return 加密后的字节数组
     * @throws Exception 加密过程中发生的异常
     */
    public static byte[] encryptCBC(byte[] data, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_CBC_PKCS5PADDING);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, ivParameterSpec);
        return cipher.doFinal(data);
    }

    /**
     * 解密字节数组（CBC模式）
     *
     * @param encryptedData 加密后的字节数组
     * @param key           解密密钥
     * @param iv            初始化向量
     * @return 解密后的字节数组
     * @throws Exception 解密过程中发生的异常
     */
    public static byte[] decryptCBC(byte[] encryptedData, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM_NAME_CBC_PKCS5PADDING);
        IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
        cipher.init(Cipher.DECRYPT_MODE, key, ivParameterSpec);
        return cipher.doFinal(encryptedData);
    }

    /**
     * 加密字节数组（默认IV和CBC模式）
     *
     * @param data 待加密的字节数组
     * @param key  加密密钥
     * @return 加密后的字节数组
     * @throws Exception 加密过程中发生的异常
     */
    public static byte[] encryptCBC(byte[] data, SecretKey key) throws Exception {
        return encryptCBC(data, key, DEFAULT_IV);
    }

    /**
     * 解密字节数组（默认IV和CBC模式）
     *
     * @param encryptedData 加密后的字节数组
     * @param key           解密密钥
     * @return 解密后的字节数组
     * @throws Exception 解密过程中发生的异常
     */
    public static byte[] decryptCBC(byte[] encryptedData, SecretKey key) throws Exception {
        return decryptCBC(encryptedData, key, DEFAULT_IV);
    }
}