package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.CreateFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.DeleteFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.UpdateFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.resource.FolderInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.resource.FolderVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.FolderMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.FolderService;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import com.dihuan.dihuan_config_manage_platform_scope.utils.ScopeDismissUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * @author 迪幻
 */
@Service
public class FolderServiceImpl extends ServiceImpl<FolderMapper, FolderInfo> implements FolderService {

    @Autowired
    private ResourceRelationService resourceRelationService;

    @Autowired
    private WorkspaceMapper workspaceMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ApplicationMapper applicationMapper;

    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;

    @Autowired
    private ScopeDismissUtils scopeDismissUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FolderVo createFolder(CreateFolderDto dto) {
        if (dto == null || dto.getParentId() == null || dto.getParentType() == null || !StringUtils.hasText(dto.getName())) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "父容器与文件夹名称不能为空");
        }
        assertParentEntityExists(dto.getParentId(), dto.getParentType());
        Long userId = currentUserId();
        assertCanCreateUnderParent(dto.getParentType(), dto.getParentId(), userId);

        FolderInfo folder = FolderInfo.builder()
                .name(dto.getName().trim())
                .description(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null)
                .createId(userId)
                .build();
        save(folder);
        resourceRelationService.linkParentChild(dto.getParentId(), dto.getParentType(), folder.getId(), ResourceKindEnum.FOLDER);
        return toVo(folder);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FolderVo updateFolder(UpdateFolderDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "文件夹ID不能为空");
        }
        FolderInfo existing = getById(dto.getId());
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.FOLDER_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!Objects.equals(existing.getCreateId(), userId)) {
            throw new DihuanException(ResultCodeEnum.FOLDER_NO_PERMISSION);
        }
        boolean changed = false;
        if (dto.getName() != null) {
            if (!StringUtils.hasText(dto.getName().trim())) {
                throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "文件夹名称不能为空");
            }
            existing.setName(dto.getName().trim());
            changed = true;
        }
        if (dto.getDescription() != null) {
            existing.setDescription(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null);
            changed = true;
        }
        if (changed) {
            updateById(existing);
        }
        return toVo(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFolder(DeleteFolderDto dto) {
        if (dto == null || dto.getFolderId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "文件夹ID不能为空");
        }
        FolderInfo existing = getById(dto.getFolderId());
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.FOLDER_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!Objects.equals(existing.getCreateId(), userId)) {
            throw new DihuanException(ResultCodeEnum.FOLDER_NO_PERMISSION);
        }
        scopeDismissUtils.dismissScopeClearChildrenItem(dto.getFolderId(), ScopeTypeEnum.FOLDER);
        resourceRelationService.removeEdgesForFolder(dto.getFolderId());
        removeById(dto.getFolderId());
    }

    private void assertParentEntityExists(long parentId, ScopeTypeEnum pType) {
        boolean ok = switch (pType) {
            case WORKSPACE -> workspaceMapper.selectById(parentId) != null;
            case PROJECT -> projectMapper.selectById(parentId) != null;
            case APPLICATION -> applicationMapper.selectById(parentId) != null;
            case FOLDER -> getBaseMapper().selectById(parentId) != null;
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
                FolderInfo parentFolder = getById(parentId);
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
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, scopeId)
                        .eq(ScopeMembership::getScopeType, scopeType)
                        .eq(ScopeMembership::getUserId, userId)
                        .last("LIMIT 1")) != null;
    }

    private static FolderVo toVo(FolderInfo f) {
        FolderVo vo = new FolderVo();
        BeanUtils.copyProperties(f, vo);
        return vo;
    }

    private static Long currentUserId() {
        Object loginIdObj = StpUtil.getLoginId();
        if (loginIdObj instanceof Long) {
            return (Long) loginIdObj;
        }
        return Long.parseLong(loginIdObj.toString());
    }
}
