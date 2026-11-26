package ro.mycodeschool.status.services;

import com.fasterxml.jackson.annotation.JsonInclude;

public record ServiceCheck(
        String name,
        @JsonInclude(JsonInclude.Include.NON_NULL) String url,
        boolean up,
        Integer statusCode,
        long ms,
        int attempts,
        @JsonInclude(JsonInclude.Include.NON_NULL) String error) {
}
