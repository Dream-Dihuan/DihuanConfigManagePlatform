package com.dihuan.dihuan_config_manage_platform_model.dto.workspace;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "解散工作域请求")
public class DismissWorkspaceDto {

    @Schema(description = "工作域ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long workspaceId;
}
