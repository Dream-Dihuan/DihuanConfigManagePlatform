package com.dihuan.dihuan_config_manage_platform_scope.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dihuan.dihuan_config_manage_platform_model.entity.permission.PermissionRecord;

/**
 * 与 permission 服务共用 {@code permission_record} 表；接口名区别于 permission 模块的 {@code PermissionRecordMapper}，
 * 避免在依赖 scope 的应用中与后者注册成同名 Bean（{@code permissionRecordMapper}）冲突。
 */
public interface ScopePermissionRecordMapper extends BaseMapper<PermissionRecord> {
}
