package com.dihuan.dihuan_config_manage_platform_scope.service;

import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.CreateWorkspaceDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.UpdateWorkspaceDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;

/**
 * 工作域服务
 *
 * @author 迪幻
 */
public interface WorkspaceService {

    /**
     * 创建工作域（当前登录用户为创建者）
     *
     * @param dto 创建参数
     * @return 创建后的工作域信息
     */
    WorkspaceVo createWorkspace(CreateWorkspaceDto dto);

    /**
     * 更新工作域（仅创建者可操作）；仅 dto 中非 null 的字段会更新
     *
     * @param dto 更新参数
     * @return 更新后的工作域信息
     */
    WorkspaceVo updateWorkspace(UpdateWorkspaceDto dto);

    /**
     * 删除工作域（仅创建者可操作）
     *
     * @param id 工作域ID
     */
    void deleteWorkspace(Long id);
}
