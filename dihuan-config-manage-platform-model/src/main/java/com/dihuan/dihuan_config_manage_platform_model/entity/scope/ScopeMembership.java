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
 * 群组成员关系（workspace/project/application）
 *
 * @author 迪幻
 */
@TableName(value = "scope_membership")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "群组成员关系")
public class ScopeMembership extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "成员关系ID（雪花ID）")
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

    @TableField(value = "permission_collection_id")
    @Schema(description = "权限集合ID")
    private Long permissionCollectionId;
}
