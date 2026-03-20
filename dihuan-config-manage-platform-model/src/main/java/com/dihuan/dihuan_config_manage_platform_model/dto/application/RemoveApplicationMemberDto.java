package com.dihuan.dihuan_config_manage_platform_model.dto.application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "将成员踢出应用")
public class RemoveApplicationMemberDto {

    @Schema(description = "应用ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long applicationId;

    @Schema(description = "被踢用户ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;
}
