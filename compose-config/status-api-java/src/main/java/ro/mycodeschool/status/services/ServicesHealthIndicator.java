package ro.mycodeschool.status.services;

import java.util.List;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class ServicesHealthIndicator implements HealthIndicator {

    private final ServiceChecker checker;

    public ServicesHealthIndicator(ServiceChecker checker) {
        this.checker = checker;
    }

    @Override
    public Health health() {
        List<String> down = checker.checkAll().stream()
                .filter(check -> !check.up())
                .map(ServiceCheck::name)
                .toList();

        if (down.isEmpty()) {
            return Health.up().withDetail("message", "All services are up.").build();
        }
        return Health.down().withDetail("message", "Down: " + String.join(", ", down)).build();
    }
}
