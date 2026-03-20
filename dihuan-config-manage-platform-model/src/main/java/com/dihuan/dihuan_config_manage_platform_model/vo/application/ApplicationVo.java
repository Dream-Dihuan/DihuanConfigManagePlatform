package com.dihuan.dihuan_config_manage_platform_model.vo.application;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "应用信息 VO")
public class ApplicationVo {

    @Schema(description = "应用ID（雪花ID）")
    private Long id;

    @Schema(description = "所属项目ID")
    private Long projectId;

    @Schema(description = "应用名称")
    private String name;

    @Schema(description = "应用描述")
    private String description;

    @Schema(description = "应用公告")
    private String announcement;

    @Schema(description = "应用 Logo 地址")
    private String logoUrl;

    @Schema(description = "应用创建者用户ID")
    private Long createId;
}
