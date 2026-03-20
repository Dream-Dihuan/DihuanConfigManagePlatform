package com.dihuan.dihuan_config_manage_platform_model.dto.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "解散项目请求")
public class DismissProjectDto {

    @Schema(description = "项目ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long projectId;
}
