package ro.mycodeschool.status.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.mycodeschool.status.config.HttpProperties;
import ro.mycodeschool.status.config.ServicesProperties;
import ro.mycodeschool.status.config.StatusProperties;

@RestController
public class ConfigController {

    private final ServicesProperties services;
    private final HttpProperties http;
    private final StatusProperties status;
    private final Environment environment;

    public ConfigController(ServicesProperties services, HttpProperties http, StatusProperties status,
            Environment environment) {
        this.services = services;
        this.http = http;
        this.status = status;
        this.environment = environment;
    }

    @GetMapping("/config")
    public Map<String, Object> config() {
        String[] active = environment.getActiveProfiles();
        boolean show = status.showUrls();

        Map<String, Object> servicesSection = new LinkedHashMap<>();
        servicesSection.put("greeting", show ? services.greeting() : "(hidden)");
        servicesSection.put("notes", show ? services.notes() : "(hidden)");
        servicesSection.put("files", show ? services.files() : "(hidden)");

        Map<String, Object> httpSection = new LinkedHashMap<>();
        httpSection.put("timeoutSeconds", http.timeoutSeconds());
        httpSection.put("retries", http.retries());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "status-api");
        body.put("profiles", active.length == 0 ? List.of("default") : List.of(active));
        body.put("instance", Hostname.get());
        body.put("port", environment.getProperty("server.port", Integer.class));
        body.put("services", servicesSection);
        body.put("http", httpSection);
        body.put("status", Map.of("showUrls", show));
        return body;
    }
}
