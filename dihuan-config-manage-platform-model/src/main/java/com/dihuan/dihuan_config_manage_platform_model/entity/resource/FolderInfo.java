package com.dihuan.dihuan_config_manage_platform_model.entity.resource;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dihuan.dihuan_config_manage_platform_model.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 资源树文件夹（父子挂载见 {@code resource_relation}）
 *
 * @author 迪幻
 */
@TableName(value = "folder_info")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "文件夹实体")
public class FolderInfo extends BaseEntity {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "文件夹ID（雪花ID）")
    private Long id;

    @TableField(value = "name")
    @Schema(description = "文件夹名称")
    private String name;

    @TableField(value = "description")
    @Schema(description = "描述")
    private String description;

    @TableField(value = "create_id")
    @Schema(description = "创建者用户ID")
    private Long createId;
}
