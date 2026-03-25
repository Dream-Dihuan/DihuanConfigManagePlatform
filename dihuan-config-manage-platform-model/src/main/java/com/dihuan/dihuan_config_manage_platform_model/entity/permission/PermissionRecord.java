package com.dihuan.dihuan_config_manage_platform_model.entity.permission;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import com.dihuan.dihuan_config_manage_platform_model.enums.permission.PermissionTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 用户在指定作用域下的权限记录
 *
 * @author 迪幻
 */
@TableName(value = "permission_record")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "权限记录")
public class PermissionRecord extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "权限记录ID（雪花ID）")
    private Long id;

    @TableField(value = "user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField(value = "scope_id")
    @Schema(description = "作用域资源ID")
    private Long scopeId;

    @TableField(value = "scope_type")
    @Schema(description = "作用域类型 ScopeTypeEnum")
    private ScopeTypeEnum scopeType;

    @TableField(value = "permission_type")
    @Schema(description = "权限类型 PermissionTypeEnum")
    private PermissionTypeEnum permissionType;
}
