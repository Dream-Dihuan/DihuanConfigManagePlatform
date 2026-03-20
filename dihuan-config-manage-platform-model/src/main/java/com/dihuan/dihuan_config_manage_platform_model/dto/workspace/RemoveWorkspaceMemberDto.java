package com.dihuan.dihuan_config_manage_platform_model.dto.workspace;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "将成员踢出工作域")
public class RemoveWorkspaceMemberDto {

    @Schema(description = "工作域ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long workspaceId;

    @Schema(description = "被踢用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;
}
