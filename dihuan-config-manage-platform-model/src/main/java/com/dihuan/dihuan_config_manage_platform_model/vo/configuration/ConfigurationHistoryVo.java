package com.dihuan.dihuan_config_manage_platform_model.vo.configuration;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 变更历史列表项：{@code contentPreview} 为变更后内容截断预览（最长 200 字符）。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "配置变更历史项")
public class ConfigurationHistoryVo {

    @Schema(description = "历史记录ID")
    private Long id;

    @Schema(description = "配置ID")
    private Long configurationId;

    @Schema(description = "变更说明")
    private String description;

    @Schema(description = "变更后配置名称")
    private String name;

    @Schema(description = "变更后配置代码")
    private String code;

    @Schema(description = "变更后配置类别")
    private Integer type;

    @Schema(description = "变更后配置内容预览（截断）")
    private String contentPreview;

    @Schema(description = "变更后配置环境")
    private Integer environment;

    @Schema(description = "变更时间")
    private LocalDateTime timestamp;

    @Schema(description = "版本时间戳（毫秒，Unix epoch，与当次变更后主表 version 一致）")
    private Long version;

    @Schema(description = "操作用户ID")
    private Long operateUserId;
}
