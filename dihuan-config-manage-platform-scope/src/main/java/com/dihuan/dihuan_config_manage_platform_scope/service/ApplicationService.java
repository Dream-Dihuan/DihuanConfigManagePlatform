package com.dihuan.dihuan_config_manage_platform_scope.service;

import com.dihuan.dihuan_config_manage_platform_model.dto.application.*;
import com.dihuan.dihuan_config_manage_platform_model.vo.application.ApplicationVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;

/**
 * 应用服务
 *
 * @author 迪幻
 */
public interface ApplicationService {

    ApplicationVo createApplication(CreateApplicationDto dto);

    ApplicationVo updateApplication(UpdateApplicationDto dto);

    void dismissApplication(Long applicationId);

    ApplicationVo getApplicationInfo(Long applicationId);

    PageResult<ApplicationVo> pageApplications(long current, long size, Long projectId);

    void inviteMember(InviteApplicationMemberDto dto);

    void removeMember(RemoveApplicationMemberDto dto);

    void addMemberPermission(AddApplicationMemberPermissionDto dto);

    void removeMemberPermission(RemoveApplicationMemberPermissionDto dto);
}
