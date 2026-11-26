package ro.mycodeschool.notes;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import ro.mycodeschool.notes.config.NoteLimitsProperties;
import ro.mycodeschool.notes.config.PagingProperties;
import ro.mycodeschool.notes.config.SeedProperties;

import static org.assertj.core.api.Assertions.assertThat;

class NotesStartupFailureTests {

    @EnableConfigurationProperties({SeedProperties.class, PagingProperties.class, NoteLimitsProperties.class})
    static class PropertiesOnly {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesOnly.class)
            .withPropertyValues("seed.count=5", "paging.default-page-size=10", "paging.max-page-size=50",
                    "notes.max-title-length=100");

    @Test
    @DisplayName("startup: valid properties start the context")
    void startup_validProperties_startsTheContext() {
        // Act & Assert
        runner.run(context -> assertThat(context).hasNotFailed());
    }

    @Test
    @DisplayName("startup: seed count out of range fails")
    void startup_seedCountOutOfRange_fails() {
        // Act & Assert
        runner.withPropertyValues("seed.count=500")
                .run(context -> assertThat(context).getFailure().hasStackTraceContaining("seed.count"));
    }

    @Test
    @DisplayName("startup: default page size above max fails")
    void startup_defaultPageSizeAboveMax_fails() {
        // Act & Assert
        runner.withPropertyValues("paging.max-page-size=5")
                .run(context -> assertThat(context).getFailure()
                        .hasStackTraceContaining("paging.default-page-size must not be greater than paging.max-page-size"));
    }

    @Test
    @DisplayName("startup: max title length out of range fails")
    void startup_maxTitleLengthOutOfRange_fails() {
        // Act & Assert
        runner.withPropertyValues("notes.max-title-length=1000")
                .run(context -> assertThat(context).getFailure().hasStackTraceContaining("notes.max-title-length"));
    }
}
