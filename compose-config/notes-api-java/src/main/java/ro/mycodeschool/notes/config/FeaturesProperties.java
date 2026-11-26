package ro.mycodeschool.notes.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "features")
@Validated
public record FeaturesProperties(boolean allowDelete) {
}
