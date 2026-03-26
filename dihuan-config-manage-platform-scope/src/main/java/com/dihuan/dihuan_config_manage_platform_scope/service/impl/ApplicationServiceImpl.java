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
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ScopeMembership;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.application.ApplicationVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ScopeMembershipMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ApplicationService;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import com.dihuan.dihuan_config_manage_platform_scope.utils.ScopeDismissUtils;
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
    private ProjectMapper projectMapper;

    @Autowired
    private ResourceRelationService resourceRelationService;

    @Autowired
    private ScopeDismissUtils scopeDismissUtils;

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
        if (!isActiveProjectMember(project.getId(), userId)) {
            throw new DihuanException(ResultCodeEnum.NOT_PROJECT_MEMBER);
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
        scopeDismissUtils.dismissScopeClearChildrenItem(applicationId, ScopeTypeEnum.APPLICATION);
        deleteApplicationScopeMemberships(applicationId);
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
            if (!isActiveProjectMember(project.getId(), userId)) {
                throw new DihuanException(ResultCodeEnum.NOT_PROJECT_MEMBER);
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
    }

    private void deleteApplicationScopeMemberships(Long applicationId) {
        List<ScopeMembership> members = scopeMembershipMapper.selectList(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, applicationId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.APPLICATION));
        for (ScopeMembership m : members) {
            scopeMembershipMapper.deleteById(m.getId());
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

    private boolean isActiveApplicationMember(Long applicationId, Long userId) {
        return findActiveApplicationMembership(applicationId, userId) != null;
    }

    private boolean isActiveProjectMember(Long projectId, Long userId) {
        return scopeMembershipMapper.selectOne(
                Wrappers.lambdaQuery(ScopeMembership.class)
                        .eq(ScopeMembership::getScopeId, projectId)
                        .eq(ScopeMembership::getScopeType, ScopeTypeEnum.PROJECT)
                        .eq(ScopeMembership::getUserId, userId)
                        .last("LIMIT 1")) != null;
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
