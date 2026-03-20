package com.dihuan.dihuan_config_manage_platform_model.dto.application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "创建应用 DTO")
public class CreateApplicationDto {

    @Schema(description = "所属项目ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long projectId;

    @Schema(description = "应用名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "应用描述")
    private String description;

    @Schema(description = "应用公告")
    private String announcement;

    @Schema(description = "应用 Logo URL")
    private String logoUrl;
}
