package com.dihuan.dihuan_config_manage_platform_scope.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.project.*;
import com.dihuan.dihuan_config_manage_platform_model.vo.project.ProjectVo;
import com.dihuan.dihuan_config_manage_platform_scope.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "项目管理", description = "项目相关接口（成员维度 scope_type=project）")
public class ProjectController {

    private static final Logger logger = LoggerFactory.getLogger(ProjectController.class);

    @Autowired
    private ProjectService projectService;

    @PostMapping("/create")
    @Operation(summary = "创建项目", description = "当前用户须为工作域成员")
    public Result<ProjectVo> createProject(@RequestBody CreateProjectDto dto) {
        logger.info("【创建项目】{}", dto);
        return Result.success(projectService.createProject(dto));
    }

    @DeleteMapping("/dismiss")
    @Operation(summary = "解散项目", description = "仅项目创建者；逻辑删除项目及下属成员")
    public Result<Void> dismissProject(@RequestBody DismissProjectDto dto) {
        logger.info("【解散项目】projectId: {}", dto != null ? dto.getProjectId() : null);
        projectService.dismissProject(dto != null ? dto.getProjectId() : null);
        return Result.success();
    }

    @PostMapping("/member/invite")
    @Operation(summary = "邀请成员", description = "仅创建者；已存在有效成员时幂等成功")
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

    @PostMapping("/info/update")
    @Operation(summary = "更新项目信息", description = "部分更新；仅创建者")
    public Result<ProjectVo> updateProjectInfo(@RequestBody UpdateProjectDto dto) {
        logger.info("【更新项目】{}", dto);
        return Result.success(projectService.updateProject(dto));
    }
}
