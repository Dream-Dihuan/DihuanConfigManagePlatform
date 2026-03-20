package com.dihuan.dihuan_config_manage_platform_model.entity.scope;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 工作域实体（表 workspace_info，原 workspace）
 *
 * @author 迪幻
 */
@TableName(value = "workspace_info")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "工作域实体")
public class WorkspaceInfo extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "工作域ID（雪花ID）")
    private Long id;

    @TableField(value = "name")
    @Schema(description = "工作域名称")
    private String name;

    @TableField(value = "description")
    @Schema(description = "工作域描述")
    private String description;

    @TableField(value = "announcement")
    @Schema(description = "工作域公告")
    private String announcement;

    @TableField(value = "logo_url")
    @Schema(description = "工作域头像")
    private String logoUrl;

    @TableField(value = "creator_id")
    @Schema(description = "工作域创建者ID")
    private Long creatorId;
}
