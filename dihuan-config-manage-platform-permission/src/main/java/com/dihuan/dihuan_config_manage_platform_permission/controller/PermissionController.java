package com.dihuan.dihuan_config_manage_platform_permission.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.permission.PermissionCheckDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.permission.PermissionListInScopeDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.permission.PermissionItemInfoVo;
import com.dihuan.dihuan_config_manage_platform_permission.utils.PermissionFacade;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/permission")
@Tag(name = "权限", description = "基于 permission_record 的查询")
public class PermissionController {

    private final PermissionFacade permissionFacade;

    public PermissionController(PermissionFacade permissionFacade) {
        this.permissionFacade = permissionFacade;
    }

    @PostMapping("/checkPermission")
    @Operation(summary = "判断是否拥有某权限", description = "查询 permission_record 是否存在匹配记录（未逻辑删除）")
    public Result<Boolean> checkPermission(@RequestBody PermissionCheckDto dto) {
        boolean ok = permissionFacade.hasPermission(
                dto.getUserId(),
                dto.getScopeId(),
                dto.getScopeType(),
                dto.getPermissionType());
        return Result.success(ok);
    }

    @PostMapping("/queryPermissionInScope")
    @Operation(summary = "用户在作用域下的权限列表", description = "返回该用户在该 scope 下的全部 permission_record")
    public Result<List<PermissionItemInfoVo>> queryPermissionInScope(@RequestBody PermissionListInScopeDto dto) {
        return Result.success(permissionFacade.getUserPermissionListInScope(
                dto.getUserId(),
                dto.getScopeId(),
                dto.getScopeType()));
    }
}
