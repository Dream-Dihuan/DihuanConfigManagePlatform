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

    @Schema(description = "长轮询最长等待时间（毫秒），仅当 configurationRequestMethodEnum=SCHEDULED 且首轮全部版本一致时生效；超过上限将被截断")
    private Long scheduleTime;
}
