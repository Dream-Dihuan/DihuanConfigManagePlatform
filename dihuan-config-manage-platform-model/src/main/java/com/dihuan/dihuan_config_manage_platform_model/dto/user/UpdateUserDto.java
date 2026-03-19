package com.dihuan.dihuan_config_manage_platform_model.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "更新用户信息DTO")
public class UpdateUserDto {

    /**
     * 昵称（可选，不传则不更新）
     */
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 手机号（可选，不传则不更新）
     */
    @Schema(description = "手机号")
    private String phone;

    /**
     * 用户签名（可选，不传则不更新）
     */
    @Schema(description = "用户签名")
    private String signature;
}
