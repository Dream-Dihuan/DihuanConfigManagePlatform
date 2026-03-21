package com.dihuan.dihuan_config_manage_platform_model.dto.configuration;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 更新配置（成功后写入变更历史）
 *
 * @author 迪幻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "更新配置")
public class UpdateConfigurationDto {

    @Schema(description = "配置ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "配置名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "配置代码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "配置说明", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "配置类别：0-默认 1-JSON 2-YAML", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer type;

    @Schema(description = "配置内容")
    private String content;

    @Schema(description = "配置环境：0-默认 1-开发 2-测试 3-生产", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer environment;

    @Schema(description = "本次变更说明（写入 configuration_history.description）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String changeDescription;
}
