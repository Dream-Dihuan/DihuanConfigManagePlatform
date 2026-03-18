package com.dihuan.dihuan_config_manage_platform_model.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 头像 URL 响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "头像地址")
public class AvatarUrlVo {

    @Schema(description = "头像访问 URL")
    private String avatarUrl;
}
