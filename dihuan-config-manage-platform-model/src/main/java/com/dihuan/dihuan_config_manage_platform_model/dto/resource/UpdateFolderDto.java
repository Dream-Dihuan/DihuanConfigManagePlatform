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
@Schema(description = "更新文件夹信息")
public class UpdateFolderDto {

    @Schema(description = "文件夹ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "新名称；省略表示不改")
    private String name;

    @Schema(description = "新描述；省略表示不改")
    private String description;
}
