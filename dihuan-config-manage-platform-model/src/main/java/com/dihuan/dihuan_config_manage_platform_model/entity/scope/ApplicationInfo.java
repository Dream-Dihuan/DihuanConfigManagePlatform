package com.dihuan.dihuan_config_manage_platform_model.entity.scope;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 应用实体
 *
 * @author 迪幻
 */
@TableName(value = "application_info")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "应用实体")
public class ApplicationInfo extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "应用ID（雪花ID）")
    private Long id;

    @TableField(value = "project_id")
    @Schema(description = "项目ID")
    private Long projectId;

    @TableField(value = "name")
    @Schema(description = "应用名称")
    private String name;

    @TableField(value = "description")
    @Schema(description = "应用描述")
    private String description;

    @TableField(value = "announcement")
    @Schema(description = "应用公告")
    private String announcement;

    @TableField(value = "logo_url")
    @Schema(description = "应用LOGO")
    private String logoUrl;

    @TableField(value = "create_id")
    @Schema(description = "应用创建者ID")
    private Long createId;
}
