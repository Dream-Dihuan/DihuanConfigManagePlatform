package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.application.*;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ApplicationInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ProjectInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMemberPermissionCollectionInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopePermissionItemInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ConfigPermissionCode;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.application.ApplicationVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMemberPermissionCollectionInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopePermissionItemInfoMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ApplicationService;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import com.dihuan.dihuan_config_manage_platform_scope.support.ProjectPermissionHelper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 应用服务实现
 *
 * @author 迪幻
 */
@Service
public class ApplicationServiceImpl extends ServiceImpl<ApplicationMapper, ApplicationInfo> implements ApplicationService {

    private static final long MAX_PAGE_SIZE = 100L;

    @Autowired
    private ScopeMembershipMapper scopeMembershipMapper;

    @Autowired
    private ScopeMemberPermissionCollectionInfoMapper permissionCollectionMapper;

    @Autowired
    private ScopePermissionItemInfoMapper permissionItemMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ProjectPermissionHelper projectPermissionHelper;

    @Autowired
    private ResourceRelationService resourceRelationService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApplicationVo createApplication(CreateApplicationDto dto) {
        if (dto == null || dto.getProjectId() == null || !StringUtils.hasText(dto.getName())) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "项目与应用名称不能为空");
        }
        ProjectInfo project = projectMapper.selectById(dto.getProjectId());
        if (project == null) {
            throw new DihuanException(ResultCodeEnum.PROJECT_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!projectPermissionHelper.canCreateApplicationInProject(project, userId)) {
            throw new DihuanException(ResultCodeEnum.PROJECT_FEATURE_NO_PERMISSION, "您无权在此项目下创建应用（项目创建者默认拥有全部项目权限；其他成员需具备 project.application.create）");
        }
        ApplicationInfo application = ApplicationInfo.builder()
                .name(dto.getName().trim())
                .description(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null)
                .announcement(StringUtils.hasText(dto.getAnnouncement()) ? dto.getAnnouncement().trim() : null)
                .logoUrl(StringUtils.hasText(dto.getLogoUrl()) ? dto.getLogoUrl().trim() : null)
                .createId(userId)
                .build();
        save(application);
        resourceRelationService.linkParentChild(
                dto.getProjectId(), ScopeTypeEnum.PROJECT, application.getId(), ResourceKindEnum.APPLICATION);
        insertApplicationMembership(application.getId(), userId);
        seedDefaultPermissionsForUser(application.getId(), userId);
        return toVo(application);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApplicationVo updateApplication(UpdateApplicationDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "应用ID不能为空");
        }
        ApplicationInfo existing = getById(dto.getId());
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.APPLICATION_NOT_FOUND);
        }
        Long userId = currentUserId();
        assertApplicationOwner(existing, userId);
        boolean changed = false;
        if (dto.getName() != null) {
            if (!StringUtils.hasText(dto.getName().trim())) {
                throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "应用名称不能为空");
            }
            existing.setName(dto.getName().trim());
            changed = true;
        }
        if (dto.getDescription() != null) {
            existing.setDescription(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null);
            changed = true;
        }
        if (dto.getAnnouncement() != null) {
            existing.setAnnouncement(StringUtils.hasText(dto.getAnnouncement()) ? dto.getAnnouncement().trim() : null);
            changed = true;
        }
        if (dto.getLogoUrl() != null) {
            existing.setLogoUrl(StringUtils.hasText(dto.getLogoUrl()) ? dto.getLogoUrl().trim() : null);
            changed = true;
        }
        if (changed) {
            updateById(existing);
        }
        return toVo(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dismissApplication(Long applicationId) {
        if (applicationId == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "应用ID不能为空");
        }
        ApplicationInfo existing = getById(applicationId);
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.APPLICATION_NOT_FOUND);
        }
        assertApplicationOwner(existing, currentUserId());
        deleteApplicationScopeRelations(applicationId);
        resourceRelationService.removeEdgesForApplication(applicationId);
        removeById(applicationId);
    }

    @Override
    public ApplicationVo getApplicationInfo(Long applicationId) {
        if (applicationId == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "应用ID不能为空");
        }
        ApplicationInfo application = getById(applicationId);
        if (application == null) {
            throw new DihuanException(ResultCodeEnum.APPLICATION_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!isActiveApplicationMember(applicationId, userId)) {
            throw new DihuanException(ResultCodeEnum.NOT_APPLICATION_MEMBER);
        }
        return toVo(application);
    }

    @Override
    public PageResult<ApplicationVo> pageApplications(long current, long size, Long projectId, String name) {
        if (current < 1) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "页码必须大于等于 1");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "每页条数须在 1～" + MAX_PAGE_SIZE + " 之间");
        }
        Long userId = currentUserId();
        if (projectId != null) {
            ProjectInfo project = projectMapper.selectById(projectId);
            if (project == null) {
                throw new DihuanException(ResultCodeEnum.PROJECT_NOT_FOUND);
            }
            if (!projectPermissionHelper.canViewApplicationsUnderProject(project, userId)) {
                throw new DihuanException(ResultCodeEnum.PROJECT_FEATURE_NO_PERMISSION, "您无权查看该项目下的应用列表（项目创建者默认拥有全部项目权限；其他成员需具备 project.application.view）");
            }
        }
        Page<ApplicationInfo> page = new Page<>(current, size);
        var result = baseMapper.selectPageByMemberUserId(page, userId, projectId, name);
        List<ApplicationVo> records = result.getRecords().stream().map(this::toVo).collect(Collectors.toList());
        return PageResult.<ApplicationVo>builder()
                .current(result.getCurrent())
                .size(result.getSize())
                .total(result.getTotal())
                .records(records)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inviteMember(InviteApplicationMemberDto dto) {
        if (dto == null || dto.getApplicationId() == null || dto.getUserId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "应用与用户不能为空");
        }
        ApplicationInfo application = requireApplication(dto.getApplicationId());
        assertApplicationOwner(application, currentUserId());
        if (isActiveApplicationMember(dto.getApplicationId(), dto.getUserId())) {
            return;
        }
        insertApplicationMembership(dto.getApplicationId(), dto.getUserId());
        if (dto.getPermissions() != null && !dto.getPermissions().isEmpty()) {
            for (ApplicationPermissionItemDto p : dto.getPermissions()) {
                if (p.getPermissionItemId() == null) {
                    throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "permissionItemId 不能为空");
                }
                upsertMemberPermission(dto.getApplicationId(), dto.getUserId(), p.getPermissionItemId(), p.getPermissionValue());
            }
        } else {
            copyMemberPermissions(dto.getApplicationId(), application.getCreateId(), dto.getUserId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(RemoveApplicationMemberDto dto) {
        if (dto == null || dto.getApplicationId() == null || dto.getUserId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "应用与用户不能为空");
        }
        ApplicationInfo application = requireApplication(dto.getApplicationId());
        assertApplicationOwner(application, currentUserId());
        if (Objects.equals(dto.getUserId(), application.getCreateId())) {
            throw new DihuanException(ResultCodeEnum.CANNOT_KICK_APPLICATION_OWNER);
        }
        ScopeMembership m = findActiveApplicationMembership(dto.getApplicationId(), dto.getUserId());
        if (m == null) {
            return;
        }
        scopeMembershipMapper.deleteById(m.getId());
        List<ScopeMemberPermissionCollectionInfo> perms = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, dto.getApplicationId())
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.APPLICATION)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, dto.getUserId()));
        for (ScopeMemberPermissionCollectionInfo p : perms) {
            permissionCollectionMapper.deleteById(p.getId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMemberPermission(AddApplicationMemberPermissionDto dto) {
        if (dto == null || dto.getApplicationId() == null || dto.getUserId() == null || dto.getPermissionItemId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "参数不完整");
        }
        ApplicationInfo application = requireApplication(dto.getApplicationId());
        assertApplicationOwner(application, currentUserId());
        requireActiveApplicationMember(dto.getApplicationId(), dto.getUserId());
        upsertMemberPermission(dto.getApplicationId(), dto.getUserId(), dto.getPermissionItemId(), dto.getPermissionValue());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMemberPermission(RemoveApplicationMemberPermissionDto dto) {
        if (dto == null || dto.getApplicationId() == null || dto.getUserId() == null || dto.getPermissionItemId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "参数不完整");
        }
        ApplicationInfo application = requireApplication(dto.getApplicationId());
        assertApplicationOwner(application, currentUserId());
        ScopeMemberPermissionCollectionInfo row = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, dto.getApplicationId())
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.APPLICATION)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, dto.getUserId())
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionItemId, dto.getPermissionItemId()));
        if (row == null) {
            return;
        }
        permissionCollectionMapper.deleteById(row.getId());
    }

    private void deleteApplicationScopeRelations(Long applicationId) {
        List<ScopeMembership> members = scopeMembershipMapper.selectList(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, applicationId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.APPLICATION));
        for (ScopeMembership m : members) {
            scopeMembershipMapper.deleteById(m.getId());
        }
        List<ScopeMemberPermissionCollectionInfo> perms = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, applicationId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.APPLICATION));
        for (ScopeMemberPermissionCollectionInfo p : perms) {
            permissionCollectionMapper.deleteById(p.getId());
        }
    }

    private void insertApplicationMembership(Long applicationId, Long userId) {
        ScopeMembership member = ScopeMembership.builder()
                .scopeId(applicationId)
                .scopeType(ScopeTypeEnum.APPLICATION)
                .userId(userId)
                .build();
        scopeMembershipMapper.insert(member);
    }

    private void seedDefaultPermissionsForUser(Long applicationId, Long userId) {
        List<ScopePermissionItemInfo> items = permissionItemMapper.selectList(
                Wrappers.lambdaQuery(ScopePermissionItemInfo.class)
                        .in(ScopePermissionItemInfo::getCode,
                                ConfigPermissionCode.VIEW.getCode(),
                                ConfigPermissionCode.CREATE.getCode(),
                                ConfigPermissionCode.UPDATE.getCode(),
                                ConfigPermissionCode.DELETE.getCode()));
        for (ScopePermissionItemInfo item : items) {
            upsertMemberPermission(applicationId, userId, item.getId(), "");
        }
    }

    private void copyMemberPermissions(Long applicationId, Long fromUserId, Long toUserId) {
        List<ScopeMemberPermissionCollectionInfo> list = permissionCollectionMapper.selectList(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, applicationId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.APPLICATION)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, fromUserId));
        for (ScopeMemberPermissionCollectionInfo row : list) {
            upsertMemberPermission(applicationId, toUserId, row.getPermissionItemId(), row.getPermissionValue());
        }
    }

    private void upsertMemberPermission(Long applicationId, Long userId, Long permissionItemId, String permissionValue) {
        String val = permissionValue != null ? permissionValue : "";
        ScopeMemberPermissionCollectionInfo existing = permissionCollectionMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMemberPermissionCollectionInfo.class)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeId, applicationId)
                        .eq(ScopeMemberPermissionCollectionInfo::getScopeType, ScopeTypeEnum.APPLICATION)
                        .eq(ScopeMemberPermissionCollectionInfo::getUserId, userId)
                        .eq(ScopeMemberPermissionCollectionInfo::getPermissionItemId, permissionItemId));
        if (existing == null) {
            ScopeMemberPermissionCollectionInfo row = ScopeMemberPermissionCollectionInfo.builder()
                    .scopeId(applicationId)
                    .scopeType(ScopeTypeEnum.APPLICATION)
                    .userId(userId)
                    .permissionItemId(permissionItemId)
                    .permissionValue(val)
                    .build();
            permissionCollectionMapper.insert(row);
        } else {
            existing.setPermissionValue(val);
            permissionCollectionMapper.updateById(existing);
        }
    }

    private ApplicationInfo requireApplication(Long applicationId) {
        ApplicationInfo a = getById(applicationId);
        if (a == null) {
            throw new DihuanException(ResultCodeEnum.APPLICATION_NOT_FOUND);
        }
        return a;
    }

    private static void assertApplicationOwner(ApplicationInfo application, Long userId) {
        if (!Objects.equals(application.getCreateId(), userId)) {
            throw new DihuanException(ResultCodeEnum.APPLICATION_NO_PERMISSION);
        }
    }

    private void requireActiveApplicationMember(Long applicationId, Long userId) {
        if (!isActiveApplicationMember(applicationId, userId)) {
            throw new DihuanException(ResultCodeEnum.NOT_APPLICATION_MEMBER, "目标用户不是该应用成员");
        }
    }

    private boolean isActiveApplicationMember(Long applicationId, Long userId) {
        return findActiveApplicationMembership(applicationId, userId) != null;
    }

    private ScopeMembership findActiveApplicationMembership(Long applicationId, Long userId) {
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, applicationId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.APPLICATION)
                        .eq(ScopeMembership::getUserId, userId));
    }

    private ApplicationVo toVo(ApplicationInfo a) {
        ApplicationVo vo = new ApplicationVo();
        BeanUtils.copyProperties(a, vo);
        vo.setProjectId(resourceRelationService.findProjectIdForApplication(a.getId()));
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
