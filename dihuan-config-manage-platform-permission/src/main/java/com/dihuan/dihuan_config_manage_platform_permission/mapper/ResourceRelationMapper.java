package com.dihuan.dihuan_config_manage_platform_permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;

/**
 * {@code resource_relation} 表的数据访问接口（本模块与 scope 微服务共用同一张物理表）。
 * <p>
 * 权限服务需要知道「某个工作域/项目/应用/文件夹」在树中的直接父节点是谁，才能做继承或向上查找；
 * 本 Mapper 仅用于按子节点查询父边，不做写操作（写由 scope 等业务服务负责）。
 */
public interface ResourceRelationMapper extends BaseMapper<ResourceRelation> {
}
