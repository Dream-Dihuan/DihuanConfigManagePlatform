package com.dihuan.dihuan_config_manage_platform_model.dto.configuration.ConfigurationRequestDto;

import com.dihuan.dihuan_config_manage_platform_model.enums.configuration.ConfigurationRequestMethodEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "配置请求DTO")
public class ConfigurationRequestDto {

    @Schema(description = "配置请求项列表",requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ConfigurationRequestQueryItem> configurationRequestQueryItemList;

    @Schema(description = "配置请求方式",requiredMode = Schema.RequiredMode.REQUIRED)
    private ConfigurationRequestMethodEnum configurationRequestMethodEnum;

    @Schema(description = "周期轮询时间")
    private Long scheduleTime;
}

@Data
@Schema(description = "配置请求项")
class ConfigurationRequestQueryItem{

    @Schema(description = "配置ID")
    private Long configId;

    @Schema(description = "配置版本时间戳")
    private Long configVersion;
}
