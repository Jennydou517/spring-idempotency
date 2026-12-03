package io.github.idempotency.ride.reaper;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Schedule and batch size for deleting expired idempotency records.
 */
@Validated
@ConfigurationProperties("rides.reaper")
public record ReaperProperties(@DefaultValue("1m") Duration initialDelay,
                               @DefaultValue("5m") Duration fixedDelay,
                               @Positive @DefaultValue("1000") int batchSize) {
}
