package com.dihuan.dihuan_config_manage_platform_model.entity.configuration;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 配置变更历史（对应 {@code configuration_history}）
 *
 * @author 迪幻
 */
@TableName(value = "configuration_history")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "配置变更历史实体")
public class ConfigurationHistory {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "变更记录ID（雪花ID）")
    private Long id;

    @TableField("configuration_id")
    @Schema(description = "配置ID")
    private Long configurationId;

    @TableField("description")
    @Schema(description = "变更说明")
    private String description;

    @TableField("name")
    @Schema(description = "变更后配置名称")
    private String name;

    @TableField("code")
    @Schema(description = "变更后配置代码")
    private String code;

    @TableField("type")
    @Schema(description = "变更后配置类别")
    private Integer type;

    @TableField("content")
    @Schema(description = "变更后配置内容")
    private String content;

    @TableField("environment")
    @Schema(description = "变更后配置环境")
    private Integer environment;

    @TableField("create_time")
    @Schema(description = "变更记录时间（对应列 create_time）")
    private LocalDateTime timestamp;

    @TableField("operate_user_id")
    @Schema(description = "操作用户ID")
    private Long operateUserId;

    @TableField("version")
    @Schema(description = "版本时间戳（毫秒，Unix epoch，与当次变更后主表 version 一致）")
    private Long version;
}
