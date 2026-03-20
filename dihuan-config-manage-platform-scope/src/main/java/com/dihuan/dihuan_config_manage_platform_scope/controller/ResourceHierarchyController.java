package com.dihuan.dihuan_config_manage_platform_scope.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.ResourceChildrenPageQueryDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.resource.ResourceDetailVo;
import com.dihuan.dihuan_config_manage_platform_scope.service.HierarchyResourceQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 资源树统一查询（工作域 / 项目 / 应用）
 *
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/scope/resource")
@Tag(name = "资源树查询", description = "按父节点分页子项、按类型获取资源详情（含文件夹 resourceType=4）。文件夹增删改见「资源文件夹」/api/scope/folder")
public class ResourceHierarchyController {

    private static final Logger logger = LoggerFactory.getLogger(ResourceHierarchyController.class);

    @Autowired
    private HierarchyResourceQueryService hierarchyResourceQueryService;

    @GetMapping("/info")
    @Operation(summary = "通用资源详情", description = "resourceType 为 ResourceKindEnum；返回体仅含 workspace/project/application/folder 四选一；支持 1～4，其它 456；文件夹不存在 459")
    public Result<ResourceDetailVo> getResourceInfo(
            @Parameter(description = "资源ID", required = true) @RequestParam Long resourceId,
            @Parameter(description = "资源种类编码，同 ResourceKindEnum", required = true) @RequestParam Integer resourceType) {
        logger.info("【资源详情】resourceId={}, resourceType={}", resourceId, resourceType);
        return Result.success(hierarchyResourceQueryService.getResourceInfo(resourceId, resourceType));
    }

    @PostMapping("/children/page")
    @Operation(summary = "分页查询父节点下的子项", description = "JSON Body：parentId 必传（根级传 0）。parentType 字段类型为 ScopeTypeEnum（序列化为整型 code）；parentId=0 时仅 WORKSPACE/PROJECT/APPLICATION 或省略。childType 为 ResourceKindEnum（整型 code，0/省略不限定）。每条记录仅 resourceType + workspace|project|application|folder。错误码：456、457、458；非法枚举码反序列化失败返回 400")
    public Result<PageResult<ResourceDetailVo>> pageChildren(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "分页与筛选条件", required = true)
            @RequestBody ResourceChildrenPageQueryDto query) {
        logger.info("【子项分页】{}", query);
        return Result.success(hierarchyResourceQueryService.pageChildren(query));
    }
}
