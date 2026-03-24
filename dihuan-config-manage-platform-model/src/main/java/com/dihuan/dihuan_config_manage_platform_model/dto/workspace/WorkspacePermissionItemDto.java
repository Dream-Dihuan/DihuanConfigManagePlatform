package com.dihuan.dihuan_config_manage_platform_model.dto.workspace;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "工作域成员权限项（邀请时可带默认权限）")
public class WorkspacePermissionItemDto {

    @Schema(description = "权限业务编码，对应 PermissionItemInfoEnum.code", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer permissionCode;

    @Schema(description = "权限值；可空，空则存空字符串")
    private String permissionValue;
}
