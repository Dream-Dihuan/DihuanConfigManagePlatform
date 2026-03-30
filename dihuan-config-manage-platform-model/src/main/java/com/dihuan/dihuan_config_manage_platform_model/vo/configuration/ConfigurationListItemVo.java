package com.dihuan.dihuan_config_manage_platform_model.vo.configuration;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 列表项：{@code contentPreview} 为 {@code content} 截断预览（最长 200 字符），完整内容请调详情接口。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "配置列表项（content 为预览）")
public class ConfigurationListItemVo {

    @Schema(description = "配置ID")
    private Long id;

    @Schema(description = "配置名称")
    private String name;

    @Schema(description = "配置代码")
    private String code;

    @Schema(description = "配置说明")
    private String description;

    @Schema(description = "配置类别")
    private Integer type;

    @Schema(description = "配置内容预览（截断，非全文）")
    private String contentPreview;

    @Schema(description = "配置环境")
    private Integer environment;

    @Schema(description = "创建者用户ID")
    private Long creatorId;

    @Schema(description = "版本时间戳（毫秒，Unix epoch）")
    private Long version;
}
