package com.dihuan.dihuan_config_manage_platform_model.dto.workspace;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "邀请用户进入工作域")
public class InviteWorkspaceMemberDto {

    @Schema(description = "工作域ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long workspaceId;

    @Schema(description = "被邀请用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;
}
