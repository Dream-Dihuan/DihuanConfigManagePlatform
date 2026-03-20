package com.dihuan.dihuan_config_manage_platform_model.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "更新项目 DTO；除 id 外字段可选，仅传入字段参与更新")
public class UpdateProjectDto {

    @Schema(description = "项目ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "项目名称；传入则更新，须非空")
    private String name;

    @Schema(description = "项目描述")
    private String description;

    @Schema(description = "项目公告")
    private String announcement;

    @Schema(description = "项目 Logo URL")
    private String logoUrl;
}
