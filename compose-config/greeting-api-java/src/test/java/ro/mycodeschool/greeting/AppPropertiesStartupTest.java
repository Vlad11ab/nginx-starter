package ro.mycodeschool.greeting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import ro.mycodeschool.greeting.config.AppProperties;

class AppPropertiesStartupTest {

    @Configuration
    @EnableConfigurationProperties(AppProperties.class)
    static class PropertiesConfig {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(PropertiesConfig.class)
            .withPropertyValues("app.name=Greeting API", "app.greeting=Hello", "app.language=en",
                    "app.max-name-length=20", "app.signature=");

    @Test
    void startup_withValidValues_succeeds() {
        // Arrange

        // Act
        runner.run(context -> {
            // Assert
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(AppProperties.class).language()).isEqualTo("en");
        });
    }

    @Test
    void startup_withUnsupportedLanguage_fails() {
        // Arrange

        // Act
        runner.withPropertyValues("app.language=de").run(context -> {
            // Assert
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(BindValidationException.class);
            assertThat(rootCauseText(context.getStartupFailure())).contains("language", "must be 'en' or 'ro'");
        });
    }

    @Test
    void startup_withMaxNameLengthOutOfRange_fails() {
        // Arrange

        // Act
        runner.withPropertyValues("app.max-name-length=0").run(context -> {
            // Assert
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).hasRootCauseInstanceOf(BindValidationException.class);
            assertThat(rootCauseText(context.getStartupFailure())).contains("maxNameLength");
        });
    }

    private static String rootCauseText(Throwable failure) {
        Throwable root = failure;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return ((BindValidationException) root).getValidationErrors().getAllErrors().toString();
    }
}
