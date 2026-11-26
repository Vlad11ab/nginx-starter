package ro.mycodeschool.greeting.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app")
@Validated
public record AppProperties(
        @NotBlank String name,
        @NotBlank String greeting,
        @Pattern(regexp = "en|ro", message = "must be 'en' or 'ro'") String language,
        @Min(1) @Max(1000) int maxNameLength,
        String signature) {

    public static final String DEFAULT_GREETING = "Hello";
}
