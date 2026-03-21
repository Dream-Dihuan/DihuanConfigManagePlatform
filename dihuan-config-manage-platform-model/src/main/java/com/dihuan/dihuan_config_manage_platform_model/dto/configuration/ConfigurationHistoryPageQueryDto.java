package com.dihuan.dihuan_config_manage_platform_model.dto.configuration;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "配置变更历史分页查询")
public class ConfigurationHistoryPageQueryDto {

    @Schema(description = "当前页码", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long current;

    @Schema(description = "每页条数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long size;

    @Schema(description = "配置ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long configurationId;
}
