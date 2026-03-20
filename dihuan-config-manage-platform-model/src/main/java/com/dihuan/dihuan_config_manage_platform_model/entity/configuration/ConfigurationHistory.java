package com.dihuan.dihuan_config_manage_platform_model.entity.configuration;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 配置变更历史实体（只追加，无逻辑删除）
 *
 * @author 迪幻
 */
@TableName(value = "configuration_history")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "配置变更历史实体")
public class ConfigurationHistory implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "配置变更记录ID（雪花ID）")
    private Long id;

    @TableField(value = "configuration_id")
    @Schema(description = "配置ID（雪花ID）")
    private Long configurationId;

    @TableField(value = "description")
    @Schema(description = "变更说明")
    private String description;

    @TableField(value = "name")
    @Schema(description = "变更后配置名称")
    private String name;

    @TableField(value = "code")
    @Schema(description = "变更后配置代码")
    private String code;

    @TableField(value = "type")
    @Schema(description = "变更后配置类别（0-默认类型/1-json类型/2-yaml类型）")
    private Integer type;

    @TableField(value = "content")
    @Schema(description = "变更后配置内容")
    private String content;

    @TableField(value = "environment")
    @Schema(description = "变更后配置环境（0-默认/1-开发环境/2-测试环境/3-生产环境）")
    private Integer environment;

    @TableField(value = "operate_user_id")
    @Schema(description = "操作用户ID")
    private Long operateUserId;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    @Schema(description = "历史记录创建时间")
    private Date createTime;
}
