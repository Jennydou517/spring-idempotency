package io.github.idempotency.ride.config;

import io.github.idempotency.ride.reaper.ReaperProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@EnableConfigurationProperties(ReaperProperties.class)
public class SchedulingConfig {
}
