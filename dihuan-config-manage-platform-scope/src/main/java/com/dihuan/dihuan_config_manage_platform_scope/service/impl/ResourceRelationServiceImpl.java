package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ResourceRelationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author 迪幻
 */
@Service
public class ResourceRelationServiceImpl extends ServiceImpl<ResourceRelationMapper, ResourceRelation>
        implements ResourceRelationService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void linkParentChild(Long parentId, ResourceKindEnum parentType, Long childId, ResourceKindEnum childType) {
        if (parentId == null || parentType == null || childId == null || childType == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "资源关系参数不完整");
        }
        ResourceRelation existing = findParentEdge(childId, childType);
        if (existing != null) {
            if (!existing.getParentId().equals(parentId) || existing.getParentType() != parentType) {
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
    public List<ResourceRelation> listChildEdges(Long parentId, ResourceKindEnum parentType) {
        if (parentId == null || parentType == null) {
            return List.of();
        }
        return list(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getParentId, parentId)
                .eq(ResourceRelation::getParentType, parentType));
    }

    @Override
    public Long findWorkspaceIdForProject(Long projectId) {
        ResourceRelation edge = findParentEdge(projectId, ResourceKindEnum.PROJECT);
        if (edge == null || edge.getParentType() != ResourceKindEnum.WORKSPACE) {
            return null;
        }
        return edge.getParentId();
    }

    @Override
    public Long findProjectIdForApplication(Long applicationId) {
        ResourceRelation edge = findParentEdge(applicationId, ResourceKindEnum.APPLICATION);
        if (edge == null || edge.getParentType() != ResourceKindEnum.PROJECT) {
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
                .eq(ResourceRelation::getParentType, ResourceKindEnum.WORKSPACE));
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
                .eq(ResourceRelation::getParentType, ResourceKindEnum.PROJECT));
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
                .eq(ResourceRelation::getParentType, ResourceKindEnum.APPLICATION));
    }
}
