package com.dihuan.dihuan_config_manage_platform_model.vo.permission;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PermissionItemInfoVo {

    private Long id;

    private Long userId;

    private Integer permissionType;

    private Integer scopeType;

    private Long scopeId;

}
