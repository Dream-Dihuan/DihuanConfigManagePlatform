package com.dihuan.dihuan_config_manage_platform_model.dto.resource;

import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 在指定父容器下创建文件夹（写入 {@code folder_info} 与 {@code resource_relation}）
 *
 * @author 迪幻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建文件夹")
public class CreateFolderDto {

    @Schema(description = "父容器资源ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long parentId;

    @Schema(description = "父容器类型 ScopeTypeEnum（整型 code）", requiredMode = Schema.RequiredMode.REQUIRED)
    private ScopeTypeEnum parentType;

    @Schema(description = "文件夹名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "描述")
    private String description;
}
