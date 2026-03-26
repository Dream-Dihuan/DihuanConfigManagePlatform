package com.dihuan.dihuan_config_manage_platform_scope.utils;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.FolderMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ResourceRelationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class ScopeDismissUtils {

    @Autowired
    private ResourceRelationMapper resourceRelationMapper;

    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;

    @Autowired
    private WorkspaceMapper workspaceMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private FolderMapper folderMapper;

    /**
     * 删除被指定作用域的子作用域及其下的东西
     * @param scopeId
     * @param scopeType
     */
    @Transactional(rollbackFor = Exception.class)
    public void dismissScopeClearChildrenItem(Long scopeId, ScopeTypeEnum scopeType) {
        if (scopeId == null || scopeType == null) {
            return;
        }
        List<ResourceRelation> childEdges = resourceRelationMapper.selectList(
                Wrappers.lambdaQuery(ResourceRelation.class)
                        .eq(ResourceRelation::getParentId, scopeId)
                        .eq(ResourceRelation::getParentType, scopeType));
        Set<Long> visitedEdgeIds = new HashSet<>();
        for (ResourceRelation edge : childEdges) {
            deleteByEdgeRecursively(edge, visitedEdgeIds);
        }
    }

    /**
     * 后序遍历删除：先删子孙，再删当前子节点，最后删当前关系边，避免出现孤儿对象。
     */
    private void deleteByEdgeRecursively(ResourceRelation edge, Set<Long> visitedEdgeIds) {
        if (edge == null || edge.getId() == null || !visitedEdgeIds.add(edge.getId())) {
            return;
        }
        ResourceKindEnum childType = edge.getChildType();
        if (childType == null) {
            resourceRelationMapper.deleteById(edge.getId());
            return;
        }
        ScopeTypeEnum childScopeType = childType.toScopeTypeOrNull();
        if (childScopeType != null) {
            List<ResourceRelation> grandChildren = resourceRelationMapper.selectList(
                    Wrappers.lambdaQuery(ResourceRelation.class)
                            .eq(ResourceRelation::getParentId, edge.getChildId())
                            .eq(ResourceRelation::getParentType, childScopeType));
            for (ResourceRelation childEdge : grandChildren) {
                deleteByEdgeRecursively(childEdge, visitedEdgeIds);
            }
        }

        // 删除当前节点实体与成员关系（仅 ScopeType 对齐资源）。
        if (childScopeType != null) {
            scopeMembershipMapper.delete(Wrappers.lambdaQuery(ScopeMembership.class)
                    .eq(ScopeMembership::getScopeId, edge.getChildId())
                    .eq(ScopeMembership::getScopeType, childScopeType));
        }
        switch (childType) {
            case WORKSPACE -> workspaceMapper.deleteById(edge.getChildId());
            case PROJECT -> projectMapper.deleteById(edge.getChildId());
            case APPLICATION -> applicationMapper.deleteById(edge.getChildId());
            case FOLDER -> folderMapper.deleteById(edge.getChildId());
            default -> {
                // 非 Scope 模块实体（如配置/插件）当前模块无直接表访问能力，仅删除关系边避免脏层级。
                //todo 删除配置和插件
            }
        }
        resourceRelationMapper.deleteById(edge.getId());
    }
}
