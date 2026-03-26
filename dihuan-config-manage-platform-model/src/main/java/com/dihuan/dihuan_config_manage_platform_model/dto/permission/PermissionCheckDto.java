package com.dihuan.dihuan_config_manage_platform_model.dto.permission;

import com.dihuan.dihuan_config_manage_platform_model.enums.permission.PermissionTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Set;

@Data
@Schema(description = "判断是否拥有某权限")
public class PermissionCheckDto {

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "作用域资源ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long scopeId;

    @Schema(description = "作用域类型 ScopeTypeEnum（整型 code）", requiredMode = Schema.RequiredMode.REQUIRED)
    private ScopeTypeEnum scopeType;

    @Schema(description = "权限类型 PermissionTypeEnum（整型 code）", requiredMode = Schema.RequiredMode.REQUIRED)
    private PermissionTypeEnum permissionType;

    @Schema(description = "命中权限时允许结束递归的作用域类型集合；不传或空则只校验当前作用域，不向父级查找")
    private Set<ScopeTypeEnum> theAimScopeTypeSet;
}
