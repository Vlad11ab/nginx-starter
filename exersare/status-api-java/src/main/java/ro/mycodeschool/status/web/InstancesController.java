package ro.mycodeschool.status.web;

import java.net.http.HttpClient;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.mycodeschool.status.errors.BadRequestException;
import ro.mycodeschool.status.errors.ServiceUnavailableException;
import ro.mycodeschool.status.services.ServiceChecker;

@RestController
public class InstancesController {

    private final ServiceChecker checker;

    public InstancesController(ServiceChecker checker) {
        this.checker = checker;
    }

    @GetMapping("/instances")
    public Map<String, Object> instances(@RequestParam(defaultValue = "10") int times) {
        if (times < 1 || times > 50) {
            throw new BadRequestException("times must be between 1 and 50.");
        }

        String url = checker.urlOf("greeting");
        Map<String, Integer> instances = new LinkedHashMap<>();

        for (int i = 0; i < times; i++) {
            try (HttpClient client = checker.newHttpClient()) {
                Map<String, Object> body = checker.restClient(client).get()
                        .uri(url + "/hello?name=status")
                        .retrieve()
                        .body(new ParameterizedTypeReference<Map<String, Object>>() {
                        });
                Object instance = body == null ? null : body.get("instance");
                instances.merge(instance == null ? "unknown" : instance.toString(), 1, Integer::sum);
            } catch (RuntimeException exception) {
                throw new ServiceUnavailableException(
                        "greeting did not respond: " + ServiceChecker.describe(exception) + ".");
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("times", times);
        response.put("instances", instances);
        return response;
    }
}
