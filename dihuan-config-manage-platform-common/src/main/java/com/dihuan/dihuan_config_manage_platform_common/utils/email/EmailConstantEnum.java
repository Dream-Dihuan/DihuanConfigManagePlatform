package com.dihuan.dihuan_config_manage_platform_common.utils.email;

import lombok.Getter;

import java.util.concurrent.TimeUnit;

/**
 * 邮件验证码场景：Redis 键前缀与 TTL 规范
 * <p>
 * 键规范：email:verify:{场景}:{email}，值用 Hash 存 uuid、code，新验证码覆盖即旧码失效。
 * </p>
 *
 * @author 迪幻
 */
@Getter
public enum EmailConstantEnum {

    /** 注册账户 */
    REGISTER_ACCOUNT("email:verify:register:", 15L, TimeUnit.MINUTES),
    /** 重置密码 */
    RESET_PASSWORD("email:verify:reset:", 15L, TimeUnit.MINUTES),
    /** 注销账号 */
    DELETE_ACCOUNT("email:verify:delete:", 15L, TimeUnit.MINUTES);

    private final String keyPrefix;
    private final Long ttl;
    private final TimeUnit timeUnit;

    EmailConstantEnum(String keyPrefix, Long ttl, TimeUnit timeUnit) {
        this.keyPrefix = keyPrefix;
        this.ttl = ttl;
        this.timeUnit = timeUnit;
    }

    /** 该场景下「业务+邮箱」对应的验证码 Redis key（Hash：uuid, code） */
    public String verifyKey(String email) {
        return keyPrefix + email;
    }
}
