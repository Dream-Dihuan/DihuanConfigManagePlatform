package com.dihuan.dihuan_config_manage_platform_model.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "注销账号 DTO（需先调用发送注销验证码接口，再携带验证码提交）")
public class DeleteAccountDto {
    @Schema(description = "验证码 Key（发送注销验证码接口返回的 verificationKey）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String captchaKey;

    @Schema(description = "验证码 Code（邮箱收到的 6 位验证码）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String captchaCode;
}
