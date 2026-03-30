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

/**
 * 配置主数据（对应 {@code configuration_info}，不继承 {@code BaseEntity}）
 *
 * @author 迪幻
 */
@TableName(value = "configuration_info")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "配置主数据实体")
public class ConfigurationInfo {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    @Schema(description = "配置ID（雪花ID）")
    private Long id;

    @TableField("name")
    @Schema(description = "配置名称")
    private String name;

    @TableField("code")
    @Schema(description = "配置代码")
    private String code;

    @TableField("description")
    @Schema(description = "配置说明")
    private String description;

    @TableField("type")
    @Schema(description = "配置类别（0-默认/1-json/2-yaml）")
    private Integer type;

    @TableField("content")
    @Schema(description = "配置内容")
    private String content;

    @TableField("environment")
    @Schema(description = "配置环境（0-默认/1-开发/2-测试/3-生产）")
    private Integer environment;

    @TableField("creator_id")
    @Schema(description = "配置创建者ID")
    private Long creatorId;

    @TableField("version")
    @Schema(description = "版本时间戳（毫秒，Unix epoch，创建/修改时更新）")
    private Long version;
}
