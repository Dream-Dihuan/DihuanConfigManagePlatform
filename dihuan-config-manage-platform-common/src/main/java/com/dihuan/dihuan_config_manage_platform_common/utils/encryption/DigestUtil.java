package com.dihuan.dihuan_config_manage_platform_common.utils.encryption;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 摘要算法工具类
 * 支持MD5、SHA-1、SHA-256、SHA-512等摘要算法
 * 
 * @author 迪幻
 */
public class DigestUtil {

    /**
     * MD5算法名称
     */
    private static final String MD5 = "MD5";

    /**
     * SHA-1算法名称
     */
    private static final String SHA1 = "SHA-1";

    /**
     * SHA-256算法名称
     */
    private static final String SHA256 = "SHA-256";

    /**
     * SHA-512算法名称
     */
    private static final String SHA512 = "SHA-512";

    /**
     * MD5摘要
     * 
     * @param data 待摘要数据
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String md5(String data) throws NoSuchAlgorithmException {
        return digest(data, MD5);
    }

    /**
     * MD5摘要（带盐值）
     * 
     * @param data 待摘要数据
     * @param salt 盐值
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String md5WithSalt(String data, String salt) throws NoSuchAlgorithmException {
        return digest(data + salt, MD5);
    }

    /**
     * SHA-1摘要
     * 
     * @param data 待摘要数据
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String sha1(String data) throws NoSuchAlgorithmException {
        return digest(data, SHA1);
    }

    /**
     * SHA-1摘要（带盐值）
     * 
     * @param data 待摘要数据
     * @param salt 盐值
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String sha1WithSalt(String data, String salt) throws NoSuchAlgorithmException {
        return digest(data + salt, SHA1);
    }

    /**
     * SHA-256摘要
     * 
     * @param data 待摘要数据
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String sha256(String data) throws NoSuchAlgorithmException {
        return digest(data, SHA256);
    }

    /**
     * SHA-256摘要（带盐值）
     * 
     * @param data 待摘要数据
     * @param salt 盐值
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String sha256WithSalt(String data, String salt) throws NoSuchAlgorithmException {
        return digest(data + salt, SHA256);
    }

    /**
     * SHA-512摘要
     * 
     * @param data 待摘要数据
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String sha512(String data) throws NoSuchAlgorithmException {
        return digest(data, SHA512);
    }

    /**
     * SHA-512摘要（带盐值）
     * 
     * @param data 待摘要数据
     * @param salt 盐值
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String sha512WithSalt(String data, String salt) throws NoSuchAlgorithmException {
        return digest(data + salt, SHA512);
    }

    /**
     * 通用摘要方法
     * 
     * @param data 待摘要数据
     * @param algorithm 算法名称（MD5、SHA-1、SHA-256、SHA-512等）
     * @return 十六进制字符串形式的摘要结果
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static String digest(String data, String algorithm) throws NoSuchAlgorithmException {
        if (data == null) {
            throw new IllegalArgumentException("数据不能为空");
        }

        MessageDigest messageDigest = MessageDigest.getInstance(algorithm);
        byte[] digestBytes = messageDigest.digest(data.getBytes(StandardCharsets.UTF_8));

        // 转换为十六进制字符串
        return bytesToHex(digestBytes);
    }

    /**
     * 字节数组转十六进制字符串
     * 
     * @param bytes 字节数组
     * @return 十六进制字符串
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * 验证摘要
     * 
     * @param data 原始数据
     * @param digest 摘要值
     * @param algorithm 算法名称
     * @return 是否匹配
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static boolean verify(String data, String digest, String algorithm) throws NoSuchAlgorithmException {
        String calculatedDigest = digest(data, algorithm);
        return calculatedDigest.equalsIgnoreCase(digest);
    }

    /**
     * 验证MD5摘要
     * 
     * @param data 原始数据
     * @param digest 摘要值
     * @return 是否匹配
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static boolean verifyMd5(String data, String digest) throws NoSuchAlgorithmException {
        return verify(data, digest, MD5);
    }

    /**
     * 验证SHA-256摘要
     * 
     * @param data 原始数据
     * @param digest 摘要值
     * @return 是否匹配
     * @throws NoSuchAlgorithmException 算法不存在异常
     */
    public static boolean verifySha256(String data, String digest) throws NoSuchAlgorithmException {
        return verify(data, digest, SHA256);
    }
}

