package com.dihuan.dihuan_config_manage_platform_configuration.service;

import com.dihuan.dihuan_config_manage_platform_model.dto.configuration.*;
import com.dihuan.dihuan_config_manage_platform_model.dto.configuration.ConfigurationRequestDto.ConfigurationRequestDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationDetailVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationHistoryVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationListItemVo;

import java.util.List;

public interface ConfigurationService {

    ConfigurationDetailVo create(CreateConfigurationDto dto);

    ConfigurationDetailVo getDetail(Long id);

    PageResult<ConfigurationListItemVo> pageConfigurations(ConfigurationPageQueryDto dto);

    ConfigurationDetailVo update(UpdateConfigurationDto dto);

    PageResult<ConfigurationHistoryVo> pageHistory(ConfigurationHistoryPageQueryDto dto);

    List<ConfigurationDetailVo> queryUpdatedConfigurations(ConfigurationRequestDto dto);
}
