package io.github.idempotency.ride.reaper;

import io.github.idempotency.ride.config.SchedulingConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.validation.ValidationAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.config.FixedDelayTask;
import org.springframework.scheduling.config.ScheduledTask;
import org.springframework.scheduling.config.ScheduledTaskHolder;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ReaperPropertiesIntegrationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(SchedulingConfig.class, IdempotencyRecordReaper.class)
            .withBean(IdempotencyRecordRepository.class,
                    () -> new IdempotencyRecordRepository(mock(JdbcClient.class)));

    @Test
    @DisplayName("IT context when reaper properties are absent should use the defaults")
    void context_whenReaperPropertiesAreAbsent_shouldUseDefaults() {
        runner.run(context -> {
            assertThat(context.getBean(ReaperProperties.class)).isEqualTo(
                    new ReaperProperties(Duration.ofMinutes(1), Duration.ofMinutes(5), 1000));
            assertSchedule(context, Duration.ofMinutes(1), Duration.ofMinutes(5));
        });
    }

    @Test
    @DisplayName("IT context when reaper properties are set should bind them and use the configured delays")
    void context_whenReaperPropertiesAreSet_shouldBindAndSchedule() {
        runner.withPropertyValues(
                "rides.reaper.initial-delay=2m",
                "rides.reaper.fixed-delay=35s",
                "rides.reaper.batch-size=42"
        ).run(context -> {
            assertThat(context.getBean(ReaperProperties.class)).isEqualTo(
                    new ReaperProperties(Duration.ofMinutes(2), Duration.ofSeconds(35), 42));
            assertSchedule(context, Duration.ofMinutes(2), Duration.ofSeconds(35));
        });
    }

    @Test
    @DisplayName("IT context when the batch size is zero should fail to start naming the property")
    void context_whenBatchSizeIsZero_shouldFailToStartNamingTheProperty() {
        runner.withPropertyValues("rides.reaper.batch-size=0").run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).rootCause().hasMessageContaining("batchSize");
        });
    }

    private void assertSchedule(ApplicationContext context, Duration initialDelay, Duration fixedDelay) {
        var tasks = context.getBeansOfType(ScheduledTaskHolder.class).values().stream()
                .flatMap(holder -> holder.getScheduledTasks().stream())
                .map(ScheduledTask::getTask)
                .filter(FixedDelayTask.class::isInstance)
                .map(FixedDelayTask.class::cast)
                .toList();

        assertThat(tasks).singleElement().satisfies(task -> {
            assertThat(task.getInitialDelayDuration()).isEqualTo(initialDelay);
            assertThat(task.getIntervalDuration()).isEqualTo(fixedDelay);
        });
    }
}
