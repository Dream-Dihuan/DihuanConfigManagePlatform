package com.dihuan.dihuan_config_manage_platform_common.result;

import lombok.Getter;

/**
 *  统一返回结果状态信息类
 */
@Getter
public enum ResultCodeEnum {

    SUCCESS(200,"成功"),
    FAIL(201,"失败"),
;

    // 状态码
    private final Integer code;

    // 返回消息
    private final String message;

    ResultCodeEnum(Integer code,String message){
        this.code=code;
        this.message = message;
    }
}
