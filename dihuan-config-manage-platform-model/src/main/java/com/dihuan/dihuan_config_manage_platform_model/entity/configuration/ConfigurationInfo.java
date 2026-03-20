package com.dihuan.dihuan_config_manage_platform_model.entity.configuration;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 配置主表实体
 *
 * @author 迪幻
 */
@TableName(value = "configuration_info")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "配置主表实体")
public class ConfigurationInfo extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "配置ID（雪花ID）")
    private Long id;

    @TableField(value = "name")
    @Schema(description = "配置名称")
    private String name;

    @TableField(value = "code")
    @Schema(description = "配置代码")
    private String code;

    @TableField(value = "description")
    @Schema(description = "配置说明")
    private String description;

    @TableField(value = "type")
    @Schema(description = "配置类别（0-默认类型/1-json类型/2-yaml类型）")
    private Integer type;

    @TableField(value = "content")
    @Schema(description = "配置内容")
    private String content;

    @TableField(value = "environment")
    @Schema(description = "配置环境（0-默认/1-开发环境/2-测试环境/3-生产环境）")
    private Integer environment;

    @TableField(value = "creator_id")
    @Schema(description = "配置创建者ID")
    private Long creatorId;

    @TableField(value = "scope_id")
    @Schema(description = "群组ID")
    private Long scopeId;

    @TableField(value = "scope_type")
    @Schema(description = "群组类型（1-workspace/2-project/3-application）")
    private Integer scopeType;
}
