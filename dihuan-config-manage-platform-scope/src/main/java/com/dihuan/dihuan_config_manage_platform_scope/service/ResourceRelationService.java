package com.dihuan.dihuan_config_manage_platform_scope.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;

import java.util.List;

/**
 * 资源关系：工作域→项目→应用→配置 等边的维护与查询
 *
 * @author 迪幻
 */
public interface ResourceRelationService extends IService<ResourceRelation> {

    /**
     * 建立边：parent 包含 child；若子已绑定其他父级则抛出业务异常。
     */
    void linkParentChild(Long parentId, ResourceKindEnum parentType, Long childId, ResourceKindEnum childType);

    /**
     * 查询子的直接父边（未删除），不存在则返回 null。
     */
    ResourceRelation findParentEdge(Long childId, ResourceKindEnum childType);

    /**
     * 列出父下所有子边（未删除）。
     */
    List<ResourceRelation> listChildEdges(Long parentId, ResourceKindEnum parentType);

    Long findWorkspaceIdForProject(Long projectId);

    Long findProjectIdForApplication(Long applicationId);

    void removeEdgesForWorkspace(Long workspaceId);

    void removeEdgesForProject(Long projectId);

    void removeEdgesForApplication(Long applicationId);
}
