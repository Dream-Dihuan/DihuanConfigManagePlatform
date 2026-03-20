package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.ResourceChildrenPageQueryDto;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.application.ApplicationVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.project.ProjectVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.resource.ResourceDetailVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ApplicationService;
import com.dihuan.dihuan_config_manage_platform_scope.service.HierarchyResourceQueryService;
import com.dihuan.dihuan_config_manage_platform_scope.service.ProjectService;
import com.dihuan.dihuan_config_manage_platform_scope.service.WorkspaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 迪幻
 */
@Service
public class HierarchyResourceQueryServiceImpl implements HierarchyResourceQueryService {

    private static final long MAX_PAGE_SIZE = 100L;

    @Autowired
    private WorkspaceService workspaceService;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private WorkspaceMapper workspaceMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ApplicationMapper applicationMapper;

    @Override
    public ResourceDetailVo getResourceInfo(Long resourceId, Integer resourceType) {
        if (resourceId == null || resourceType == null || resourceType == 0) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID);
        }
        ResourceKindEnum kind = ResourceKindEnum.fromCode(resourceType);
        if (kind == null) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID);
        }
        return switch (kind) {
            case WORKSPACE -> ResourceDetailVo.ofWorkspace(workspaceService.getWorkspaceInfo(resourceId));
            case PROJECT -> ResourceDetailVo.ofProject(projectService.getProjectInfo(resourceId));
            case APPLICATION -> ResourceDetailVo.ofApplication(applicationService.getApplicationInfo(resourceId));
            default -> throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID);
        };
    }

    @Override
    public PageResult<ResourceDetailVo> pageChildren(ResourceChildrenPageQueryDto query) {
        if (query == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "查询参数不能为空");
        }
        if (query.getParentId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "parentId 不能为空（根级请传 0）");
        }
        if (query.getCurrent() == null || query.getCurrent() < 1) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "页码必须大于等于 1");
        }
        if (query.getSize() == null || query.getSize() < 1 || query.getSize() > MAX_PAGE_SIZE) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "每页条数须在 1～" + MAX_PAGE_SIZE + " 之间");
        }

        long current = query.getCurrent();
        long size = query.getSize();
        long parentId = query.getParentId();
        Integer parentTypeRaw = query.getParentType();
        Integer childTypeRaw = query.getChildType();
        String name = StringUtils.hasText(query.getName()) ? query.getName().trim() : null;

        if (parentTypeRaw != null && parentTypeRaw == 0) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "parentType 不能为 0");
        }

        ResourceKindEnum childKind = parseOptionalChildKindOrThrow(childTypeRaw);

        if (parentId == ResourceChildrenPageQueryDto.VIRTUAL_ROOT_PARENT_ID) {
            return pageVirtualRoot(current, size, parentTypeRaw, childKind, name);
        }

        ResourceKindEnum pType = ResourceKindEnum.fromCode(parentTypeRaw);
        if (pType == null) {
            pType = resolveParentResourceKind(parentId);
            if (pType == null) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_PARENT_ENTITY_NOT_FOUND);
            }
        } else {
            assertParentEntityExists(parentId, pType);
        }

        return switch (pType) {
            case WORKSPACE -> pageProjectsUnderWorkspace(current, size, parentId, childKind, name);
            case PROJECT -> pageApplicationsUnderProject(current, size, parentId, childKind, name);
            case APPLICATION -> pageUnderApplication(current, size, parentId, childKind, name);
            default -> throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID);
        };
    }

    /**
     * parentId=0：parentType 省略或 1 → 我的工作域；2 → 全部项目；3 → 全部应用（parentType 禁止为 0，在入口已校验）。
     */
    private PageResult<ResourceDetailVo> pageVirtualRoot(long current, long size, Integer parentTypeRaw,
                                                         ResourceKindEnum childKind, String name) {
        boolean workspaceMode = parentTypeRaw == null
                || ResourceKindEnum.WORKSPACE.getCode().equals(parentTypeRaw);
        if (workspaceMode) {
            if (childKind != null && childKind != ResourceKindEnum.WORKSPACE) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "根级仅支持 childType 为 1（工作域）或 0/省略");
            }
            PageResult<WorkspaceVo> raw = workspaceService.pageWorkspaceInfos(current, size, name);
            return mapPage(raw, ResourceDetailVo::ofWorkspace);
        }

        ResourceKindEnum listKind = ResourceKindEnum.fromCode(parentTypeRaw);
        if (listKind == null) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "parentId=0 时 parentType 仅支持省略、1（工作域）、2、3");
        }
        if (listKind == ResourceKindEnum.PROJECT) {
            if (childKind != null && childKind != ResourceKindEnum.PROJECT) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "该模式下 childType 仅支持 2 或 0/省略");
            }
            PageResult<ProjectVo> raw = projectService.pageProjectInfos(current, size, null, name);
            return mapPage(raw, ResourceDetailVo::ofProject);
        }
        if (listKind == ResourceKindEnum.APPLICATION) {
            if (childKind != null && childKind != ResourceKindEnum.APPLICATION) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "该模式下 childType 仅支持 3 或 0/省略");
            }
            PageResult<ApplicationVo> raw = applicationService.pageApplications(current, size, null, name);
            return mapPage(raw, ResourceDetailVo::ofApplication);
        }
        throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "parentId=0 时 parentType 仅支持省略、1（工作域）、2（全部项目）、3（全部应用）");
    }

    /**
     * childType：{@code null} / {@code 0} → 不限定；其它须为合法 ResourceKind 编码（1～6）。
     */
    private static ResourceKindEnum parseOptionalChildKindOrThrow(Integer code) {
        if (code == null || code == 0) {
            return null;
        }
        ResourceKindEnum k = ResourceKindEnum.fromCode(code);
        if (k == null) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "childType=" + code);
        }
        return k;
    }

    /** 按工作域 → 项目 → 应用顺序推断父节点类型（主键跨表不重复前提下唯一） */
    private ResourceKindEnum resolveParentResourceKind(long parentId) {
        if (workspaceMapper.selectById(parentId) != null) {
            return ResourceKindEnum.WORKSPACE;
        }
        if (projectMapper.selectById(parentId) != null) {
            return ResourceKindEnum.PROJECT;
        }
        if (applicationMapper.selectById(parentId) != null) {
            return ResourceKindEnum.APPLICATION;
        }
        return null;
    }

    private void assertParentEntityExists(long parentId, ResourceKindEnum pType) {
        boolean ok = switch (pType) {
            case WORKSPACE -> workspaceMapper.selectById(parentId) != null;
            case PROJECT -> projectMapper.selectById(parentId) != null;
            case APPLICATION -> applicationMapper.selectById(parentId) != null;
            default -> false;
        };
        if (!ok) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_PARENT_ENTITY_NOT_FOUND);
        }
    }

    private PageResult<ResourceDetailVo> pageProjectsUnderWorkspace(long current, long size, long workspaceId,
                                                                    ResourceKindEnum childKind, String name) {
        if (childKind != null && childKind != ResourceKindEnum.PROJECT) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "工作域下仅支持 childType=2 或 0/省略");
        }
        PageResult<ProjectVo> raw = projectService.pageProjectInfos(current, size, workspaceId, name);
        return mapPage(raw, ResourceDetailVo::ofProject);
    }

    private PageResult<ResourceDetailVo> pageApplicationsUnderProject(long current, long size, long projectId,
                                                                      ResourceKindEnum childKind, String name) {
        if (childKind != null && childKind != ResourceKindEnum.APPLICATION) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "项目下仅支持 childType=3 或 0/省略");
        }
        PageResult<ApplicationVo> raw = applicationService.pageApplications(current, size, projectId, name);
        return mapPage(raw, ResourceDetailVo::ofApplication);
    }

    private PageResult<ResourceDetailVo> pageUnderApplication(long current, long size, long applicationId,
                                                              ResourceKindEnum childKind, String name) {
        if (childKind != null && childKind != ResourceKindEnum.CONFIGURATION) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "应用下仅支持 childType=4 或 0/省略");
        }
        applicationService.getApplicationInfo(applicationId);
        return PageResult.<ResourceDetailVo>builder()
                .current(current)
                .size(size)
                .total(0L)
                .records(Collections.emptyList())
                .build();
    }

    private static <T> PageResult<ResourceDetailVo> mapPage(PageResult<T> raw, java.util.function.Function<T, ResourceDetailVo> mapper) {
        List<ResourceDetailVo> records = raw.getRecords() == null
                ? Collections.emptyList()
                : raw.getRecords().stream().map(mapper).collect(Collectors.toList());
        return PageResult.<ResourceDetailVo>builder()
                .current(raw.getCurrent())
                .size(raw.getSize())
                .total(raw.getTotal())
                .records(records)
                .build();
    }
}
