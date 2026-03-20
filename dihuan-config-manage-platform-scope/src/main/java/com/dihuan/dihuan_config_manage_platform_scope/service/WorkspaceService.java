package com.dihuan.dihuan_config_manage_platform_scope.service;

import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.*;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;

/**
 * 工作域服务
 *
 * @author 迪幻
 */
public interface WorkspaceService {

    /**
     * 创建工作域（当前登录用户为创建者）
     */
    WorkspaceVo createWorkspace(CreateWorkspaceDto dto);

    /**
     * 更新工作域（仅创建者可操作）；仅 dto 中非 null 的字段会更新
     */
    WorkspaceVo updateWorkspace(UpdateWorkspaceDto dto);

    /**
     * 解散工作域（仅创建者）；逻辑删除工作域及其成员关系、成员权限行
     */
    void dismissWorkspace(Long workspaceId);

    /**
     * 工作域详情（仅成员）
     */
    WorkspaceVo getWorkspaceInfo(Long workspaceId);

    /**
     * 分页：当前用户作为成员的工作域；{@code name} 非空时按名称模糊匹配
     */
    PageResult<WorkspaceVo> pageWorkspaceInfos(long current, long size, String name);

    /**
     * 邀请成员（仅创建者）
     */
    void inviteMember(InviteWorkspaceMemberDto dto);

    /**
     * 踢出成员（仅创建者）
     */
    void removeMember(RemoveWorkspaceMemberDto dto);

    /**
     * 为成员添加/更新权限项（仅创建者）
     */
    void addMemberPermission(AddWorkspaceMemberPermissionDto dto);

    /**
     * 移除成员权限项（仅创建者）；不存在则幂等成功
     */
    void removeMemberPermission(RemoveWorkspaceMemberPermissionDto dto);
}
