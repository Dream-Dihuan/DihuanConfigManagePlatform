package com.dihuan.dihuan_config_manage_platform_model.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "添加用户DTO")
public class RegisterUserDto {
    @Schema(description = "用户名")
    private String username;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "验证码Key")
    private String captchaKey;

    @Schema(description = "验证码Code")
    private String captchaCode;
}
