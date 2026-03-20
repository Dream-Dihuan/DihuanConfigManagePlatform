package com.dihuan.dihuan_config_manage_platform_model.entity.scope;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 成员权限集合项
 *
 * @author 迪幻
 */
@TableName(value = "scope_member_permission_collection_info")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "成员权限集合项")
public class ScopeMemberPermissionCollectionInfo extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "成员权限集ID（雪花ID）")
    private Long id;

    @TableField(value = "scope_id")
    @Schema(description = "群组ID")
    private Long scopeId;

    @TableField(value = "scope_type")
    @Schema(description = "群组类型（1-workspace/2-project/3-application）")
    private ScopeTypeEnum scopeType;

    @TableField(value = "user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField(value = "permission_item_id")
    @Schema(description = "权限单元ID")
    private Long permissionItemId;

    @TableField(value = "permission_value")
    @Schema(description = "权限价值内容")
    private String permissionValue;
}
