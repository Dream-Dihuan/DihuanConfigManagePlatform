package com.dihuan.dihuan_config_manage_platform_model.dto.workspace;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "更新工作域DTO；除 id 外字段均为可选，仅传入的字段会被更新")
public class UpdateWorkspaceDto {

    @Schema(description = "工作域ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "工作域名称；传入则更新，须非空")
    private String name;

    @Schema(description = "工作域描述")
    private String description;

    @Schema(description = "工作域公告")
    private String announcement;

    @Schema(description = "工作域 Logo URL")
    private String logoUrl;
}
