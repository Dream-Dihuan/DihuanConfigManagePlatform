package com.dihuan.dihuan_config_manage_platform_common.utils.encryption;

import com.dihuan.dihuan_config_manage_platform_common.config.DihuanProperties;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 加密解密工具类统一入口
 * 提供便捷的加密解密方法封装
 * 
 * @author 迪幻
 */
@Component
public class EncryptionUtil {

    @Autowired
    private DihuanProperties dihuanProperties;

    /**
     * 从配置中读取的加密密钥
     */
    private static String encryptKey;

    /**
     * 初始化密钥（从配置中读取）
     */
    @PostConstruct
    public void init() {
        encryptKey = dihuanProperties.getEncryptKey();
        if (encryptKey == null || encryptKey.trim().isEmpty()) {
            throw new IllegalStateException("配置项 dihuan.encryptKey 不能为空，请在 application.yml 中配置");
        }
    }

    /**
     * 使用配置密钥进行AES加密
     * 
     * @param data 待加密数据
     * @return Base64编码的加密结果
     */
    public static String encrypt(String data) {
        if (encryptKey == null) {
            throw new IllegalStateException("加密密钥未初始化，请确保已配置 dihuan.encryptKey");
        }
        try {
            return AESUtil.encryptWithStringKey(data, encryptKey);
        } catch (Exception e) {
            throw new RuntimeException("加密失败", e);
        }
    }

    /**
     * 使用配置密钥进行AES解密
     * 
     * @param encryptedData Base64编码的加密数据
     * @return 解密后的原始数据
     */
    public static String decrypt(String encryptedData) {
        if (encryptKey == null) {
            throw new IllegalStateException("加密密钥未初始化，请确保已配置 dihuan.encryptKey");
        }
        try {
            return AESUtil.decryptWithStringKey(encryptedData, encryptKey);
        } catch (Exception e) {
            throw new RuntimeException("解密失败", e);
        }
    }

    /**
     * 使用指定密钥进行AES加密
     * 
     * @param data 待加密数据
     * @param key 密钥
     * @return Base64编码的加密结果
     */
    public static String encrypt(String data, String key) {
        try {
            return AESUtil.encryptWithStringKey(data, key);
        } catch (Exception e) {
            throw new RuntimeException("加密失败", e);
        }
    }

    /**
     * 使用指定密钥进行AES解密
     * 
     * @param encryptedData Base64编码的加密数据
     * @param key 密钥
     * @return 解密后的原始数据
     */
    public static String decrypt(String encryptedData, String key) {
        try {
            return AESUtil.decryptWithStringKey(encryptedData, key);
        } catch (Exception e) {
            throw new RuntimeException("解密失败", e);
        }
    }

    /**
     * MD5摘要
     * 
     * @param data 待摘要数据
     * @return MD5摘要值
     */
    public static String md5(String data) {
        try {
            return DigestUtil.md5(data);
        } catch (Exception e) {
            throw new RuntimeException("MD5摘要失败", e);
        }
    }

    /**
     * SHA-256摘要
     * 
     * @param data 待摘要数据
     * @return SHA-256摘要值
     */
    public static String sha256(String data) {
        try {
            return DigestUtil.sha256(data);
        } catch (Exception e) {
            throw new RuntimeException("SHA-256摘要失败", e);
        }
    }

    /**
     * Base64编码
     * 
     * @param data 待编码数据
     * @return Base64编码字符串
     */
    public static String base64Encode(String data) {
        return Base64Util.encode(data);
    }

    /**
     * Base64解码
     * 
     * @param encodedData Base64编码字符串
     * @return 解码后的原始数据
     */
    public static String base64Decode(String encodedData) {
        return Base64Util.decode(encodedData);
    }
}

