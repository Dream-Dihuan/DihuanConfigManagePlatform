package com.dihuan.dihuan_config_manage_platform_model.vo.resource;

import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.application.ApplicationVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.project.ProjectVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一资源详情/列表项：{@code resourceType} 与下方具体 VO 一致，三者仅其一非空。
 *
 * @author 迪幻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一资源载体（工作域/项目/应用等）")
public class ResourceDetailVo {

    @Schema(description = "资源种类编码，同 ResourceKindEnum：1-工作域/2-项目/3-应用/4-配置/…")
    private Integer resourceType;

    @Schema(description = "当 resourceType=1 时有值")
    private WorkspaceVo workspace;

    @Schema(description = "当 resourceType=2 时有值")
    private ProjectVo project;

    @Schema(description = "当 resourceType=3 时有值")
    private ApplicationVo application;

    public static ResourceDetailVo ofWorkspace(WorkspaceVo vo) {
        if (vo == null) {
            return null;
        }
        return ResourceDetailVo.builder()
                .resourceType(ResourceKindEnum.WORKSPACE.getCode())
                .workspace(vo)
                .build();
    }

    public static ResourceDetailVo ofProject(ProjectVo vo) {
        if (vo == null) {
            return null;
        }
        return ResourceDetailVo.builder()
                .resourceType(ResourceKindEnum.PROJECT.getCode())
                .project(vo)
                .build();
    }

    public static ResourceDetailVo ofApplication(ApplicationVo vo) {
        if (vo == null) {
            return null;
        }
        return ResourceDetailVo.builder()
                .resourceType(ResourceKindEnum.APPLICATION.getCode())
                .application(vo)
                .build();
    }
}
