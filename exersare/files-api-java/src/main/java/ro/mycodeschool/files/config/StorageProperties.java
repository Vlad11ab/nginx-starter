package ro.mycodeschool.files.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@ConfigurationProperties(prefix = "storage")
@Validated
public record StorageProperties(
        @NotBlank String path,
        @Min(1) @Max(100) int maxFileMb,
        List<@Pattern(regexp = "\\s*\\.\\S+\\s*", message = "must start with '.'") String> allowedExtensions,
        boolean overwrite) {

    public List<String> effectiveExtensions() {
        return allowedExtensions.stream().map(e -> e.trim().toLowerCase()).toList();
    }

    public long maxFileBytes() {
        return maxFileMb * 1024L * 1024L;
    }
}
