package com.dihuan.dihuan_config_manage_platform_model.dto.workspace;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "邀请用户进入工作域")
public class InviteWorkspaceMemberDto {

    @Schema(description = "工作域ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long workspaceId;

    @Schema(description = "被邀请用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "可选：邀请时写入的权限项；不传则复制创建者在该工作域下的权限项")
    private List<WorkspacePermissionItemDto> permissions;
}
