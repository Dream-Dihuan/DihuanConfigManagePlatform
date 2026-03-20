package com.dihuan.dihuan_config_manage_platform_scope.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.CreateFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.DeleteFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.resource.UpdateFolderDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.resource.FolderVo;
import com.dihuan.dihuan_config_manage_platform_scope.service.FolderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 资源树文件夹（与 {@code folder_info}、{@code resource_relation} 配合；列表/详情仍走 {@code /api/scope/resource}）
 *
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/scope/folder")
@Tag(name = "资源文件夹", description = "创建/更新/删除文件夹；子项分页见 资源树查询 POST /api/scope/resource/children/page")
public class FolderController {

    private static final Logger logger = LoggerFactory.getLogger(FolderController.class);

    @Autowired
    private FolderService folderService;

    @PostMapping("/create")
    @Operation(summary = "创建文件夹", description = "父容器为 ScopeTypeEnum；在工作域/项目/应用下须为对应 scope 成员；在文件夹下须为该文件夹创建者。成功后会写入 resource_relation（子类型 FOLDER）")
    public Result<FolderVo> createFolder(@RequestBody CreateFolderDto dto) {
        logger.info("【创建文件夹】{}", dto);
        return Result.success(folderService.createFolder(dto));
    }

    @PostMapping("/info/update")
    @Operation(summary = "更新文件夹", description = "仅创建者；部分字段更新")
    public Result<FolderVo> updateFolder(@RequestBody UpdateFolderDto dto) {
        logger.info("【更新文件夹】{}", dto);
        return Result.success(folderService.updateFolder(dto));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除文件夹", description = "仅创建者；逻辑删除 folder_info，并移除该文件夹作为父/子的 resource_relation 边（子资源边被拆掉，请谨慎）")
    public Result<Void> deleteFolder(@RequestBody DeleteFolderDto dto) {
        logger.info("【删除文件夹】{}", dto);
        folderService.deleteFolder(dto);
        return Result.success();
    }
}
