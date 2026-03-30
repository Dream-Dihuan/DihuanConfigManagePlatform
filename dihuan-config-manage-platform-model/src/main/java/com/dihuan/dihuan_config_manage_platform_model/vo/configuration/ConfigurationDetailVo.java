package com.dihuan.dihuan_config_manage_platform_model.vo.configuration;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "配置详情（含完整 content）")
public class ConfigurationDetailVo {

    @Schema(description = "配置ID")
    private Long id;

    @Schema(description = "配置名称")
    private String name;

    @Schema(description = "配置代码")
    private String code;

    @Schema(description = "配置说明")
    private String description;

    @Schema(description = "配置类别：0-默认 1-JSON 2-YAML")
    private Integer type;

    @Schema(description = "配置内容（全文）")
    private String content;

    @Schema(description = "配置环境：0-默认 1-开发 2-测试 3-生产")
    private Integer environment;

    @Schema(description = "创建者用户ID")
    private Long creatorId;

    @Schema(description = "版本时间戳（毫秒，Unix epoch，创建/修改时更新，客户端可据此判断配置是否变更）")
    private Long version;
}
