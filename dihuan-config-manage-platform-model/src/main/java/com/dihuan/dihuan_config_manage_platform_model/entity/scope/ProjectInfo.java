package com.dihuan.dihuan_config_manage_platform_model.entity.scope;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 项目实体
 *
 * @author 迪幻
 */
@TableName(value = "project_info")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "项目实体")
public class ProjectInfo extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "项目ID（雪花ID）")
    private Long id;

    @TableField(value = "workspace_id")
    @Schema(description = "工作域ID")
    private Long workspaceId;

    @TableField(value = "name")
    @Schema(description = "项目名称")
    private String name;

    @TableField(value = "description")
    @Schema(description = "项目描述")
    private String description;

    @TableField(value = "announcement")
    @Schema(description = "项目公告")
    private String announcement;

    @TableField(value = "logo_url")
    @Schema(description = "项目LOGO")
    private String logoUrl;

    @TableField(value = "create_id")
    @Schema(description = "工程创建者ID")
    private Long createId;
}
