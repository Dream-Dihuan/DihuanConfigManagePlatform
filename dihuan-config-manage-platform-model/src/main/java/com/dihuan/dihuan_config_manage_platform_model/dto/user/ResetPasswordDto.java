package com.dihuan.dihuan_config_manage_platform_model.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "通过邮箱验证码修改密码 DTO")
public class ResetPasswordDto {
    @Schema(description = "邮箱", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(description = "验证码 Key（发送重置密码验证码接口返回的 verificationKey）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String captchaKey;

    @Schema(description = "验证码 Code（邮箱收到的 6 位验证码）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String captchaCode;

    @Schema(description = "新密码，6-20 位，只能包含字母、数字和下划线", requiredMode = Schema.RequiredMode.REQUIRED)
    private String newPassword;

    @Schema(description = "确认新密码，需与新密码一致", requiredMode = Schema.RequiredMode.REQUIRED)
    private String confirmNewPassword;
}
