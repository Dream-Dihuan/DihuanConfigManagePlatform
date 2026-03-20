package com.dihuan.dihuan_config_manage_platform_model.vo.workspace;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "工作域信息VO")
public class WorkspaceVo {

    @Schema(description = "工作域ID（雪花ID）")
    private Long id;

    @Schema(description = "工作域名称")
    private String name;

    @Schema(description = "工作域描述")
    private String description;

    @Schema(description = "工作域公告")
    private String announcement;

    @Schema(description = "工作域 Logo 地址")
    private String logoUrl;

    @Schema(description = "工作域创建者ID")
    private Long creatorId;
}
