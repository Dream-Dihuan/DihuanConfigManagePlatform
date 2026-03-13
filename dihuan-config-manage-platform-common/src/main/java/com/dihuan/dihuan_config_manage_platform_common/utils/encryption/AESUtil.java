package com.dihuan.dihuan_config_manage_platform_common.utils.encryption;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES加密解密工具类
 * 支持AES-128、AES-192、AES-256加密
 * 
 * @author 迪幻
 */
public class AESUtil {

    /**
     * 默认算法
     */
    private static final String ALGORITHM = "AES";

    /**
     * 默认加密模式
     */
    private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";

    /**
     * 默认密钥长度（128位）
     */
    private static final int KEY_LENGTH = 128;

    /**
     * 生成AES密钥
     * 
     * @return Base64编码的密钥字符串
     * @throws Exception 生成密钥异常
     */
    public static String generateKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        keyGenerator.init(KEY_LENGTH, new SecureRandom());
        SecretKey secretKey = keyGenerator.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    /**
     * 生成指定长度的AES密钥
     * 
     * @param keyLength 密钥长度（128、192、256）
     * @return Base64编码的密钥字符串
     * @throws Exception 生成密钥异常
     */
    public static String generateKey(int keyLength) throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ALGORITHM);
        keyGenerator.init(keyLength, new SecureRandom());
        SecretKey secretKey = keyGenerator.generateKey();
        return Base64.getEncoder().encodeToString(secretKey.getEncoded());
    }

    /**
     * AES加密
     * 
     * @param data 待加密数据
     * @param key Base64编码的密钥
     * @return Base64编码的加密结果
     * @throws Exception 加密异常
     */
    public static String encrypt(String data, String key) throws Exception {
        if (data == null || key == null) {
            throw new IllegalArgumentException("数据和密钥不能为空");
        }

        // 将Base64编码的密钥转换为SecretKeySpec
        byte[] keyBytes = Base64.getDecoder().decode(key);
        SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);

        // 创建Cipher对象并初始化
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

        // 执行加密
        byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));

        // 返回Base64编码的加密结果
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * AES解密
     * 
     * @param encryptedData Base64编码的加密数据
     * @param key Base64编码的密钥
     * @return 解密后的原始数据
     * @throws Exception 解密异常
     */
    public static String decrypt(String encryptedData, String key) throws Exception {
        if (encryptedData == null || key == null) {
            throw new IllegalArgumentException("加密数据和密钥不能为空");
        }

        // 将Base64编码的密钥转换为SecretKeySpec
        byte[] keyBytes = Base64.getDecoder().decode(key);
        SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);

        // 创建Cipher对象并初始化
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

        // 将Base64编码的加密数据解码
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);

        // 执行解密
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        // 返回解密后的原始数据
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    /**
     * 使用字符串密钥进行加密（自动生成符合长度的密钥）
     * 
     * @param data 待加密数据
     * @param keyStr 密钥字符串（将自动转换为符合要求的密钥）
     * @return Base64编码的加密结果
     * @throws Exception 加密异常
     */
    public static String encryptWithStringKey(String data, String keyStr) throws Exception {
        if (data == null || keyStr == null) {
            throw new IllegalArgumentException("数据和密钥不能为空");
        }

        // 将字符串密钥转换为固定长度的字节数组（16字节用于AES-128）
        byte[] keyBytes = keyStr.getBytes(StandardCharsets.UTF_8);
        byte[] fixedKeyBytes = new byte[16];
        System.arraycopy(keyBytes, 0, fixedKeyBytes, 0, Math.min(keyBytes.length, 16));
        
        // 如果密钥长度不足，用0填充
        for (int i = keyBytes.length; i < 16; i++) {
            fixedKeyBytes[i] = 0;
        }

        SecretKeySpec secretKeySpec = new SecretKeySpec(fixedKeyBytes, ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

        byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * 使用字符串密钥进行解密
     * 
     * @param encryptedData Base64编码的加密数据
     * @param keyStr 密钥字符串
     * @return 解密后的原始数据
     * @throws Exception 解密异常
     */
    public static String decryptWithStringKey(String encryptedData, String keyStr) throws Exception {
        if (encryptedData == null || keyStr == null) {
            throw new IllegalArgumentException("加密数据和密钥不能为空");
        }

        // 将字符串密钥转换为固定长度的字节数组（16字节用于AES-128）
        byte[] keyBytes = keyStr.getBytes(StandardCharsets.UTF_8);
        byte[] fixedKeyBytes = new byte[16];
        System.arraycopy(keyBytes, 0, fixedKeyBytes, 0, Math.min(keyBytes.length, 16));
        
        // 如果密钥长度不足，用0填充
        for (int i = keyBytes.length; i < 16; i++) {
            fixedKeyBytes[i] = 0;
        }

        SecretKeySpec secretKeySpec = new SecretKeySpec(fixedKeyBytes, ALGORITHM);
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}

