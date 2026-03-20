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

    /**
     * @param projectId 非空时仅该项目下应用；为空时当前用户参与的全部应用
     * @param name      非空时按应用名称模糊匹配
     */
    PageResult<ApplicationVo> pageApplications(long current, long size, Long projectId, String name);

    void inviteMember(InviteApplicationMemberDto dto);

    void removeMember(RemoveApplicationMemberDto dto);

    void addMemberPermission(AddApplicationMemberPermissionDto dto);

    void removeMemberPermission(RemoveApplicationMemberPermissionDto dto);
}
