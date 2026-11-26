package ro.mycodeschool.status.web;

import java.time.Instant;
import java.util.List;
import ro.mycodeschool.status.services.ServiceCheck;

public record StatusResponse(boolean allUp, Instant checkedAt, List<ServiceCheck> services) {
}
