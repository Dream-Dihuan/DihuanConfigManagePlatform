package com.dihuan.dihuan_config_manage_platform_common.result;

import lombok.Getter;

/**
 *  统一返回结果状态信息类
 */
@Getter
public enum ResultCodeEnum {

    SUCCESS(200,"成功"),
    FAIL(201,"失败"),

    // 邮件验证码
    EMAIL_FORMAT_INVALID(202, "邮箱格式不正确"),
    EMAIL_ALREADY_REGISTERED(203, "该邮箱已注册"),
    EMAIL_NOT_REGISTERED(204, "该邮箱未注册，无法重置密码"),
    EMAIL_VERIFICATION_CODE_EXPIRED(205, "验证码已过期"),
    EMAIL_VERIFICATION_CODE_ERROR(206, "验证码错误"),
    EMAIL_VERIFICATION_CODE_EMAIL_MISMATCH(207, "验证码与邮箱不匹配"),
    EMAIL_SEND_TOO_FREQUENTLY(208, "发送过于频繁，请1分钟后再试");



    // 状态码
    private final Integer code;

    // 返回消息
    private final String message;

    ResultCodeEnum(Integer code,String message){
        this.code=code;
        this.message = message;
    }
}
