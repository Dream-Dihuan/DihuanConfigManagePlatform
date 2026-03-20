package com.dihuan.dihuan_config_manage_platform_scope.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.ResourceChildrenPageQueryDto;
import com.dihuan.dihuan_config_manage_platform_model.entity.relation.ResourceRelation;
import com.dihuan.dihuan_config_manage_platform_model.entity.resource.FolderInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ApplicationInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.ProjectInfo;
import com.dihuan.dihuan_config_manage_platform_model.entity.scope.WorkspaceInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.relation.ResourceKindEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.scope.ScopeTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.application.ApplicationVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.project.ProjectVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.resource.FolderVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.resource.ResourceDetailVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.workspace.WorkspaceVo;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ApplicationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.FolderMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ProjectMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.ResourceRelationMapper;
import com.dihuan.dihuan_config_manage_platform_scope.mapper.WorkspaceMapper;
import com.dihuan.dihuan_config_manage_platform_scope.service.ApplicationService;
import com.dihuan.dihuan_config_manage_platform_scope.service.HierarchyResourceQueryService;
import com.dihuan.dihuan_config_manage_platform_scope.service.ProjectService;
import com.dihuan.dihuan_config_manage_platform_scope.service.ResourceRelationService;
import com.dihuan.dihuan_config_manage_platform_scope.service.WorkspaceService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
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

    @Autowired
    private FolderMapper folderMapper;

    @Autowired
    private ResourceRelationMapper resourceRelationMapper;

    @Autowired
    private ResourceRelationService resourceRelationService;

    @Override
    public ResourceDetailVo getResourceInfo(Long resourceId, Integer resourceType) {
        if (resourceId == null || resourceType == null || resourceType == 0) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID);
        }
        ResourceKindEnum kind = ResourceKindEnum.fromCodeOrNull(resourceType);
        if (kind == null) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID);
        }
        return switch (kind) {
            case WORKSPACE -> ResourceDetailVo.ofWorkspace(workspaceService.getWorkspaceInfo(resourceId));
            case PROJECT -> ResourceDetailVo.ofProject(projectService.getProjectInfo(resourceId));
            case APPLICATION -> ResourceDetailVo.ofApplication(applicationService.getApplicationInfo(resourceId));
            case FOLDER -> ResourceDetailVo.ofFolder(loadFolderVo(resourceId));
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
        ScopeTypeEnum parentTypeOpt = query.getParentType();
        ResourceKindEnum childKind = query.getChildType();
        String name = StringUtils.hasText(query.getName()) ? query.getName().trim() : null;

        if (parentId == ResourceChildrenPageQueryDto.VIRTUAL_ROOT_PARENT_ID) {
            return pageVirtualRoot(current, size, parentTypeOpt, childKind, name);
        }

        ScopeTypeEnum parentScope;
        if (parentTypeOpt != null) {
            parentScope = parentTypeOpt;
            assertParentEntityExists(parentId, parentScope);
        } else {
            parentScope = resolveParentScopeType(parentId);
            if (parentScope == null) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_PARENT_ENTITY_NOT_FOUND);
            }
        }

        return switch (parentScope) {
            case WORKSPACE -> pageProjectsUnderWorkspace(current, size, parentId, childKind, name);
            case PROJECT -> pageApplicationsUnderProject(current, size, parentId, childKind, name);
            case APPLICATION -> pageUnderApplication(current, size, parentId, childKind, name);
            case FOLDER -> pageUnderFolder(current, size, parentId, childKind, name);
        };
    }

    /**
     * parentId=0：parentType 省略或 {@link ScopeTypeEnum#WORKSPACE} → 我的工作域；
     * {@link ScopeTypeEnum#PROJECT} / {@link ScopeTypeEnum#APPLICATION} → 平面列表；禁止 {@link ScopeTypeEnum#FOLDER}。
     */
    private PageResult<ResourceDetailVo> pageVirtualRoot(long current, long size, ScopeTypeEnum parentTypeOpt,
                                                         ResourceKindEnum childKind, String name) {
        boolean workspaceMode = parentTypeOpt == null || parentTypeOpt == ScopeTypeEnum.WORKSPACE;
        if (workspaceMode) {
            if (childKind != null && childKind != ResourceKindEnum.WORKSPACE) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "根级仅支持 childType 为 WORKSPACE 或省略/0");
            }
            PageResult<WorkspaceVo> raw = workspaceService.pageWorkspaceInfos(current, size, name);
            return mapPage(raw, ResourceDetailVo::ofWorkspace);
        }

        ScopeTypeEnum listScope = parentTypeOpt;
        if (listScope == ScopeTypeEnum.FOLDER) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "parentId=0 不支持 parentType=FOLDER");
        }
        if (listScope == ScopeTypeEnum.PROJECT) {
            if (childKind != null && childKind != ResourceKindEnum.PROJECT) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "该模式下 childType 仅支持 2（ResourceKindEnum）或 0/省略");
            }
            PageResult<ProjectVo> raw = projectService.pageProjectInfos(current, size, null, name);
            return mapPage(raw, ResourceDetailVo::ofProject);
        }
        if (listScope == ScopeTypeEnum.APPLICATION) {
            if (childKind != null && childKind != ResourceKindEnum.APPLICATION) {
                throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "该模式下 childType 仅支持 3（ResourceKindEnum）或 0/省略");
            }
            PageResult<ApplicationVo> raw = applicationService.pageApplications(current, size, null, name);
            return mapPage(raw, ResourceDetailVo::ofApplication);
        }
        throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID, "parentId=0 时 parentType 仅支持省略、WORKSPACE、PROJECT、APPLICATION");
    }

    /**
     * 推断父容器类型。文件夹与工作域/项目/应用主键互不重复前提下，省略 parentType 时可唯一推断；否则须显式传 FOLDER。
     */
    private ScopeTypeEnum resolveParentScopeType(long parentId) {
        if (workspaceMapper.selectById(parentId) != null) {
            return ScopeTypeEnum.WORKSPACE;
        }
        if (projectMapper.selectById(parentId) != null) {
            return ScopeTypeEnum.PROJECT;
        }
        if (applicationMapper.selectById(parentId) != null) {
            return ScopeTypeEnum.APPLICATION;
        }
        if (folderMapper.selectById(parentId) != null) {
            return ScopeTypeEnum.FOLDER;
        }
        return null;
    }

    private void assertParentEntityExists(long parentId, ScopeTypeEnum pType) {
        boolean ok = switch (pType) {
            case WORKSPACE -> workspaceMapper.selectById(parentId) != null;
            case PROJECT -> projectMapper.selectById(parentId) != null;
            case APPLICATION -> applicationMapper.selectById(parentId) != null;
            case FOLDER -> folderMapper.selectById(parentId) != null;
        };
        if (!ok) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_PARENT_ENTITY_NOT_FOUND);
        }
    }

    private FolderVo loadFolderVo(Long folderId) {
        FolderInfo f = folderMapper.selectById(folderId);
        if (f == null) {
            throw new DihuanException(ResultCodeEnum.FOLDER_NOT_FOUND);
        }
        FolderVo vo = new FolderVo();
        BeanUtils.copyProperties(f, vo);
        return vo;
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
        if (childKind != null) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID,
                    "本接口每条记录仅含工作域/项目/应用/文件夹四类 VO，应用下子项请省略 childType（当前列表为空）");
        }
        applicationService.getApplicationInfo(applicationId);
        return PageResult.<ResourceDetailVo>builder()
                .current(current)
                .size(size)
                .total(0L)
                .records(Collections.emptyList())
                .build();
    }

    /**
     * 根据 {@code resource_relation} 列出文件夹下直接子项；多种 ResourceKind 可混排。
     * 传 name 时在内存中按展示名过滤（子项很多时慎用）。
     */
    private PageResult<ResourceDetailVo> pageUnderFolder(long current, long size, long folderId,
                                                         ResourceKindEnum childKind, String name) {
        if (childKind != null
                && childKind != ResourceKindEnum.WORKSPACE
                && childKind != ResourceKindEnum.PROJECT
                && childKind != ResourceKindEnum.APPLICATION
                && childKind != ResourceKindEnum.FOLDER) {
            throw new DihuanException(ResultCodeEnum.RESOURCE_KIND_CODE_INVALID,
                    "本接口仅返回 ResourceKindEnum 1～4 对应载体，文件夹下不支持 childType=5/6/7");
        }
        LambdaQueryWrapper<ResourceRelation> w = Wrappers.lambdaQuery(ResourceRelation.class)
                .eq(ResourceRelation::getParentId, folderId)
                .eq(ResourceRelation::getParentType, ScopeTypeEnum.FOLDER)
                .eq(childKind != null, ResourceRelation::getChildType, childKind)
                .orderByAsc(ResourceRelation::getId);

        if (!StringUtils.hasText(name)) {
            Page<ResourceRelation> mp = new Page<>(current, size);
            Page<ResourceRelation> page = resourceRelationMapper.selectPage(mp, w);
            List<ResourceDetailVo> records = page.getRecords().stream()
                    .map(this::relationEdgeToDetailVo)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
            return PageResult.<ResourceDetailVo>builder()
                    .current(page.getCurrent())
                    .size(page.getSize())
                    .total(page.getTotal())
                    .records(records)
                    .build();
        }

        List<ResourceRelation> all = resourceRelationMapper.selectList(w);
        List<ResourceDetailVo> matched = new ArrayList<>();
        String needle = name.trim().toLowerCase();
        for (ResourceRelation r : all) {
            ResourceDetailVo d = relationEdgeToDetailVo(r);
            if (d != null) {
                String dn = displayNameOf(d);
                if (dn != null && dn.toLowerCase().contains(needle)) {
                    matched.add(d);
                }
            }
        }
        return sliceManualPage(current, size, matched);
    }

    /**
     * 树列表装载：不经过工作域/项目/应用的成员校验，避免文件夹内引用资源时列表被误拒。
     */
    private ResourceDetailVo relationEdgeToDetailVo(ResourceRelation r) {
        if (r.getChildId() == null || r.getChildType() == null) {
            return null;
        }
        Long cid = r.getChildId();
        return switch (r.getChildType()) {
            case WORKSPACE -> {
                WorkspaceInfo e = workspaceMapper.selectById(cid);
                if (e == null) {
                    yield null;
                }
                WorkspaceVo vo = new WorkspaceVo();
                BeanUtils.copyProperties(e, vo);
                yield ResourceDetailVo.ofWorkspace(vo);
            }
            case PROJECT -> {
                ProjectInfo e = projectMapper.selectById(cid);
                if (e == null) {
                    yield null;
                }
                ProjectVo vo = new ProjectVo();
                BeanUtils.copyProperties(e, vo);
                vo.setWorkspaceId(resourceRelationService.findWorkspaceIdForProject(cid));
                yield ResourceDetailVo.ofProject(vo);
            }
            case APPLICATION -> {
                ApplicationInfo e = applicationMapper.selectById(cid);
                if (e == null) {
                    yield null;
                }
                ApplicationVo vo = new ApplicationVo();
                BeanUtils.copyProperties(e, vo);
                vo.setProjectId(resourceRelationService.findProjectIdForApplication(cid));
                yield ResourceDetailVo.ofApplication(vo);
            }
            case FOLDER -> {
                FolderInfo e = folderMapper.selectById(cid);
                if (e == null) {
                    yield null;
                }
                FolderVo vo = new FolderVo();
                BeanUtils.copyProperties(e, vo);
                yield ResourceDetailVo.ofFolder(vo);
            }
            case CONFIGURATION, PLUGIN, OTHER -> null;
        };
    }

    private static String displayNameOf(ResourceDetailVo d) {
        if (d.getWorkspace() != null) {
            return d.getWorkspace().getName();
        }
        if (d.getProject() != null) {
            return d.getProject().getName();
        }
        if (d.getApplication() != null) {
            return d.getApplication().getName();
        }
        if (d.getFolder() != null) {
            return d.getFolder().getName();
        }
        return null;
    }

    private static PageResult<ResourceDetailVo> sliceManualPage(long current, long size, List<ResourceDetailVo> all) {
        long total = all.size();
        int from = (int) ((current - 1) * size);
        if (from < 0 || from >= all.size()) {
            return PageResult.<ResourceDetailVo>builder()
                    .current(current)
                    .size(size)
                    .total(total)
                    .records(Collections.emptyList())
                    .build();
        }
        int to = (int) Math.min(from + size, all.size());
        return PageResult.<ResourceDetailVo>builder()
                .current(current)
                .size(size)
                .total(total)
                .records(new ArrayList<>(all.subList(from, to)))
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
