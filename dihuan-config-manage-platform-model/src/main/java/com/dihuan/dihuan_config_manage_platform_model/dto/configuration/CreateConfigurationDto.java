package com.dihuan.dihuan_config_manage_platform_model.dto.configuration;

import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建配置
 *
 * @author 迪幻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建配置")
public class CreateConfigurationDto {

    @Schema(description = "父容器资源ID（挂载到资源树：工作域/项目/应用/文件夹之一）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long parentId;

    @Schema(description = "父容器类型 ScopeTypeEnum：1-工作域 2-项目 3-应用 4-文件夹", requiredMode = Schema.RequiredMode.REQUIRED)
    private ScopeTypeEnum parentType;

    @Schema(description = "配置名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "配置代码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "配置说明", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "配置类别：0-默认 1-JSON 2-YAML", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer type;

    @Schema(description = "配置内容")
    private String content;

    @Schema(description = "配置环境：0-默认 1-开发 2-测试 3-生产", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer environment;
}
