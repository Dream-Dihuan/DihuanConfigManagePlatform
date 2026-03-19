package com.dihuan.dihuan_config_manage_platform_user.service;


import com.dihuan.dihuan_config_manage_platform_common.utils.email.EmailVerificationCodeVo;

/**
 * 用户邮件验证码服务：发送注册/重置密码验证码，验证码存 Redis，邮件异步发送
 *
 * @author 迪幻
 */
public interface UserEmailService {

    /**
     * 发送注册验证码邮件，验证码写入 Redis，返回 verificationKey 供前端提交注册时携带
     *
     * @param email 邮箱
     * @return verificationKey（uuid）
     */
    String sendRegisterCode(String email);

    /**
     * 发送重置密码验证码邮件，验证码写入 Redis，返回 verificationKey
     *
     * @param email 邮箱（必须已注册）
     * @return verificationKey（uuid）
     */
    String sendResetPasswordCode(String email);

    /**
     * 发送注销账号验证码邮件（需登录），向当前用户绑定邮箱发送，验证码写入 Redis，返回 verificationKey
     *
     * @return verificationKey（uuid）
     */
    String sendDeleteAccountCode();

    /**
     * 异步发送注册验证码邮件（内部通过代理调用以触发 @Async）
     */
    void asyncSendRegisterEmail(String email, EmailVerificationCodeVo vo);

    /**
     * 异步发送重置密码验证码邮件（内部通过代理调用以触发 @Async）
     */
    void asyncSendResetPasswordEmail(String email, String name, EmailVerificationCodeVo vo);

    /**
     * 异步发送注销账号验证码邮件（内部通过代理调用以触发 @Async）
     */
    void asyncSendDeleteAccountEmail(String email, String name, EmailVerificationCodeVo vo);
}
