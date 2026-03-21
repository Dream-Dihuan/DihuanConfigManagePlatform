package com.dihuan.dihuan_config_manage_platform_configuration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;

/**
 * 配置服务挂载资源树时校验父工作域存在（仅 BaseMapper，避免依赖 scope 应用模块）
 */
public interface BindWorkspaceMapper extends BaseMapper<WorkspaceInfo> {
}
