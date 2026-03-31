package com.dihuan.dihuan_config_manage_platform_configuration.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_configuration.mapper.ConfigurationHistoryMapper;
import com.dihuan.dihuan_config_manage_platform_configuration.mapper.ConfigurationInfoMapper;
import com.dihuan.dihuan_config_manage_platform_configuration.service.ConfigurationService;
import com.dihuan.dihuan_config_manage_platform_configuration.service.support.ResourceTreeBindService;
import com.dihuan.dihuan_config_manage_platform_model.dto.configuration.*;
import com.dihuan.dihuan_config_manage_platform_model.dto.configuration.ConfigurationRequestDto.ConfigurationRequestDto;
import com.dihuan.dihuan_config_manage_platform_model.dto.configuration.ConfigurationRequestDto.ConfigurationRequestQueryItem;
import com.dihuan.dihuan_config_manage_platform_model.enums.configuration.ConfigurationRequestMethodEnum;
import com.dihuan.dihuan_config_manage_platform_model.entity.configuration.ConfigurationHistory;
import com.dihuan.dihuan_config_manage_platform_model.entity.configuration.ConfigurationInfo;
import com.dihuan.dihuan_config_manage_platform_model.enums.configuration.ConfigurationEnvironmentEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.configuration.ConfigurationTypeEnum;
import com.dihuan.dihuan_config_manage_platform_model.vo.common.PageResult;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationDetailVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationHistoryVo;
import com.dihuan.dihuan_config_manage_platform_model.vo.configuration.ConfigurationListItemVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@Service
public class ConfigurationServiceImpl implements ConfigurationService {

    private static final int CONTENT_PREVIEW_MAX = 200;

    /** 长轮询两次读库之间的调度间隔（毫秒） */
    private static final long LONG_POLL_INTERVAL_MS = 400L;

    /** scheduleTime 上限（毫秒），避免单请求长时间占用线程 */
    private static final long MAX_SCHEDULE_TIME_MS = 120_000L;

    @Autowired
    private ConfigurationInfoMapper configurationInfoMapper;

    @Autowired
    private ConfigurationHistoryMapper configurationHistoryMapper;

    @Autowired
    private ResourceTreeBindService resourceTreeBindService;

    @Autowired
    @Qualifier("configurationLongPollScheduler")
    private ScheduledExecutorService configurationLongPollScheduler;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConfigurationDetailVo create(CreateConfigurationDto dto) {
        StpUtil.checkLogin();
        validateTypeAndEnvironment(dto.getType(), dto.getEnvironment());
        requireNonBlank(dto.getName(), "配置名称不能为空");
        requireNonBlank(dto.getCode(), "配置代码不能为空");
        requireNonBlank(dto.getDescription(), "配置说明不能为空");
        if (dto.getParentId() == null || dto.getParentType() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "父容器 parentId、parentType 不能为空");
        }

