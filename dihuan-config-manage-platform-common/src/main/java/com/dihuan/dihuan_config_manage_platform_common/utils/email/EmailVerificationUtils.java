package com.dihuan.dihuan_config_manage_platform_common.utils.email;

import cn.hutool.core.util.StrUtil;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 邮件验证码：生成、Redis 存储（单 key Hash）、校验
 * <p>
 * Redis 约定：<br>
 * - 频率限制：email:limit:{email}，值 "1"，TTL 60 秒<br>
 * - 验证码：email:verify:register:{email} / email:verify:reset:{email}，Hash(uuid, code)，TTL 15 分钟；新码覆盖即旧码失效
 * </p>
 *
 * @author 迪幻
 */
public final class EmailVerificationUtils {

    private static final String CODE_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String RATE_LIMIT_PREFIX = "email:limit:";
    private static final long RATE_LIMIT_SECONDS = 60;
    private static final String HASH_FIELD_UUID = "uuid";
    private static final String HASH_FIELD_CODE = "code";

    private EmailVerificationUtils() {
    }

    /**
     * 校验发送频率：同一邮箱 1 分钟内只能收一封
     */
    public static void checkRateLimit(String email, StringRedisTemplate redis) {
        String key = RATE_LIMIT_PREFIX + email;
        if (Boolean.TRUE.equals(redis.hasKey(key))) {
            throw new DihuanException(ResultCodeEnum.EMAIL_SEND_TOO_FREQUENTLY);
        }
    }

    /**
     * 设置发送频率限制
     */
    public static void setRateLimit(String email, StringRedisTemplate redis) {
        redis.opsForValue().set(RATE_LIMIT_PREFIX + email, "1", RATE_LIMIT_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 生成 6 位随机验证码
     */
    public static String generateVerificationCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
        }
        return sb.toString();
    }

    /**
     * 创建验证码并写入 Redis（同一业务+邮箱只保留一个 key，新写入即覆盖旧验证码）
     *
     * @return uuid 与 code，供发邮件与前端提交校验使用
     */
    public static EmailVerificationCodeVo createAndStore(
            EmailConstantEnum scene,
            String email,
            StringRedisTemplate redis) {
        String uuid = UUID.randomUUID().toString();
        String code = generateVerificationCode();
        String key = scene.verifyKey(email);
        redis.opsForHash().put(key, HASH_FIELD_UUID, uuid);
        redis.opsForHash().put(key, HASH_FIELD_CODE, code);
        redis.expire(key, scene.getTtl(), scene.getTimeUnit());
        return new EmailVerificationCodeVo(uuid, code);
    }

    /**
     * 校验验证码：从 Redis 取该业务+邮箱下的 uuid、code 并比对
     */
    public static boolean verify(
            EmailConstantEnum scene,
            String email,
            String uuid,
            String code,
            StringRedisTemplate redis) {
        if (StrUtil.isBlank(code)) {
            throw new DihuanException(ResultCodeEnum.EMAIL_VERIFICATION_CODE_ERROR);
        }
        String key = scene.verifyKey(email);
        Map<Object, Object> map = redis.opsForHash().entries(key);
        if (map == null || map.isEmpty()) {
            throw new DihuanException(ResultCodeEnum.EMAIL_VERIFICATION_CODE_EXPIRED);
        }
        String storedUuid = (String) map.get(HASH_FIELD_UUID);
        String storedCode = (String) map.get(HASH_FIELD_CODE);
        if (storedUuid == null || storedCode == null) {
            throw new DihuanException(ResultCodeEnum.EMAIL_VERIFICATION_CODE_EXPIRED);
        }
        if (!storedUuid.equals(uuid)) {
            throw new DihuanException(ResultCodeEnum.EMAIL_VERIFICATION_CODE_EMAIL_MISMATCH);
        }
        if (!storedCode.equalsIgnoreCase(code)) {
            throw new DihuanException(ResultCodeEnum.EMAIL_VERIFICATION_CODE_ERROR);
        }
        return true;
    }
}
