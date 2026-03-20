package com.dihuan.dihuan_config_manage_platform_scope.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.project.*;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.project.ProjectVo;
import com.dihuan.dihuan_config_manage_platform_scope.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 项目管理
 *
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/scope/project")
@Tag(name = "项目管理", description = "项目相关接口（成员与权限维度为 scope_type=project）")
public class ProjectController {

    private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);

    @Autowired
    private ProjectService projectService;

    @PostMapping("/create")
    @Operation(summary = "创建项目", description = "工作域创建者默认拥有全部工作域权限（含创建项目）；其他成员须具备集合表中的 workspace.project.create")
    public Result<ProjectVo> createProject(@RequestBody CreateProjectDto dto) {
        logger.info("【创建项目】{}", dto);
        return Result.success(projectService.createProject(dto));
    }

    @DeleteMapping("/dismiss")
    @Operation(summary = "解散项目", description = "仅项目创建者；逻辑删除项目及下属成员、权限行")
    public Result<Void> dismissProject(@RequestBody DismissProjectDto dto) {
        logger.info("【解散项目】projectId: {}", dto != null ? dto.getProjectId() : null);
        projectService.dismissProject(dto != null ? dto.getProjectId() : null);
        return Result.success();
    }

    @PostMapping("/member/invite")
    @Operation(summary = "邀请成员", description = "仅创建者；已存在有效成员时幂等成功；未传 permissions 时复制创建者在本项目下的权限项")
    public Result<Void> inviteMember(@RequestBody InviteProjectMemberDto dto) {
        logger.info("【项目邀请成员】{}", dto);
        projectService.inviteMember(dto);
        return Result.success();
    }

    @DeleteMapping("/member/delete")
    @Operation(summary = "踢出成员", description = "仅创建者；不可踢创建者；目标非成员时幂等成功")
    public Result<Void> removeMember(@RequestBody RemoveProjectMemberDto dto) {
        logger.info("【项目踢出成员】{}", dto);
        projectService.removeMember(dto);
        return Result.success();
    }

    @PostMapping("/member/permission/add")
    @Operation(summary = "为成员添加权限", description = "仅创建者；目标须为有效成员；同权限项已存在则更新值")
    public Result<Void> addMemberPermission(@RequestBody AddProjectMemberPermissionDto dto) {
        logger.info("【项目成员添加权限】{}", dto);
        projectService.addMemberPermission(dto);
        return Result.success();
    }

    @DeleteMapping("/member/permission/remove")
    @Operation(summary = "移除成员权限", description = "仅创建者；权限行不存在时幂等成功")
    public Result<Void> removeMemberPermission(@RequestBody RemoveProjectMemberPermissionDto dto) {
        logger.info("【项目成员移除权限】{}", dto);
        projectService.removeMemberPermission(dto);
        return Result.success();
    }

    @PostMapping("/info/update")
    @Operation(summary = "更新项目信息", description = "部分更新；仅创建者")
    public Result<ProjectVo> updateProjectInfo(@RequestBody UpdateProjectDto dto) {
        logger.info("【更新项目】{}", dto);
        return Result.success(projectService.updateProject(dto));
    }

    @GetMapping("/info")
    @Operation(summary = "项目详情", description = "仅项目成员可见")
    public Result<ProjectVo> getProjectInfo(
            @Parameter(description = "项目ID", required = true) @RequestParam Long projectId) {
        logger.info("【项目详情】projectId: {}", projectId);
        return Result.success(projectService.getProjectInfo(projectId));
    }

    @GetMapping("/info/page")
    @Operation(summary = "分页列出我参与的项目", description = "未传 workspaceId：返回当前用户作为成员的全部项目。传入 workspaceId 时：工作域创建者默认可浏览；其他成员须具备 workspace.project.view")
    public Result<PageResult<ProjectVo>> pageProjectInfos(
            @Parameter(description = "当前页，从 1 开始", required = true) @RequestParam long current,
            @Parameter(description = "每页条数，最大 100", required = true) @RequestParam long size,
            @Parameter(description = "可选，所属工作域ID") @RequestParam(required = false) Long workspaceId) {
        logger.info("【项目分页】current={}, size={}, workspaceId={}", current, size, workspaceId);
        return Result.success(projectService.pageProjectInfos(current, size, workspaceId));
    }
}
