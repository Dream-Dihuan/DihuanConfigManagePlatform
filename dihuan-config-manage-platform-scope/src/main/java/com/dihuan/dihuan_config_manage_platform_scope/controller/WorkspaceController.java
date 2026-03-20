package com.dihuan.dihuan_config_manage_platform_scope.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.*;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import com.dihuan.dihuan_config_manage_platform_scope.service.WorkspaceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 工作域管理
 *
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/scope/workspace")
@Tag(name = "工作域管理", description = "工作域相关接口")
public class WorkspaceController {

    private static final Logger logger = LoggerFactory.getLogger(WorkspaceController.class);

    @Autowired
    private WorkspaceService workspaceService;

    @PostMapping("/create")
    @Operation(summary = "创建工作域", description = "当前登录用户为创建者；写入成员关系及工作域类型下已配置的默认权限项（若有）")
    public Result<WorkspaceVo> createWorkspace(@RequestBody CreateWorkspaceDto dto) {
        logger.info("【创建工作域】传入参数: {}", dto);
        return Result.success(workspaceService.createWorkspace(dto));
    }

    @DeleteMapping("/dismiss")
    @Operation(summary = "解散工作域", description = "仅创建者；逻辑删除工作域及下属成员、权限行")
    public Result<Void> dismissWorkspace(@RequestBody DismissWorkspaceDto dto) {
        logger.info("【解散工作域】workspaceId: {}", dto != null ? dto.getWorkspaceId() : null);
        workspaceService.dismissWorkspace(dto != null ? dto.getWorkspaceId() : null);
        return Result.success();
    }

    @PostMapping("/member/invite")
    @Operation(summary = "邀请成员", description = "仅创建者；已存在有效成员时幂等成功；未传 permissions 时复制创建者权限项")
    public Result<Void> inviteMember(@RequestBody InviteWorkspaceMemberDto dto) {
        logger.info("【邀请成员】{}", dto);
        workspaceService.inviteMember(dto);
        return Result.success();
    }

    @DeleteMapping("/member/delete")
    @Operation(summary = "踢出成员", description = "仅创建者；不可踢创建者；目标非成员时幂等成功")
    public Result<Void> removeMember(@RequestBody RemoveWorkspaceMemberDto dto) {
        logger.info("【踢出成员】{}", dto);
        workspaceService.removeMember(dto);
        return Result.success();
    }

    @PostMapping("/member/permission/add")
    @Operation(summary = "为成员添加权限", description = "仅创建者；目标须为有效成员；同权限项已存在则更新值")
    public Result<Void> addMemberPermission(@RequestBody AddWorkspaceMemberPermissionDto dto) {
        logger.info("【成员添加权限】{}", dto);
        workspaceService.addMemberPermission(dto);
        return Result.success();
    }

    @DeleteMapping("/member/permission/remove")
    @Operation(summary = "移除成员权限", description = "仅创建者；权限行不存在时幂等成功")
    public Result<Void> removeMemberPermission(@RequestBody RemoveWorkspaceMemberPermissionDto dto) {
        logger.info("【成员移除权限】{}", dto);
        workspaceService.removeMemberPermission(dto);
        return Result.success();
    }

    @PostMapping("/info/update")
    @Operation(summary = "更新工作域信息", description = "部分更新；仅创建者")
    public Result<WorkspaceVo> updateWorkspaceInfo(@RequestBody UpdateWorkspaceDto dto) {
        logger.info("【更新工作域】{}", dto);
        return Result.success(workspaceService.updateWorkspace(dto));
    }

    @GetMapping("/info")
    @Operation(summary = "工作域详情", description = "仅成员可见")
    public Result<WorkspaceVo> getWorkspaceInfo(
            @Parameter(description = "工作域ID", required = true) @RequestParam Long workspaceId) {
        logger.info("【工作域详情】workspaceId: {}", workspaceId);
        return Result.success(workspaceService.getWorkspaceInfo(workspaceId));
    }

    @GetMapping("/info/page")
    @Operation(summary = "分页列出我的工作域", description = "仅包含当前用户为有效成员且工作域未删除的记录")
    public Result<PageResult<WorkspaceVo>> pageWorkspaceInfos(
            @Parameter(description = "当前页，从 1 开始", required = true) @RequestParam long current,
            @Parameter(description = "每页条数，最大 100", required = true) @RequestParam long size) {
        logger.info("【工作域分页】current={}, size={}", current, size);
        return Result.success(workspaceService.pageWorkspaceInfos(current, size));
    }
}
