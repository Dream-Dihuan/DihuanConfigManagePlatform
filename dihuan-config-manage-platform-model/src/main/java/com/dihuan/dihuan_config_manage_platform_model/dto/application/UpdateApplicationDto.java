package com.dihuan.dihuan_config_manage_platform_model.dto.application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "更新应用 DTO")
public class UpdateApplicationDto {

    @Schema(description = "应用ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "应用名称；传入则更新，须非空")
    private String name;

    @Schema(description = "应用描述")
    private String description;

    @Schema(description = "应用公告")
    private String announcement;

    @Schema(description = "应用 Logo URL")
    private String logoUrl;
}
