package ro.mycodeschool.files.web;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.mycodeschool.files.config.StorageProperties;
import ro.mycodeschool.files.storage.FileService;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ConfigController {

    private final Environment environment;
    private final StorageProperties storage;
    private final FileService files;

    public ConfigController(Environment environment, StorageProperties storage, FileService files) {
        this.environment = environment;
        this.storage = storage;
        this.files = files;
    }

    @GetMapping("/config")
    public Map<String, Object> get() {
        var section = new LinkedHashMap<String, Object>();
        section.put("path", files.rootPath().toString());
        section.put("maxFileMb", storage.maxFileMb());
        section.put("allowedExtensions", storage.effectiveExtensions());
        section.put("overwrite", storage.overwrite());
        section.put("freeMb", files.freeMb());

        var body = new LinkedHashMap<String, Object>();
        body.put("service", "files-api");
        body.put("profiles", profiles());
        body.put("instance", hostName());
        body.put("port", environment.getProperty("server.port", Integer.class, 8080));
        body.put("storage", section);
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
}
