package com.dihuan.dihuan_config_manage_platform_model.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "创建项目 DTO")
public class CreateProjectDto {

    @Schema(description = "所属工作域ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long workspaceId;

    @Schema(description = "项目名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "项目描述")
    private String description;

    @Schema(description = "项目公告")
    private String announcement;

    @Schema(description = "项目 Logo URL")
    private String logoUrl;
}
