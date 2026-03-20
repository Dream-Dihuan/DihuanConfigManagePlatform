package com.dihuan.dihuan_config_manage_platform_scope.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.CreateWorkspaceDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.workspace.UpdateWorkspaceDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import com.dihuan.dihuan_config_manage_platform_scope.service.WorkspaceService;
import io.swagger.v3.oas.annotations.Operation;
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

    /**
     * 创建工作域（当前登录用户为创建者）
     */
    @PostMapping("/create")
    @Operation(summary = "创建工作域", description = "创建工作域，当前登录用户为创建者；需登录")
    public Result<WorkspaceVo> createWorkspace(@RequestBody CreateWorkspaceDto dto) {
        logger.info("【创建工作域】传入参数: {}", dto);
        WorkspaceVo vo = workspaceService.createWorkspace(dto);
        return Result.success(vo);
    }

    /**
     * 更新工作域（仅创建者可操作）
     */
    @PostMapping("/update")
    @Operation(summary = "更新工作域", description = "部分更新：除 id 外仅传入的字段会写入；仅创建者可操作；需登录")
    public Result<WorkspaceVo> updateWorkspace(@RequestBody UpdateWorkspaceDto dto) {
        logger.info("【更新工作域】传入参数: {}", dto);
        WorkspaceVo vo = workspaceService.updateWorkspace(dto);
        return Result.success(vo);
    }

    /**
     * 删除工作域（仅创建者可操作）
     */
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "删除工作域", description = "删除工作域；仅创建者可操作；需登录")
    public Result<Void> deleteWorkspace(@PathVariable("id") Long id) {
        logger.info("【删除工作域】id: {}", id);
        workspaceService.deleteWorkspace(id);
        return Result.success();
    }
}
