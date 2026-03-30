package com.dihuan.dihuan_config_manage_platform_model.dto.configuration.ConfigurationRequestDto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "配置长轮询请求项：configId + 客户端已知的 configVersion（与主表 version 一致则视为未变更）")
public class ConfigurationRequestQueryItem {

    @Schema(description = "配置ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long configId;

    @Schema(description = "客户端已知的配置版本时间戳（毫秒，与主表 version 一致；首次可为 null 表示必拉取）")
    private Long configVersion;
}
