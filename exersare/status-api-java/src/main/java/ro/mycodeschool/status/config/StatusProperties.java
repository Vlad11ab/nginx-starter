package ro.mycodeschool.status.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "status")
public record StatusProperties(boolean showUrls) {
}
