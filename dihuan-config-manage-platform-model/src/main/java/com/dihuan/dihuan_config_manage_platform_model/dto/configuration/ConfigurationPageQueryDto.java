package com.dihuan.dihuan_config_manage_platform_model.dto.configuration;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 配置分页查询（列表项 {@code content} 仅返回预览，见 {@link com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationListItemVo}）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "配置分页查询")
public class ConfigurationPageQueryDto {

    @Schema(description = "当前页码", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long current;

    @Schema(description = "每页条数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long size;

    @Schema(description = "按配置环境筛选（可选）")
    private Integer environment;

    @Schema(description = "按配置类别筛选（可选）")
    private Integer type;

    @Schema(description = "名称或代码模糊匹配（可选）")
    private String keyword;
}
