package com.dihuan.dihuan_config_manage_platform_common.utils.email;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 邮件验证码值对象
 *
 * @author 迪幻
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerificationCodeVo {
    /** 验证码唯一 key，返回给前端用于校验时携带 */
    private String uuid;
    /** 6 位验证码 */
    private String code;
}
