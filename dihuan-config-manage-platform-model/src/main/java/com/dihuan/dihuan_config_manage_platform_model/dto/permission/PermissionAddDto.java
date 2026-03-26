package com.dihuan.dihuan_config_manage_platform_model.dto.permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "添加权限")
public class PermissionAddDto {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "权限类型 PermissionTypeEnum（整型 code）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer permissionType;

    @Schema(description = "作用域类型 ScopeTypeEnum（整型 code）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer scopeType;

    @Schema(description = "作用域资源ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long scopeId;
}
