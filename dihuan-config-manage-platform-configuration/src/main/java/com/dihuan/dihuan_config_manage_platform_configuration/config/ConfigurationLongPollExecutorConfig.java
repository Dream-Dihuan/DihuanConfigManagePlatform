package com.dihuan.dihuan_config_manage_platform_configuration.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class ConfigurationLongPollExecutorConfig {

    private static final int MIN_POOL_SIZE = 8;

    /**
     * 专用于配置长轮询（SCHEDULED）：用 {@link ScheduledExecutorService#schedule} 链式调度读库，无 while。
     */
    @Bean(name = "configurationLongPollScheduler", destroyMethod = "shutdown")
    public ScheduledExecutorService configurationLongPollScheduler() {
        int n = Math.max(MIN_POOL_SIZE, Runtime.getRuntime().availableProcessors() * 2);
        ThreadFactory factory = new ThreadFactory() {
            private final AtomicInteger seq = new AtomicInteger(1);

            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, "config-long-poll-" + seq.getAndIncrement());
                t.setDaemon(false);
                return t;
            }
        };
        return Executors.newScheduledThreadPool(n, factory);
    }
}
