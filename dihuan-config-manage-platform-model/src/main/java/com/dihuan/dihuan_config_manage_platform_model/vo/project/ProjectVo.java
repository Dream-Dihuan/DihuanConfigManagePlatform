package com.dihuan.dihuan_config_manage_platform_model.vo.project;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "项目信息 VO")
public class ProjectVo {

    @Schema(description = "项目ID（雪花ID）")
    private Long id;

    @Schema(description = "所属工作域ID")
    private Long workspaceId;

    @Schema(description = "项目名称")
    private String name;

    @Schema(description = "项目描述")
    private String description;

    @Schema(description = "项目公告")
    private String announcement;

    @Schema(description = "项目 Logo 地址")
    private String logoUrl;

    @Schema(description = "项目创建者用户ID")
    private Long createId;
}
