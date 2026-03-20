package com.dihuan.dihuan_config_manage_platform_model.entity.workspace;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;

/**
 * 工作域实体类
 *
 * @author 迪幻
 * @TableName workspace
 */
@TableName(value = "workspace")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工作域实体")
public class Workspace implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 工作域ID（雪花ID）
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "工作域ID（雪花ID）")
    private Long id;

    /**
     * 工作域名称
     */
    @TableField(value = "name")
    @Schema(description = "工作域名称")
    private String name;

    /**
     * 工作域描述
     */
    @TableField(value = "description")
    @Schema(description = "工作域描述")
    private String description;

    /**
     * 工作域公告
     */
    @TableField(value = "announcement")
    @Schema(description = "工作域公告")
    private String announcement;

    /**
     * 工作域 Logo 地址
     */
    @TableField(value = "logo_url")
    @Schema(description = "工作域 Logo 地址")
    private String logoUrl;

    /**
     * 工作域创建者ID
     */
    @TableField(value = "creator_id")
    @Schema(description = "工作域创建者ID")
    private Long creatorId;
}
