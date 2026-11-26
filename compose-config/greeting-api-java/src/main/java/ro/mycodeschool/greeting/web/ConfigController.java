package ro.mycodeschool.greeting.web;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.mycodeschool.greeting.config.AppProperties;

@RestController
public class ConfigController {

    private final AppProperties app;
    private final Environment environment;

    public ConfigController(AppProperties app, Environment environment) {
        this.app = app;
        this.environment = environment;
    }

    @GetMapping("/config")
    public Map<String, Object> config() {
        String[] active = environment.getActiveProfiles();

        Map<String, Object> appSection = new LinkedHashMap<>();
        appSection.put("name", app.name());
        appSection.put("greeting", app.greeting());
        appSection.put("language", app.language());
        appSection.put("maxNameLength", app.maxNameLength());
        appSection.put("signature", app.signature());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "greeting-api");
        body.put("profiles", active.length == 0 ? List.of("default") : List.of(active));
        body.put("instance", Hostname.get());
        body.put("port", environment.getProperty("server.port", Integer.class));
        body.put("app", appSection);
        return body;
    }
}
