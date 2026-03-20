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

    PageResult<ProjectVo> pageProjectInfos(long current, long size, Long workspaceId);

    void inviteMember(InviteProjectMemberDto dto);

    void removeMember(RemoveProjectMemberDto dto);

    void addMemberPermission(AddProjectMemberPermissionDto dto);

    void removeMemberPermission(RemoveProjectMemberPermissionDto dto);
}
