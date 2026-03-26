package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ResourceRelationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author 迪幻
 */
@Service
public class ResourceRelationServiceImpl extends ServiceImpl<ResourceRelationMapper, ResourceRelation>
        implements ResourceRelationService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void linkParentChild(Long parentId, ScopeTypeEnum parentType, Long childId, ResourceKindEnum childType) {
        if (parentId == null || parentType == null || childId == null || childType == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "资源关系参数不完整");
        }
        assertAllowedParentForChild(parentType, childType);
        assertNoCycle(parentId, parentType, childId, childType);
        ResourceRelation existing = findParentEdge(childId, childType);
        if (existing != null) {
            if (!existing.getParentId().equals(parentId) || !Objects.equals(existing.getParentType(), parentType)) {
                throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "子资源已绑定其他父资源");
            }
            return;
        }
        ResourceRelation row = ResourceRelation.builder()
                .parentId(parentId)
                .parentType(parentType)
                .childId(childId)
                .childType(childType)
                .build();
        save(row);
    }

    /**
     * 防止新增边后形成环：
     * 从拟新增的父节点开始沿父链向上回溯，若能回到拟新增的子节点，则会成环。
     */
    private void assertNoCycle(Long parentId, ScopeTypeEnum parentType, Long childId, ResourceKindEnum childType) {
        ScopeTypeEnum childScopeType = childType.toScopeTypeOrNull();
        if (childScopeType == null) {
            return;
        }
        if (Objects.equals(parentId, childId) && parentType == childScopeType) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_RELATION_PARENT_CHILD_MISMATCH, "资源关系不合法：不允许形成环形引用");
        }
        Long currentId = parentId;
        ScopeTypeEnum currentType = parentType;
        Set<String> visited = new HashSet<>();
        while (currentId != null && currentType != null) {
            String nodeKey = currentType.getCode() + ":" + currentId;
            if (!visited.add(nodeKey)) {
                // 历史脏数据出现环时，避免死循环。
                break;
            }
            if (Objects.equals(currentId, childId) && currentType == childScopeType) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_RELATION_PARENT_CHILD_MISMATCH, "资源关系不合法：不允许形成环形引用");
            }
            ResourceKindEnum currentChildKind = ResourceKindEnum.fromScopeType(currentType);
            if (currentChildKind == null) {
                break;
            }
            ResourceRelation parentEdge = findParentEdge(currentId, currentChildKind);
            if (parentEdge == null) {
                break;
            }
            currentId = parentEdge.getParentId();
            currentType = parentEdge.getParentType();
        }
    }

    @Override
    public ResourceRelation findParentEdge(Long childId, ResourceKindEnum childType) {
        if (childId == null || childType == null) {
            return null;
        }
        return getOne(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getChildId, childId)
                .eq(ResourceRelation::getChildType, childType)
                .last("LIMIT 1"));
    }

    @Override
    public List<ResourceRelation> listChildEdges(Long parentId, ScopeTypeEnum parentType) {
        if (parentId == null || parentType == null) {
            return List.of();
        }
        return list(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getParentId, parentId)
                .eq(ResourceRelation::getParentType, parentType));
    }

    /**
     * 项目只能从属于工作域；应用只能从属于项目。其余子类型父容器不限。
     */
    private static void assertAllowedParentForChild(ScopeTypeEnum parentType, ResourceKindEnum childType) {
        if (childType == ResourceKindEnum.PROJECT && parentType != ScopeTypeEnum.WORKSPACE) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_RELATION_PARENT_CHILD_MISMATCH, "项目仅能从属于工作域");
        }
        if (childType == ResourceKindEnum.APPLICATION && parentType != ScopeTypeEnum.PROJECT) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_RELATION_PARENT_CHILD_MISMATCH, "应用仅能从属于项目");
        }
    }

    @Override
    public Long findWorkspaceIdForProject(Long projectId) {
        ResourceRelation edge = findParentEdge(projectId, ResourceKindEnum.PROJECT);
        if (edge == null || edge.getParentType() != ScopeTypeEnum.WORKSPACE) {
            return null;
        }
        return edge.getParentId();
    }

    @Override
    public Long findProjectIdForApplication(Long applicationId) {
        ResourceRelation edge = findParentEdge(applicationId, ResourceKindEnum.APPLICATION);
        if (edge == null || edge.getParentType() != ScopeTypeEnum.PROJECT) {
            return null;
        }
        return edge.getParentId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEdgesForWorkspace(Long workspaceId) {
        if (workspaceId == null) {
            return;
        }
        remove(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getParentId, workspaceId)
                .eq(ResourceRelation::getParentType, ScopeTypeEnum.WORKSPACE));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEdgesForProject(Long projectId) {
        if (projectId == null) {
            return;
        }
        remove(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getChildId, projectId)
                .eq(ResourceRelation::getChildType, ResourceKindEnum.PROJECT));
        remove(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getParentId, projectId)
                .eq(ResourceRelation::getParentType, ScopeTypeEnum.PROJECT));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEdgesForApplication(Long applicationId) {
        if (applicationId == null) {
            return;
        }
        remove(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getChildId, applicationId)
                .eq(ResourceRelation::getChildType, ResourceKindEnum.APPLICATION));
        remove(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getParentId, applicationId)
                .eq(ResourceRelation::getParentType, ScopeTypeEnum.APPLICATION));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEdgesForFolder(Long folderId) {
        if (folderId == null) {
            return;
        }
        remove(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getChildId, folderId)
                .eq(ResourceRelation::getChildType, ResourceKindEnum.FOLDER));
        remove(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getParentId, folderId)
                .eq(ResourceRelation::getParentType, ScopeTypeEnum.FOLDER));
    }
}