        Long userId = currentUserId();
        long version = newConfigVersion();
        ConfigurationInfo entity = ConfigurationInfo.builder()
                .name(dto.getName().trim())
                .code(dto.getCode().trim())
                .description(dto.getDescription().trim())
                .type(dto.getType())
                .content(dto.getContent())
                .environment(dto.getEnvironment())
                .creatorId(userId)
                .version(version)
                .build();
        configurationInfoMapper.insert(entity);
        resourceTreeBindService.bindConfigurationToParent(
                dto.getParentId(), dto.getParentType(), entity.getId(), userId);
        return toDetailVo(entity);
    }

    @Override
    public ConfigurationDetailVo getDetail(Long id) {
        StpUtil.checkLogin();
        if (id == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "配置ID不能为空");
        }
        ConfigurationInfo entity = configurationInfoMapper.selectById(id);
        if (entity == null) {
            throw new DihuanException(ResultCodeEnum.CONFIGURATION_NOT_FOUND);
        }
        return toDetailVo(entity);
    }

    @Override
    public PageResult<ConfigurationListItemVo> pageConfigurations(ConfigurationPageQueryDto dto) {
        StpUtil.checkLogin();
        long current = dto.getCurrent() == null ? 1L : dto.getCurrent();
        long size = dto.getSize() == null ? 10L : dto.getSize();

        LambdaQueryWrapper<ConfigurationInfo> w = new LambdaQueryWrapper<>();
        if (dto.getEnvironment() != null) {
            w.eq(ConfigurationInfo::getEnvironment, dto.getEnvironment());
        }
        if (dto.getType() != null) {
            w.eq(ConfigurationInfo::getType, dto.getType());
        }
        if (StringUtils.isNotBlank(dto.getKeyword())) {
            String kw = dto.getKeyword().trim();
            w.and(q -> q.like(ConfigurationInfo::getName, kw).or().like(ConfigurationInfo::getCode, kw));
        }
        w.orderByDesc(ConfigurationInfo::getId);

        Page<ConfigurationInfo> page = configurationInfoMapper.selectPage(new Page<>(current, size), w);
        List<ConfigurationListItemVo> records = page.getRecords().stream()
                .map(this::toListItemVo)
                .collect(Collectors.toList());
        return PageResult.<ConfigurationListItemVo>builder()
                .current(page.getCurrent())
                .size(page.getSize())
                .total(page.getTotal())
                .records(records)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ConfigurationDetailVo update(UpdateConfigurationDto dto) {
        StpUtil.checkLogin();
        validateTypeAndEnvironment(dto.getType(), dto.getEnvironment());
        requireNonBlank(dto.getName(), "配置名称不能为空");
        requireNonBlank(dto.getCode(), "配置代码不能为空");
        requireNonBlank(dto.getDescription(), "配置说明不能为空");
        requireNonBlank(dto.getChangeDescription(), "变更说明不能为空");

        ConfigurationInfo existing = configurationInfoMapper.selectById(dto.getId());
        if (existing == null) {
            throw new DihuanException(ResultCodeEnum.CONFIGURATION_NOT_FOUND);
        }

        long version = newConfigVersion();
        existing.setName(dto.getName().trim());
        existing.setCode(dto.getCode().trim());
        existing.setDescription(dto.getDescription().trim());
        existing.setType(dto.getType());
        existing.setContent(dto.getContent());
        existing.setEnvironment(dto.getEnvironment());
        existing.setVersion(version);
        configurationInfoMapper.updateById(existing);

        LocalDateTime now = LocalDateTime.now();
        ConfigurationHistory history = ConfigurationHistory.builder()
                .configurationId(existing.getId())
                .description(dto.getChangeDescription().trim())
                .name(existing.getName())
                .code(existing.getCode())
                .type(existing.getType())
                .content(existing.getContent())
                .environment(existing.getEnvironment())
                .timestamp(now)
                .operateUserId(currentUserId())
                .version(version)
                .build();
        configurationHistoryMapper.insert(history);

        return toDetailVo(existing);
    }

    @Override
    public PageResult<ConfigurationHistoryVo> pageHistory(ConfigurationHistoryPageQueryDto dto) {
        StpUtil.checkLogin();
        long current = dto.getCurrent() == null ? 1L : dto.getCurrent();
        long size = dto.getSize() == null ? 10L : dto.getSize();
        if (dto.getConfigurationId() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY);
        }

        ConfigurationInfo cfg = configurationInfoMapper.selectById(dto.getConfigurationId());
        if (cfg == null) {
            throw new DihuanException(ResultCodeEnum.CONFIGURATION_NOT_FOUND);
        }

        LambdaQueryWrapper<ConfigurationHistory> w = new LambdaQueryWrapper<ConfigurationHistory>()
                .eq(ConfigurationHistory::getConfigurationId, dto.getConfigurationId())
                .orderByDesc(ConfigurationHistory::getTimestamp);

        Page<ConfigurationHistory> page = configurationHistoryMapper.selectPage(new Page<>(current, size), w);
        List<ConfigurationHistoryVo> records = page.getRecords().stream()
                .map(this::toHistoryVo)
                .collect(Collectors.toList());
        return PageResult.<ConfigurationHistoryVo>builder()
                .current(page.getCurrent())
                .size(page.getSize())
                .total(page.getTotal())
                .records(records)
                .build();
    }

    @Override
    public List<ConfigurationDetailVo> queryUpdatedConfigurations(ConfigurationRequestDto dto) {
        StpUtil.checkLogin();
        if (dto == null || dto.getConfigurationRequestQueryItemList() == null
                || dto.getConfigurationRequestQueryItemList().isEmpty()) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "配置请求项 configurationRequestQueryItemList 不能为空");
        }
        if (dto.getConfigurationRequestMethodEnum() == null) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "配置请求方式 configurationRequestMethodEnum 不能为空");
        }

        List<ConfigurationRequestQueryItem> items = dto.getConfigurationRequestQueryItemList();
        List<ConfigurationDetailVo> mismatches = collectVersionMismatches(items);
        if (!mismatches.isEmpty()) {
            return mismatches;
        }

        if (dto.getConfigurationRequestMethodEnum() != ConfigurationRequestMethodEnum.SCHEDULED) {
            return List.of();
        }

        long scheduleMs = dto.getScheduleTime() == null ? 0L : dto.getScheduleTime();
        if (scheduleMs <= 0) {
            return List.of();
        }
        scheduleMs = Math.min(scheduleMs, MAX_SCHEDULE_TIME_MS);
        long deadline = System.currentTimeMillis() + scheduleMs;
        return awaitScheduledVersionPoll(items, deadline, scheduleMs);
    }

    /**
     * 用调度器链式触发读库（无 while）：与超时任务共用同一把锁，避免「超时返回空」与「刚读到变更」竞态。
     */
    private List<ConfigurationDetailVo> awaitScheduledVersionPoll(
            List<ConfigurationRequestQueryItem> items, long deadline, long scheduleMs) {
        CompletableFuture<List<ConfigurationDetailVo>> out = new CompletableFuture<>();
        Object gate = new Object();
        AtomicBoolean finished = new AtomicBoolean(false);
        AtomicReference<ScheduledFuture<?>> pollRef = new AtomicReference<>();
        AtomicReference<ScheduledFuture<?>> timeoutRef = new AtomicReference<>();

        Runnable cancelScheduled = () -> {
            ScheduledFuture<?> p = pollRef.getAndSet(null);
            if (p != null) {
                p.cancel(false);
            }
            ScheduledFuture<?> t = timeoutRef.getAndSet(null);
            if (t != null) {
                t.cancel(false);
            }
        };

        Consumer<List<ConfigurationDetailVo>> completeOnce = value -> {
            if (finished.compareAndSet(false, true)) {
                cancelScheduled.run();
                out.complete(value);
            }
        };

        Runnable[] pollTick = new Runnable[1];
        pollTick[0] = () -> {
            synchronized (gate) {
                if (finished.get()) {
                    return;
                }
                List<ConfigurationDetailVo> changed;
                try {
                    changed = collectVersionMismatches(items);
                } catch (RuntimeException ex) {
                    if (finished.compareAndSet(false, true)) {
                        cancelScheduled.run();
                        out.completeExceptionally(ex);
                    }
                    return;
                }
                if (!changed.isEmpty()) {
                    completeOnce.accept(changed);
                    return;
                }
                long now = System.currentTimeMillis();
                if (now >= deadline) {
                    completeOnce.accept(List.of());
                    return;
                }
                long delay = Math.min(LONG_POLL_INTERVAL_MS, deadline - now);
                if (delay <= 0) {
                    completeOnce.accept(List.of());
                    return;
                }
                ScheduledFuture<?> next = configurationLongPollScheduler.schedule(
                        pollTick[0], delay, TimeUnit.MILLISECONDS);
                ScheduledFuture<?> prev = pollRef.getAndSet(next);
                if (prev != null) {
                    prev.cancel(false);
                }
            }
        };

        ScheduledFuture<?> timeoutFut = configurationLongPollScheduler.schedule(
                () -> {
                    synchronized (gate) {
                        if (!finished.get()) {
                            completeOnce.accept(List.of());
                        }
                    }
                },
                scheduleMs,
                TimeUnit.MILLISECONDS);
        timeoutRef.set(timeoutFut);

        ScheduledFuture<?> firstPoll = configurationLongPollScheduler.schedule(pollTick[0], 0, TimeUnit.MILLISECONDS);
        pollRef.set(firstPoll);

        try {
            return out.get();
        } catch (InterruptedException e) {
            synchronized (gate) {
                if (finished.compareAndSet(false, true)) {
                    cancelScheduled.run();
                    out.complete(List.of());
                } else {
                    cancelScheduled.run();
                }
            }
            Thread.currentThread().interrupt();
            return List.of();
        } catch (ExecutionException e) {
            Throwable c = e.getCause();
            if (c instanceof RuntimeException re) {
                throw re;
            }
            if (c instanceof Error err) {
                throw err;
            }
            throw new IllegalStateException(c);
        }
    }

    /**
     * 返回客户端版本与库中 version 不一致的配置详情；无顺序保证。
     */
    private List<ConfigurationDetailVo> collectVersionMismatches(List<ConfigurationRequestQueryItem> items) {
        List<ConfigurationDetailVo> out = new ArrayList<>();
        for (ConfigurationRequestQueryItem item : items) {
            if (item.getConfigId() == null) {
                throw new DihuanException(ResultCodeEnum.DATA_EMPTY, "配置请求项中 configId 不能为空");
            }
            ConfigurationInfo entity = configurationInfoMapper.selectById(item.getConfigId());
            if (entity == null) {
                throw new DihuanException(ResultCodeEnum.CONFIGURATION_NOT_FOUND);
            }
            if (!Objects.equals(entity.getVersion(), item.getConfigVersion())) {
                out.add(toDetailVo(entity));
            }
        }
        return out;
    }

    private ConfigurationDetailVo toDetailVo(ConfigurationInfo e) {
        ConfigurationDetailVo vo = new ConfigurationDetailVo();
        BeanUtils.copyProperties(e, vo);
        return vo;
    }

    private ConfigurationListItemVo toListItemVo(ConfigurationInfo e) {
        return ConfigurationListItemVo.builder()
                .id(e.getId())
                .name(e.getName())
                .code(e.getCode())
                .description(e.getDescription())
                .type(e.getType())
                .contentPreview(preview(e.getContent()))
                .environment(e.getEnvironment())
                .creatorId(e.getCreatorId())
                .version(e.getVersion())
                .build();
    }

    private ConfigurationHistoryVo toHistoryVo(ConfigurationHistory h) {
        return ConfigurationHistoryVo.builder()
                .id(h.getId())
                .configurationId(h.getConfigurationId())
                .description(h.getDescription())
                .name(h.getName())
                .code(h.getCode())
                .type(h.getType())
                .contentPreview(preview(h.getContent()))
                .environment(h.getEnvironment())
                .timestamp(h.getTimestamp())
                .version(h.getVersion())
                .operateUserId(h.getOperateUserId())
                .build();
    }

    private static String preview(String content) {
        if (content == null || content.isEmpty()) {
            return null;
        }
        if (content.length() <= CONTENT_PREVIEW_MAX) {
            return content;
        }
        return content.substring(0, CONTENT_PREVIEW_MAX) + "...";
    }

    private static void validateTypeAndEnvironment(Integer type, Integer environment) {
        if (!ConfigurationTypeEnum.isValid(type)) {
            throw new DihuanException(ResultCodeEnum.ILLEGAL_ENUM_VALUE, "配置类别不合法");
        }
        if (!ConfigurationEnvironmentEnum.isValid(environment)) {
            throw new DihuanException(ResultCodeEnum.ILLEGAL_ENUM_VALUE, "配置环境不合法");
        }
    }

    private static void requireNonBlank(String s, String message) {
        if (s == null || s.trim().isEmpty()) {
            throw new DihuanException(ResultCodeEnum.DATA_EMPTY, message);
        }
    }

    private static Long currentUserId() {
        Object loginIdObj = StpUtil.getLoginId();
        if (loginIdObj instanceof Long) {
            return (Long) loginIdObj;
        }
        return Long.parseLong(loginIdObj.toString());
    }

    /** 配置版本：毫秒级 Unix 时间戳，创建/修改时写入主表与历史表 */
    private static long newConfigVersion() {
        return System.currentTimeMillis();
    }
}
