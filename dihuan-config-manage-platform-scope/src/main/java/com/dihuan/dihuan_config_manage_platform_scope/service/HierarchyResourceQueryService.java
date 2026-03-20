package com.dihuan.dihuan_config_manage_platform_scope.service;

import com.dihuan.dihuan_config_manage_platform_model.dto.resource.ResourceChildrenPageQueryDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.resource.ResourceDetailVo;

/**
 * 按资源树（resource_relation）语义查询：根级工作域、某父节点下的子项分页、按类型取详情。
 *
 * @author 迪幻
 */
public interface HierarchyResourceQueryService {

    /**
     * 通用资源详情。{@code resourceType} 为 {@link com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum} 编码。
     */
    ResourceDetailVo getResourceInfo(Long resourceId, Integer resourceType);

    /**
     * 分页列出父节点下的子项，参数见 {@link ResourceChildrenPageQueryDto}。
     * <ul>
     *   <li>{@code parentId=0} 且 {@code parentType} 省略或 1：我的工作域。</li>
     *   <li>{@code parentId=0} 且 {@code parentType=2}：我参与的全部项目。</li>
     *   <li>{@code parentId=0} 且 {@code parentType=3}：我参与的全部应用。</li>
     *   <li>{@code parentType} 不得为 {@code 0}。</li>
     *   <li>{@code parentId&gt;0}：{@code parentType} 省略时按库表推断父类型；显式传入时须与实体一致。</li>
     *   <li>{@code childType} 为 0 或省略表示不限定子类型（在父类型允许的范围内）。</li>
     * </ul>
     */
    PageResult<ResourceDetailVo> pageChildren(ResourceChildrenPageQueryDto query);
}
