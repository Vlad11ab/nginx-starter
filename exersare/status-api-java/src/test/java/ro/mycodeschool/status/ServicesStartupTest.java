package ro.mycodeschool.status;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import ro.mycodeschool.status.config.HttpProperties;
import ro.mycodeschool.status.config.ServicesProperties;
import ro.mycodeschool.status.config.StatusProperties;

class ServicesStartupTest {

    @Configuration
    @EnableConfigurationProperties({ServicesProperties.class, HttpProperties.class, StatusProperties.class})
    static class PropertiesConfig {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(PropertiesConfig.class)
            .withPropertyValues("http.timeout-seconds=3", "http.retries=1", "status.show-urls=true");

    @Test
    void startup_withAllServices_succeeds() {
        // Arrange

        // Act
        runner.withPropertyValues("services.greeting=http://greeting:8080", "services.notes=http://notes:8080",
                "services.files=http://files:8080").run(context -> {
            // Assert
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(ServicesProperties.class).files()).isEqualTo("http://files:8080");
        });
    }

    @Test
    void startup_withoutFilesUrl_fails() {
        // Arrange

        // Act
        runner.withPropertyValues("services.greeting=http://greeting:8080", "services.notes=http://notes:8080")
                .run(context -> {
                    // Assert
                    assertThat(context).hasFailed();
                    assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(BindValidationException.class);
                    assertThat(errors(context.getStartupFailure())).contains("files");
                });
    }

    @Test
    void startup_withNonHttpUrl_fails() {
        // Arrange

        // Act
        runner.withPropertyValues("services.greeting=ftp://greeting", "services.notes=http://notes:8080",
                "services.files=http://files:8080").run(context -> {
            // Assert
            assertThat(context).hasFailed();
            assertThat(errors(context.getStartupFailure())).contains("greeting", "must be an absolute http(s) URL");
        });
    }

    @Test
    void startup_withTimeoutOutOfRange_fails() {
        // Arrange

        // Act
        runner.withPropertyValues("services.greeting=http://greeting:8080", "services.notes=http://notes:8080",
                "services.files=http://files:8080", "http.timeout-seconds=99").run(context -> {
            // Assert
            assertThat(context).hasFailed();
            assertThat(errors(context.getStartupFailure())).contains("timeoutSeconds");
        });
    }

    private static String errors(Throwable failure) {
        Throwable root = failure;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return ((BindValidationException) root).getValidationErrors().getAllErrors().toString();
    }
}
