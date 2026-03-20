package com.dihuan.dihuan_config_manage_platform_model.dto.workspace;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "创建工作域DTO")
public class CreateWorkspaceDto {

    @Schema(description = "工作域名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "工作域描述")
    private String description;

    @Schema(description = "工作域公告")
    private String announcement;

    @Schema(description = "工作域 Logo URL")
    private String logoUrl;
}
