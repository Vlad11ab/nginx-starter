package ro.mycodeschool.notes.web;

import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.mycodeschool.notes.config.FeaturesProperties;
import ro.mycodeschool.notes.config.NoteLimitsProperties;
import ro.mycodeschool.notes.config.PagingProperties;
import ro.mycodeschool.notes.config.SeedProperties;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ConfigController {

    private final Environment environment;
    private final JdbcConnectionDetails database;
    private final SeedProperties seed;
    private final FeaturesProperties features;
    private final PagingProperties paging;
    private final NoteLimitsProperties limits;

    public ConfigController(Environment environment, JdbcConnectionDetails database, SeedProperties seed, FeaturesProperties features,
                            PagingProperties paging, NoteLimitsProperties limits) {
        this.environment = environment;
        this.database = database;
        this.seed = seed;
        this.features = features;
        this.paging = paging;
        this.limits = limits;
    }

    @GetMapping("/config")
    public Map<String, Object> get() {
        var body = new LinkedHashMap<String, Object>();
        body.put("service", "notes-api");
        body.put("profiles", profiles());
        body.put("instance", hostName());
        body.put("port", environment.getProperty("server.port", Integer.class, 8080));
        body.put("database", Map.of("url", withoutPassword(database.getJdbcUrl())));
        body.put("seed", seed);
        body.put("features", features);
        body.put("paging", paging);
        body.put("notes", limits);
        return body;
    }

    private List<String> profiles() {
        var active = environment.getActiveProfiles();
        return active.length == 0 ? List.of("default") : Arrays.asList(active);
    }

    private static String hostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "unknown";
        }
    }

    private static String withoutPassword(String url) {
        return url.replaceAll("(?i)(password=)[^&;]*", "$1***");
    }
}
