package com.dihuan.dihuan_config_manage_platform_model.entity.scope;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.PermissionItemTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 权限单元定义
 *
 * @author 迪幻
 */
@TableName(value = "scope_permission_item_info")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "权限单元")
public class ScopePermissionItemInfo extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "权限单元ID（雪花ID）")
    private Long id;

    @TableField(value = "item_type")
    @Schema(description = "权限对象类型（1-workspace/2-project/3-application/4-config）")
    private PermissionItemTypeEnum itemType;

    @TableField(value = "name")
    @Schema(description = "权限名称")
    private String name;

    @TableField(value = "code")
    @Schema(description = "权限代码")
    private String code;

    @TableField(value = "description")
    @Schema(description = "权限描述")
    private String description;
}
