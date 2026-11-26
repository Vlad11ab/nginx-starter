package ro.mycodeschool.notes.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "seed")
@Validated
public record SeedProperties(boolean enabled, @Min(1) @Max(100) int count) {
}
