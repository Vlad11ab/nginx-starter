package ro.mycodeschool.notes.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "notes")
@Validated
public record NoteLimitsProperties(@Min(1) @Max(255) int maxTitleLength) {
}
