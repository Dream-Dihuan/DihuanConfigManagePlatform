package com.dihuan.dihuan_config_manage_platform_model.permission;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PermissionVo {

    Integer permissionCode;

    String permissionName;

    Boolean hasPermission;

    String permissionValue;
}
