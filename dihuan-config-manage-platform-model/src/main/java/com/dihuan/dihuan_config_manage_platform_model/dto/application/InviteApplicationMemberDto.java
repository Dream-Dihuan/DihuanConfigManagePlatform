package com.dihuan.dihuan_config_manage_platform_model.dto.application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "邀请用户进入应用")
public class InviteApplicationMemberDto {

    @Schema(description = "应用ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long applicationId;

    @Schema(description = "被邀请用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "可选；不传则复制应用创建者在本应用下的权限项")
    private List<ApplicationPermissionItemDto> permissions;
}
