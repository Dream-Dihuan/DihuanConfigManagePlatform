package com.dihuan.dihuan_config_manage_platform_permission.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.permission.PermissionAddDto;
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
    @Operation(summary = "判断是否拥有某权限",
            description = "未传 theAimScopeTypeSet（或为空）时仅查当前作用域；传入非空集合时沿 resource_relation 父链向上解析（见 PermissionFacadeUtils.trackAncestorPermission）")
    public Result<Boolean> checkPermission(@RequestBody PermissionCheckDto dto) {
        boolean permissionStatus = permissionFacade.hasPermission(
                dto.getUserId(),
                dto.getScopeId(),
                dto.getScopeType(),
                dto.getPermissionType(),
                dto.getTheAimScopeTypeSet());
        return Result.success(permissionStatus);
    }

    @PostMapping("/queryPermissionInScope")
    @Operation(summary = "用户在作用域下的权限列表", description = "返回该用户在该 scope 下的全部 permission_record")
    public Result<List<PermissionItemInfoVo>> queryPermissionInScope(@RequestBody PermissionListInScopeDto dto) {
        List<PermissionItemInfoVo> userPermissionListInScope = permissionFacade.getUserPermissionListInScope(
                dto.getUserId(),
                dto.getScopeId(),
                dto.getScopeType());
        return Result.success(userPermissionListInScope);
    }

    @PostMapping("/addPermission")
    @Operation(summary = "添加权限", description = "写入 permission_record；同一用户-作用域-权限已存在时幂等")
    public Result<Boolean> addPermission(@RequestBody PermissionAddDto dto) {
        permissionFacade.addPermission(dto);
        return Result.success(true);
    }
}
