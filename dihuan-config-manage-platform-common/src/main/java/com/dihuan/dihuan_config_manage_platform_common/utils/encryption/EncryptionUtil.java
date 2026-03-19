package com.dihuan.dihuan_config_manage_platform_common.utils.encryption;

import com.dihuan.dihuan_config_manage_platform_common.config.DihuanProperties;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 加密解密工具类统一入口
 * 提供便捷的加密解密方法封装。
 * 加密密钥在此处统一默认值，各微服务无需在 application.yml 中重复配置 dihuan.encryptKey；
 * 若需覆盖，可在对应服务的配置中设置 dihuan.encryptKey。
 *
 * @author 迪幻
 */
@Component
public class EncryptionUtil {

    /**
     * 默认加密密钥（全平台统一，仅在此配置一次，各微服务可不配 dihuan.encryptKey）
     */
    private static final String DEFAULT_ENCRYPT_KEY = "dihuan2024config";

    @Autowired
    private DihuanProperties dihuanProperties;

    /**
     * 从配置中读取的加密密钥，未配置时使用 DEFAULT_ENCRYPT_KEY
     */
    private static String encryptKey;

    /**
     * 初始化密钥：优先使用各服务配置的 dihuan.encryptKey，未配置时使用默认密钥
     */
    @PostConstruct
    public void init() {
        String configured = dihuanProperties.getEncryptKey();
        encryptKey = (configured != null && !configured.trim().isEmpty()) ? configured.trim() : DEFAULT_ENCRYPT_KEY;
    }

    /**
     * 使用配置密钥进行AES加密
     * 
     * @param data 待加密数据
     * @return Base64编码的加密结果
     */
    public static String encrypt(String data) {
        if (encryptKey == null) {
            throw new DihuanException(ResultCodeEnum.ENCRYPT_KEY_NOT_INITIALIZED);
        }
        try {
            return AESUtil.encryptWithStringKey(data, encryptKey);
        } catch (Exception e) {
            throw new DihuanException(ResultCodeEnum.ENCRYPT_FAILED);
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
            throw new DihuanException(ResultCodeEnum.ENCRYPT_KEY_NOT_INITIALIZED);
        }
        try {
            return AESUtil.decryptWithStringKey(encryptedData, encryptKey);
        } catch (Exception e) {
            throw new DihuanException(ResultCodeEnum.DECRYPT_FAILED);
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
            throw new DihuanException(ResultCodeEnum.ENCRYPT_FAILED);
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
            throw new DihuanException(ResultCodeEnum.DECRYPT_FAILED);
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
            throw new DihuanException(ResultCodeEnum.MD5_DIGEST_FAILED);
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
            throw new DihuanException(ResultCodeEnum.SHA256_DIGEST_FAILED);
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

