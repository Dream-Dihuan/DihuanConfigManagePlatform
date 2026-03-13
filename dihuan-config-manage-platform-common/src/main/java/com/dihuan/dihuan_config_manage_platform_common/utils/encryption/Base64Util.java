package com.dihuan.dihuan_config_manage_platform_common.utils.encryption;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Base64编码解码工具类
 * 
 * @author 迪幻
 */
public class Base64Util {

    /**
     * Base64编码
     * 
     * @param data 待编码数据
     * @return Base64编码后的字符串
     */
    public static String encode(String data) {
        if (data == null) {
            throw new IllegalArgumentException("数据不能为空");
        }
        return Base64.getEncoder().encodeToString(data.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Base64编码（字节数组）
     * 
     * @param data 待编码的字节数组
     * @return Base64编码后的字符串
     */
    public static String encode(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("数据不能为空");
        }
        return Base64.getEncoder().encodeToString(data);
    }

    /**
     * Base64解码
     * 
     * @param encodedData Base64编码的字符串
     * @return 解码后的原始字符串
     */
    public static String decode(String encodedData) {
        if (encodedData == null) {
            throw new IllegalArgumentException("编码数据不能为空");
        }
        byte[] decodedBytes = Base64.getDecoder().decode(encodedData);
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }

    /**
     * Base64解码（返回字节数组）
     * 
     * @param encodedData Base64编码的字符串
     * @return 解码后的字节数组
     */
    public static byte[] decodeToBytes(String encodedData) {
        if (encodedData == null) {
            throw new IllegalArgumentException("编码数据不能为空");
        }
        return Base64.getDecoder().decode(encodedData);
    }

    /**
     * URL安全的Base64编码
     * 
     * @param data 待编码数据
     * @return URL安全的Base64编码字符串
     */
    public static String encodeUrlSafe(String data) {
        if (data == null) {
            throw new IllegalArgumentException("数据不能为空");
        }
        return Base64.getUrlEncoder().encodeToString(data.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * URL安全的Base64编码（字节数组）
     * 
     * @param data 待编码的字节数组
     * @return URL安全的Base64编码字符串
     */
    public static String encodeUrlSafe(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("数据不能为空");
        }
        return Base64.getUrlEncoder().encodeToString(data);
    }

    /**
     * URL安全的Base64解码
     * 
     * @param encodedData URL安全的Base64编码字符串
     * @return 解码后的原始字符串
     */
    public static String decodeUrlSafe(String encodedData) {
        if (encodedData == null) {
            throw new IllegalArgumentException("编码数据不能为空");
        }
        byte[] decodedBytes = Base64.getUrlDecoder().decode(encodedData);
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }

    /**
     * URL安全的Base64解码（返回字节数组）
     * 
     * @param encodedData URL安全的Base64编码字符串
     * @return 解码后的字节数组
     */
    public static byte[] decodeUrlSafeToBytes(String encodedData) {
        if (encodedData == null) {
            throw new IllegalArgumentException("编码数据不能为空");
        }
        return Base64.getUrlDecoder().decode(encodedData);
    }
}

