package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.CreateWorkspaceDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.workspace.Workspace;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.WorkspaceService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 工作域服务实现
 *
 * @author 迪幻
 */
@Service
public class WorkspaceServiceImpl extends ServiceImpl<WorkspaceMapper, Workspace> implements WorkspaceService {

    @Override
    public WorkspaceVo createWorkspace(CreateWorkspaceDto dto) {
        if (dto == null || !StringUtils.hasText(dto.getName())) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "工作域名称不能为空");
        }
        Object loginIdObj = StpUtil.getLoginId();
        Long creatorId;
        if (loginIdObj instanceof Long) {
            creatorId = (Long) loginIdObj;
        } else {
            creatorId = Long.parseLong(loginIdObj.toString());
        }
        Workspace workspace = Workspace.builder()
                .name(dto.getName().trim())
                .description(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null)
                .announcement(StringUtils.hasText(dto.getAnnouncement()) ? dto.getAnnouncement().trim() : null)
                .avatarUrl(StringUtils.hasText(dto.getAvatarUrl()) ? dto.getAvatarUrl().trim() : null)
                .creatorId(creatorId)
                .build();
        save(workspace);
        WorkspaceVo vo = new WorkspaceVo();
        BeanUtils.copyProperties(workspace, vo);
        return vo;
    }
}
