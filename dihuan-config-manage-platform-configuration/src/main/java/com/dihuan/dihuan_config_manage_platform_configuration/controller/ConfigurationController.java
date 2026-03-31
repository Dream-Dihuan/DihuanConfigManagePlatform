package com.dihuan.dihuan_config_manage_platform_configuration.controller;

import com.dihuan.dihuan_config_manage_platform_common.result.Result;
import com.dihuan.dihuan_config_manage_platform_configuration.service.ConfigurationService;
import com.dihuan.dihuan_config_manage_platform_model.dto.configuration.*;
import com.dihuan.dihuan_config_manage_platform_model.dto.configuration.ConfigurationRequestDto.ConfigurationRequestDto;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationDetailVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationHistoryVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationListItemVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 配置管理与展示。本阶段不提供删除配置接口：历史表外键为 NO ACTION，删除主表前须另行设计级联或先删历史。
 *
 * @author 迪幻
 */
@RestController
@RequestMapping("/api/configuration")
@Tag(name = "配置管理", description = "配置主数据与变更历史；须登录（Sa-Token）")
public class ConfigurationController {

    private static final Logger logger = LoggerFactory.getLogger(ConfigurationController.class);

    @Autowired
    private ConfigurationService configurationService;

    @PostMapping("/create")
    @Operation(summary = "创建配置", description = "写入 configuration_info，并在 resource_relation 挂载到父容器（parentId+parentType，规则同创建文件夹）；creator_id 取当前登录用户")
    public Result<ConfigurationDetailVo> create(@RequestBody CreateConfigurationDto dto) {
        logger.info("【创建配置】{}", dto);
        return Result.success(configurationService.create(dto));
    }

    @PostMapping("/detail")
    @Operation(summary = "配置详情", description = "含完整 content")
    public Result<ConfigurationDetailVo> detail(@RequestBody ConfigurationIdDto dto) {
        logger.info("【配置详情】id={}", dto != null ? dto.getId() : null);
        return Result.success(configurationService.getDetail(dto.getId()));
    }

    @PostMapping("/page")
    @Operation(summary = "配置分页列表", description = "列表项仅返回 content 预览字段 contentPreview，全文见 detail")
    public Result<PageResult<ConfigurationListItemVo>> page(@RequestBody ConfigurationPageQueryDto dto) {
        logger.info("【配置分页】{}", dto);
        return Result.success(configurationService.pageConfigurations(dto));
    }

    @PostMapping("/update")
    @Operation(summary = "更新配置", description = "更新主表并写入 configuration_history（变更说明 changeDescription）")
    public Result<ConfigurationDetailVo> update(@RequestBody UpdateConfigurationDto dto) {
        logger.info("【更新配置】id={}", dto != null ? dto.getId() : null);
        return Result.success(configurationService.update(dto));
    }

    @PostMapping("/history/page")
    @Operation(summary = "配置变更历史分页", description = "按 configurationId 倒序时间线；列表项为 content 预览")
    public Result<PageResult<ConfigurationHistoryVo>> historyPage(@RequestBody ConfigurationHistoryPageQueryDto dto) {
        logger.info("【配置历史分页】{}", dto);
        return Result.success(configurationService.pageHistory(dto));
    }

    @PostMapping("/query-updated")
    @Operation(summary = "查询变更配置（支持长轮询）",
            description = "首轮比对客户端 configVersion 与库中 version；有不一致则立即返回对应配置详情。"
                    + "若全部一致且 method=SCHEDULED，则在 scheduleTime（毫秒，有上限）内阻塞并在间隔内轮询，任一配置变更则立即返回；超时返回空列表。"
                    + "method=NORMAL 时仅首轮比对，不阻塞。SCHEDULED 时由 ScheduledExecutorService 按间隔调度读库（无 while），HTTP 线程在 CompletableFuture.get 上等待；各请求互不干扰。")
    public Result<List<ConfigurationDetailVo>> queryUpdatedConfigurations(@RequestBody ConfigurationRequestDto dto) {
        logger.info("【查询变更配置】{}", dto);
        return Result.success(configurationService.queryUpdatedConfigurations(dto));
    }
}
