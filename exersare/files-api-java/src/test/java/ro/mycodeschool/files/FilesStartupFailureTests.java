package ro.mycodeschool.files;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import ro.mycodeschool.files.config.StorageProperties;

import static org.assertj.core.api.Assertions.assertThat;

class FilesStartupFailureTests {

    @EnableConfigurationProperties(StorageProperties.class)
    static class PropertiesOnly {
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(PropertiesOnly.class)
            .withPropertyValues("storage.path=storage", "storage.max-file-mb=2", "storage.allowed-extensions=.txt,.md");

    @Test
    @DisplayName("startup: valid properties bind the comma separated extensions")
    void startup_validProperties_bindsExtensions() {
        // Act & Assert
        runner.run(context -> assertThat(context.getBean(StorageProperties.class).effectiveExtensions())
                .containsExactly(".txt", ".md"));
    }

    @Test
    @DisplayName("startup: max file mb out of range fails")
    void startup_maxFileMbOutOfRange_fails() {
        // Act & Assert
        runner.withPropertyValues("storage.max-file-mb=500")
                .run(context -> assertThat(context).getFailure().hasStackTraceContaining("storage.max-file-mb"));
    }

    @Test
    @DisplayName("startup: extension without a leading dot fails")
    void startup_extensionWithoutDot_fails() {
        // Act & Assert
        runner.withPropertyValues("storage.allowed-extensions=txt")
                .run(context -> assertThat(context).getFailure().hasStackTraceContaining("must start with '.'"));
    }
}
