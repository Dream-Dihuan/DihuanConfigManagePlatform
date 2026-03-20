package com.dihuan.dihuan_config_manage_platform_model.dto.application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "应用成员权限项")
public class ApplicationPermissionItemDto {

    @Schema(description = "权限单元ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long permissionItemId;

    @Schema(description = "权限值")
    private String permissionValue;
}
