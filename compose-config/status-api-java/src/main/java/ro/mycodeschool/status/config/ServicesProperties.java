package ro.mycodeschool.status.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "services")
@Validated
public record ServicesProperties(
        @NotBlank @Pattern(regexp = "https?://\\S+", message = "must be an absolute http(s) URL") String greeting,
        @NotBlank @Pattern(regexp = "https?://\\S+", message = "must be an absolute http(s) URL") String notes,
        @NotBlank @Pattern(regexp = "https?://\\S+", message = "must be an absolute http(s) URL") String files) {
}
