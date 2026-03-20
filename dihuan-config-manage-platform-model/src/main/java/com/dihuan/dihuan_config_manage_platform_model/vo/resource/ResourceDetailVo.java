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
 * 资源树统一展示：{@code resourceType} 为 {@link ResourceKindEnum} 编码，且仅与 workspace/project/application/folder 四选一非空。
 *
 * @author 迪幻
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一资源载体（仅工作域/项目/应用/文件夹四种形态）")
public class ResourceDetailVo {

    @Schema(description = "资源种类编码，同 ResourceKindEnum：1-工作域/2-项目/3-应用/4-文件夹/5-配置/6-插件/7-其他")
    private Integer resourceType;

    @Schema(description = "当 resourceType=1 时有值")
    private WorkspaceVo workspace;

    @Schema(description = "当 resourceType=2 时有值")
    private ProjectVo project;

    @Schema(description = "当 resourceType=3 时有值")
    private ApplicationVo application;

    @Schema(description = "当 resourceType=4 时有值")
    private FolderVo folder;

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

    public static ResourceDetailVo ofFolder(FolderVo vo) {
        if (vo == null) {
            return null;
        }
        return ResourceDetailVo.builder()
                .resourceType(ResourceKindEnum.FOLDER.getCode())
                .folder(vo)
                .build();
    }
}
