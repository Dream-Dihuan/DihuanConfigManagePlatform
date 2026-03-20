package com.dihuan.dihuan_config_manage_platform_scope.service;

import com.dihuan.dihuan_config_manage_platform_model.dto.project.*;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.project.ProjectVo;

/**
 * 项目服务
 *
 * @author 迪幻
 */
public interface ProjectService {

    ProjectVo createProject(CreateProjectDto dto);

    ProjectVo updateProject(UpdateProjectDto dto);

    void dismissProject(Long projectId);

    ProjectVo getProjectInfo(Long projectId);

    /**
     * @param workspaceId 非空时仅该工作域下项目；为空时当前用户参与的全部项目
     * @param name          非空时按项目名称模糊匹配
     */
    PageResult<ProjectVo> pageProjectInfos(long current, long size, Long workspaceId, String name);

    void inviteMember(InviteProjectMemberDto dto);

    void removeMember(RemoveProjectMemberDto dto);

    void addMemberPermission(AddProjectMemberPermissionDto dto);

    void removeMemberPermission(RemoveProjectMemberPermissionDto dto);
}
