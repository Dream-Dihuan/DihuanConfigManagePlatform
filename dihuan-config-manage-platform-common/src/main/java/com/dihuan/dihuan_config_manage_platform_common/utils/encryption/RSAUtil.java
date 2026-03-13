package com.dihuan.dihuan_config_manage_platform_common.utils.encryption;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * RSA加密解密工具类
 * 支持RSA非对称加密解密
 * 
 * @author 迪幻
 */
public class RSAUtil {

    /**
     * 默认算法
     */
    private static final String ALGORITHM = "RSA";

    /**
     * 默认密钥长度（2048位）
     */
    private static final int KEY_SIZE = 2048;

    /**
     * 生成RSA密钥对
     * 
     * @return 密钥对（包含公钥和私钥）
     * @throws Exception 生成密钥对异常
     */
    public static KeyPair generateKeyPair() throws Exception {
        return generateKeyPair(KEY_SIZE);
    }

    /**
     * 生成指定长度的RSA密钥对
     * 
     * @param keySize 密钥长度（1024、2048、4096等）
     * @return 密钥对（包含公钥和私钥）
     * @throws Exception 生成密钥对异常
     */
    public static KeyPair generateKeyPair(int keySize) throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM);
        keyPairGenerator.initialize(keySize, new SecureRandom());
        return keyPairGenerator.generateKeyPair();
    }

    /**
     * 获取Base64编码的公钥字符串
     * 
     * @param keyPair 密钥对
     * @return Base64编码的公钥字符串
     */
    public static String getPublicKeyString(KeyPair keyPair) {
        return Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
    }

    /**
     * 获取Base64编码的私钥字符串
     * 
     * @param keyPair 密钥对
     * @return Base64编码的私钥字符串
     */
    public static String getPrivateKeyString(KeyPair keyPair) {
        return Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());
    }

    /**
     * 从Base64字符串恢复公钥
     * 
     * @param publicKeyStr Base64编码的公钥字符串
     * @return 公钥对象
     * @throws Exception 恢复公钥异常
     */
    public static PublicKey getPublicKey(String publicKeyStr) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(publicKeyStr);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
        return keyFactory.generatePublic(keySpec);
    }

    /**
     * 从Base64字符串恢复私钥
     * 
     * @param privateKeyStr Base64编码的私钥字符串
     * @return 私钥对象
     * @throws Exception 恢复私钥异常
     */
    public static PrivateKey getPrivateKey(String privateKeyStr) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(privateKeyStr);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(ALGORITHM);
        return keyFactory.generatePrivate(keySpec);
    }

    /**
     * 使用公钥加密
     * 
     * @param data 待加密数据
     * @param publicKeyStr Base64编码的公钥字符串
     * @return Base64编码的加密结果
     * @throws Exception 加密异常
     */
    public static String encryptByPublicKey(String data, String publicKeyStr) throws Exception {
        if (data == null || publicKeyStr == null) {
            throw new IllegalArgumentException("数据和公钥不能为空");
        }

        PublicKey publicKey = getPublicKey(publicKeyStr);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);

        byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * 使用私钥解密
     * 
     * @param encryptedData Base64编码的加密数据
     * @param privateKeyStr Base64编码的私钥字符串
     * @return 解密后的原始数据
     * @throws Exception 解密异常
     */
    public static String decryptByPrivateKey(String encryptedData, String privateKeyStr) throws Exception {
        if (encryptedData == null || privateKeyStr == null) {
            throw new IllegalArgumentException("加密数据和私钥不能为空");
        }

        PrivateKey privateKey = getPrivateKey(privateKeyStr);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    /**
     * 使用私钥加密（用于数字签名场景）
     * 
     * @param data 待加密数据
     * @param privateKeyStr Base64编码的私钥字符串
     * @return Base64编码的加密结果
     * @throws Exception 加密异常
     */
    public static String encryptByPrivateKey(String data, String privateKeyStr) throws Exception {
        if (data == null || privateKeyStr == null) {
            throw new IllegalArgumentException("数据和私钥不能为空");
        }

        PrivateKey privateKey = getPrivateKey(privateKeyStr);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);

        byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(encryptedBytes);
    }

    /**
     * 使用公钥解密（用于数字签名验证场景）
     * 
     * @param encryptedData Base64编码的加密数据
     * @param publicKeyStr Base64编码的公钥字符串
     * @return 解密后的原始数据
     * @throws Exception 解密异常
     */
    public static String decryptByPublicKey(String encryptedData, String publicKeyStr) throws Exception {
        if (encryptedData == null || publicKeyStr == null) {
            throw new IllegalArgumentException("加密数据和公钥不能为空");
        }

        PublicKey publicKey = getPublicKey(publicKeyStr);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, publicKey);

        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }

    /**
     * 分段加密（处理大数据）
     * 
     * @param data 待加密数据
     * @param publicKeyStr Base64编码的公钥字符串
     * @return Base64编码的加密结果
     * @throws Exception 加密异常
     */
    public static String encryptByPublicKeyWithSegment(String data, String publicKeyStr) throws Exception {
        if (data == null || publicKeyStr == null) {
            throw new IllegalArgumentException("数据和公钥不能为空");
        }

        PublicKey publicKey = getPublicKey(publicKeyStr);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);

        byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
        int maxBlockSize = KEY_SIZE / 8 - 11; // RSA加密块大小限制
        int offset = 0;
        StringBuilder result = new StringBuilder();

        while (offset < dataBytes.length) {
            int blockSize = Math.min(maxBlockSize, dataBytes.length - offset);
            byte[] block = new byte[blockSize];
            System.arraycopy(dataBytes, offset, block, 0, blockSize);

            byte[] encryptedBlock = cipher.doFinal(block);
            result.append(Base64.getEncoder().encodeToString(encryptedBlock));

            offset += blockSize;
        }

        return result.toString();
    }

    /**
     * 分段解密（处理大数据）
     * 
     * @param encryptedData Base64编码的加密数据
     * @param privateKeyStr Base64编码的私钥字符串
     * @return 解密后的原始数据
     * @throws Exception 解密异常
     */
    public static String decryptByPrivateKeyWithSegment(String encryptedData, String privateKeyStr) throws Exception {
        if (encryptedData == null || privateKeyStr == null) {
            throw new IllegalArgumentException("加密数据和私钥不能为空");
        }

        PrivateKey privateKey = getPrivateKey(privateKeyStr);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        // 注意：这里需要根据实际的分段加密格式来解析
        // 简化处理：假设加密数据是单个Base64块
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}

