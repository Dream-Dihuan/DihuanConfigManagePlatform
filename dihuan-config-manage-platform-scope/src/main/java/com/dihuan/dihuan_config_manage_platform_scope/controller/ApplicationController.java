package com.dihuan.dihuan_config_manage_platform_scope.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.application.*;
import com.dihuan.dihuan_config_manage_platform_model.vo.application.ApplicationVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_scope.service.ApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 应用管理
 *
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/scope/application")
@Tag(name = "应用管理", description = "应用相关接口（成员与权限维度为 scope_type=application）")
public class ApplicationController {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationController.class);

    @Autowired
    private ApplicationService applicationService;

    @PostMapping("/create")
    @Operation(summary = "创建应用", description = "项目创建者默认拥有全部项目权限（含创建应用）；其他成员须具备 project.application.create")
    public Result<ApplicationVo> createApplication(@RequestBody CreateApplicationDto dto) {
        logger.info("【创建应用】{}", dto);
        return Result.success(applicationService.createApplication(dto));
    }

    @DeleteMapping("/dismiss")
    @Operation(summary = "解散应用", description = "仅应用创建者；逻辑删除应用及下属成员、权限行")
    public Result<Void> dismissApplication(@RequestBody DismissApplicationDto dto) {
        logger.info("【解散应用】applicationId: {}", dto != null ? dto.getApplicationId() : null);
        applicationService.dismissApplication(dto != null ? dto.getApplicationId() : null);
        return Result.success();
    }

    @PostMapping("/member/invite")
    @Operation(summary = "邀请成员", description = "仅应用创建者；已存在有效成员时幂等成功；未传 permissions 时复制创建者在本应用下的权限项")
    public Result<Void> inviteMember(@RequestBody InviteApplicationMemberDto dto) {
        logger.info("【应用邀请成员】{}", dto);
        applicationService.inviteMember(dto);
        return Result.success();
    }

    @DeleteMapping("/member/delete")
    @Operation(summary = "踢出成员", description = "仅创建者；不可踢创建者；目标非成员时幂等成功")
    public Result<Void> removeMember(@RequestBody RemoveApplicationMemberDto dto) {
        logger.info("【应用踢出成员】{}", dto);
        applicationService.removeMember(dto);
        return Result.success();
    }

    @PostMapping("/member/permission/add")
    @Operation(summary = "为成员添加权限", description = "仅创建者；目标须为有效成员；同权限项已存在则更新值")
    public Result<Void> addMemberPermission(@RequestBody AddApplicationMemberPermissionDto dto) {
        logger.info("【应用成员添加权限】{}", dto);
        applicationService.addMemberPermission(dto);
        return Result.success();
    }

    @DeleteMapping("/member/permission/remove")
    @Operation(summary = "移除成员权限", description = "仅创建者；权限行不存在时幂等成功")
    public Result<Void> removeMemberPermission(@RequestBody RemoveApplicationMemberPermissionDto dto) {
        logger.info("【应用成员移除权限】{}", dto);
        applicationService.removeMemberPermission(dto);
        return Result.success();
    }

    @PostMapping("/info/update")
    @Operation(summary = "更新应用信息", description = "部分更新；仅创建者")
    public Result<ApplicationVo> updateApplicationInfo(@RequestBody UpdateApplicationDto dto) {
        logger.info("【更新应用】{}", dto);
        return Result.success(applicationService.updateApplication(dto));
    }

    @GetMapping("/info")
    @Operation(summary = "应用详情", description = "仅应用成员可见")
    public Result<ApplicationVo> getApplicationInfo(
            @Parameter(description = "应用ID", required = true) @RequestParam Long applicationId) {
        logger.info("【应用详情】applicationId: {}", applicationId);
        return Result.success(applicationService.getApplicationInfo(applicationId));
    }

    @GetMapping("/info/page")
    @Operation(summary = "分页列出我参与的应用", description = "未传 projectId：全部。传入 projectId：仅该项目下，且须具备 project.application.view（项目创建者免检）")
    public Result<PageResult<ApplicationVo>> pageApplications(
            @Parameter(description = "当前页，从 1 开始", required = true) @RequestParam long current,
            @Parameter(description = "每页条数，最大 100", required = true) @RequestParam long size,
            @Parameter(description = "可选，所属项目ID") @RequestParam(required = false) Long projectId) {
        logger.info("【应用分页】current={}, size={}, projectId={}", current, size, projectId);
        return Result.success(applicationService.pageApplications(current, size, projectId));
    }
}
