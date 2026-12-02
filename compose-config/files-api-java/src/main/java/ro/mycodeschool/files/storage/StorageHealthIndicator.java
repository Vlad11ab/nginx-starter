package ro.mycodeschool.files.storage;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component("storage")
public class StorageHealthIndicator implements HealthIndicator {

    private final FileService files;

    public StorageHealthIndicator(FileService files) {
        this.files = files;
    }

    @Override
    public Health health() {
        if (files.canWrite()) {
            return Health.up().withDetail("path", files.rootPath().toString()).build();
        }
        return Health.down()
                .withDetail("error", "Storage folder '" + files.rootPath() + "' is missing or not writable.")
                .build();
    }
}
