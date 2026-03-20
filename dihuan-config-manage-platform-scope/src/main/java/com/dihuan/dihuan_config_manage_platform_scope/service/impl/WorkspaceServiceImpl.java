package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.CreateWorkspaceDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.UpdateWorkspaceDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.WorkspaceService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * 工作域服务实现
 *
 * @author 迪幻
 */
@Service
public class WorkspaceServiceImpl extends ServiceImpl<WorkspaceMapper, WorkspaceInfo> implements WorkspaceService {

    @Override
    public WorkspaceVo createWorkspace(CreateWorkspaceDto dto) {
        if (dto == null || !StringUtils.hasText(dto.getName())) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域名称不能为空");
        }
        Long creatorId = currentUserId();
        WorkspaceInfo workspace = WorkspaceInfo.builder()
                .name(dto.getName().trim())
                .description(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null)
                .announcement(StringUtils.hasText(dto.getAnnouncement()) ? dto.getAnnouncement().trim() : null)
                .logoUrl(StringUtils.hasText(dto.getLogoUrl()) ? dto.getLogoUrl().trim() : null)
                .creatorId(creatorId)
                .build();
        save(workspace);
        WorkspaceVo vo = new WorkspaceVo();
        BeanUtils.copyProperties(workspace, vo);
        return vo;
    }

    @Override
    public WorkspaceVo updateWorkspace(UpdateWorkspaceDto dto) {
        if (dto == null || dto.getId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域ID不能为空");
        }
        WorkspaceInfo existing = getById(dto.getId());
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!Objects.equals(existing.getCreatorId(), userId)) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NO_PERMISSION);
        }
        boolean changed = false;
        if (dto.getName() != null) {
            if (!StringUtils.hasText(dto.getName().trim())) {
                throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域名称不能为空");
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
        WorkspaceVo vo = new WorkspaceVo();
        BeanUtils.copyProperties(existing, vo);
        return vo;
    }

    @Override
    public void deleteWorkspace(Long id) {
        if (id == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域ID不能为空");
        }
        WorkspaceInfo existing = getById(id);
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NOT_FOUND);
        }
        Long userId = currentUserId();
        if (!Objects.equals(existing.getCreatorId(), userId)) {
            throw new DihuanException(ResultCodeEnum.WORKSPACE_NO_PERMISSION);
        }
        removeById(id);
    }

    private static Long currentUserId() {
        Object loginIdObj = StpUtil.getLoginId();
        if (loginIdObj instanceof Long) {
            return (Long) loginIdObj;
        }
        return Long.parseLong(loginIdObj.toString());
    }
}
