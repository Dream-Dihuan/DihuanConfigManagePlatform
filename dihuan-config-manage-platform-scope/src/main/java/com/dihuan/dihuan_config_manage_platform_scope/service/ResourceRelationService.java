package com.dihuan.dihuan_config_manage_platform_scope.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;

import java.util.List;

/**
 * 资源关系：父容器（{@link com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum}）与子资源（{@link ResourceKindEnum}）边的维护与查询
 *
 * @author 迪幻
 */
public interface ResourceRelationService extends IService<ResourceRelation> {

    /**
     * 建立边：parent 包含 child；若子已绑定其他父级则抛出业务异常。
     */
    void linkParentChild(Long parentId, ScopeTypeEnum parentType, Long childId, ResourceKindEnum childType);

    /**
     * 查询子的直接父边（未删除），不存在则返回 null。
     */
    ResourceRelation findParentEdge(Long childId, ResourceKindEnum childType);

    /**
     * 列出父下所有子边（未删除）。
     */
    List<ResourceRelation> listChildEdges(Long parentId, ScopeTypeEnum parentType);

    Long findWorkspaceIdForProject(Long projectId);

    Long findProjectIdForApplication(Long applicationId);

    void removeEdgesForWorkspace(Long workspaceId);

    void removeEdgesForProject(Long projectId);

    void removeEdgesForApplication(Long applicationId);

    /**
     * 移除与某文件夹相关的边：作为子节点挂到父上的边，以及作为父节点指向子资源的边。
     */
    void removeEdgesForFolder(Long folderId);
}
