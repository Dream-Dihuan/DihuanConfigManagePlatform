package com.dihuan.dihuan_config_manage_platform_model.dto.application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "为应用成员添加权限项")
public class AddApplicationMemberPermissionDto {

    @Schema(description = "应用ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long applicationId;

    @Schema(description = "成员用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "权限业务编码 PermissionItemInfoEnum.code", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer permissionCode;

    @Schema(description = "权限值；可空")
    private String permissionValue;
}
