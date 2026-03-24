package com.dihuan.dihuan_config_manage_platform_configuration.service.support;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_configuration.mapper.BindApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_configuration.mapper.BindFolderMapper;
import com.dihuan.dihuan_config_manage_platform_configuration.mapper.BindProjectMapper;
import com.dihuan.dihuan_config_manage_platform_configuration.mapper.BindResourceRelationMapper;
import com.dihuan.dihuan_config_manage_platform_configuration.mapper.BindScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_configuration.mapper.BindWorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;
import com.dihuan.dihuan_config_manage_platform_model.entity.resource.FolderInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 将配置挂到资源树 {@code resource_relation}；挂载前校验父容器存在及当前用户是否可在其下创建子资源（成员或文件夹创建者）。
 */
@Service
public class ResourceTreeBindService {

    @Autowired
    private BindWorkspaceMapper bindWorkspaceMapper;

    @Autowired
    private BindProjectMapper bindProjectMapper;

    @Autowired
    private BindApplicationMapper bindApplicationMapper;

    @Autowired
    private BindFolderMapper bindFolderMapper;

    @Autowired
    private BindResourceRelationMapper bindResourceRelationMapper;

    @Autowired
    private BindScopeMembershipMapper bindScopeMembershipMapper;

    /**
     * 校验父节点存在、当前用户有权在其下挂载子资源，并写入父子边（子类型为配置）。
     */
    public void bindConfigurationToParent(Long parentId, ScopeTypeEnum parentType, Long configurationId, Long userId) {
        if (parentId == null || parentType == null || configurationId == null || userId == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "父容器与配置ID不能为空");
        }
        assertParentEntityExists(parentId, parentType);
        assertCanCreateUnderParent(parentType, parentId, userId);
        linkParentChild(parentId, parentType, configurationId, ResourceKindEnum.CONFIGURATION);
    }

    private void assertParentEntityExists(long parentId, ScopeTypeEnum pType) {
        boolean ok = switch (pType) {
            case WORKSPACE -> bindWorkspaceMapper.selectById(parentId) != null;
            case PROJECT -> bindProjectMapper.selectById(parentId) != null;
            case APPLICATION -> bindApplicationMapper.selectById(parentId) != null;
            case FOLDER -> bindFolderMapper.selectById(parentId) != null;
        };
        if (!ok) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_PARENT_ENTITY_NOT_FOUND);
        }
    }

    private void assertCanCreateUnderParent(ScopeTypeEnum parentType, Long parentId, Long userId) {
        switch (parentType) {
            case WORKSPACE -> {
                if (!isActiveScopeMember(parentId, ScopeTypeEnum.WORKSPACE, userId)) {
                    throw new DihuanException(ResultCodeEnum.NOT_WORKSPACE_MEMBER);
                }
            }
            case PROJECT -> {
                if (!isActiveScopeMember(parentId, ScopeTypeEnum.PROJECT, userId)) {
                    throw new DihuanException(ResultCodeEnum.NOT_PROJECT_MEMBER);
                }
            }
            case APPLICATION -> {
                if (!isActiveScopeMember(parentId, ScopeTypeEnum.APPLICATION, userId)) {
                    throw new DihuanException(ResultCodeEnum.NOT_APPLICATION_MEMBER);
                }
            }
            case FOLDER -> {
                FolderInfo parentFolder = bindFolderMapper.selectById(parentId);
                if (parentFolder == null) {
                    throw new DihuanException(ResultCodeEnum.FOLDER_NOT_FOUND);
                }
                if (!Objects.equals(parentFolder.getCreateId(), userId)) {
                    throw new DihuanException(ResultCodeEnum.FOLDER_NO_PERMISSION);
                }
            }
        }
    }

    private boolean isActiveScopeMember(Long scopeId, ScopeTypeEnum scopeType, Long userId) {
        return bindScopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, scopeId)
                        .eq(ScopeMembership::getScopeType, scopeType)
                        .eq(ScopeMembership::getUserId, userId)
                        .last("LIMIT 1")) != null;
    }

    private void linkParentChild(Long parentId, ScopeTypeEnum parentType, Long childId, ResourceKindEnum childType) {
        assertAllowedParentForChild(parentType, childType);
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
        bindResourceRelationMapper.insert(row);
    }

    private static void assertAllowedParentForChild(ScopeTypeEnum parentType, ResourceKindEnum childType) {
        if (childType == ResourceKindEnum.PROJECT && parentType != ScopeTypeEnum.WORKSPACE) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_RELATION_PARENT_CHILD_MISMATCH, "项目仅能从属于工作域");
        }
        if (childType == ResourceKindEnum.APPLICATION && parentType != ScopeTypeEnum.PROJECT) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_RELATION_PARENT_CHILD_MISMATCH, "应用仅能从属于项目");
        }
    }

    private ResourceRelation findParentEdge(Long childId, ResourceKindEnum childType) {
        if (childId == null || childType == null) {
            return null;
        }
        return bindResourceRelationMapper.selectOne(Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getChildId, childId)
                .eq(ResourceRelation::getChildType, childType)
                .last("LIMIT 1"));
    }
}
