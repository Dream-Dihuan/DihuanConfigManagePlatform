package com.dihuan.dihuan_config_manage_platform_model.entity.relation;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 资源归属关系：所属端（父/容器）— 拥有端（子/成员）
 *
 * @author 迪幻
 */
@TableName(value = "resource_relation")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "资源关系")
public class ResourceRelation extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "关系ID（雪花ID）")
    private Long id;

    @TableField(value = "parent_id")
    @Schema(description = "所属端资源ID")
    private Long parentId;

    @TableField(value = "parent_type")
    @Schema(description = "所属端（父容器）类型，仅 ScopeTypeEnum：1-工作域/2-项目/3-应用/4-文件夹")
    private ScopeTypeEnum parentType;

    @TableField(value = "child_id")
    @Schema(description = "拥有端资源ID")
    private Long childId;

    @TableField(value = "child_type")
    @Schema(description = "拥有端（子资源）种类，ResourceKindEnum（含配置/插件/其他等，码值见枚举）")
    private ResourceKindEnum childType;
}
