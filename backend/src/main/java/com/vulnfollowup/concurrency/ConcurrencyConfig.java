package com.vulnfollowup.concurrency;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Pool de hilos compartido para tareas pesadas en segundo plano (importación JSON, informes).
 */
@Configuration
public class ConcurrencyConfig {

  @Bean(destroyMethod = "shutdown")
  public ExecutorService backgroundExecutor() {
    return Executors.newFixedThreadPool(4);
  }
}
