package ro.mycodeschool.status.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "http")
@Validated
public record HttpProperties(
        @Min(1) @Max(60) int timeoutSeconds,
        @Min(0) @Max(5) int retries) {
}
