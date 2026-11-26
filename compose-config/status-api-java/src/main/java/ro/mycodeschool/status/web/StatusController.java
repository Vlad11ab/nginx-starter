package ro.mycodeschool.status.web;

import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import ro.mycodeschool.status.services.ServiceCheck;
import ro.mycodeschool.status.services.ServiceChecker;

@RestController
public class StatusController {

    private final ServiceChecker checker;

    public StatusController(ServiceChecker checker) {
        this.checker = checker;
    }

    @GetMapping("/status")
    public ResponseEntity<StatusResponse> all() {
        List<ServiceCheck> checks = checker.checkAll();
        boolean allUp = checks.stream().allMatch(ServiceCheck::up);
        HttpStatus status = allUp ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;
        return ResponseEntity.status(status).body(new StatusResponse(allUp, Instant.now(), checks));
    }

    @GetMapping("/status/{name}")
    public ServiceCheck one(@PathVariable String name) {
        return checker.check(name);
    }
}
