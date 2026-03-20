package com.dihuan.dihuan_config_manage_platform_model.dto.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author 迪幻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "删除文件夹（逻辑删除，并移除相关 resource_relation 边）")
public class DeleteFolderDto {

    @Schema(description = "文件夹ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long folderId;
}
