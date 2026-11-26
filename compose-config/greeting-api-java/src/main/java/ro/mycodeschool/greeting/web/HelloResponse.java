package ro.mycodeschool.greeting.web;

import com.fasterxml.jackson.annotation.JsonInclude;

public record HelloResponse(
        String message,
        String app,
        String language,
        String instance,
        @JsonInclude(JsonInclude.Include.NON_NULL) String signature) {
}
