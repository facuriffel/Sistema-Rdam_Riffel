package com.i2t.rdam.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Habilita las anotaciones @Async y @Scheduled.
 * Sin esta config las notificaciones de email y el cron de vencimientos no funcionan.
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncSchedulingConfig {

    /**
     * Pool de hilos dedicado para tareas asíncronas (emails).
     * Separado del pool general para no bloquear requests HTTP.
     */
    @Bean(name = "emailTaskExecutor")
    public Executor emailTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("email-");
        executor.initialize();
        return executor;
    }
}
