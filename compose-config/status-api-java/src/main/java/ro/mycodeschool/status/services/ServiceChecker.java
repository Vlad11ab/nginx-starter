package ro.mycodeschool.status.services;

import java.net.ConnectException;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpTimeoutException;
import java.nio.channels.UnresolvedAddressException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ro.mycodeschool.status.config.HttpProperties;
import ro.mycodeschool.status.config.ServicesProperties;
import ro.mycodeschool.status.config.StatusProperties;
import ro.mycodeschool.status.errors.NotFoundException;

@Service
public class ServiceChecker {

    public static final List<String> NAMES = List.of("greeting", "notes", "files");

    private final ServicesProperties services;
    private final HttpProperties http;
    private final StatusProperties status;

    public ServiceChecker(ServicesProperties services, HttpProperties http, StatusProperties status) {
        this.services = services;
        this.http = http;
        this.status = status;
    }

    public String urlOf(String name) {
        String url = switch (name) {
            case "greeting" -> services.greeting();
            case "notes" -> services.notes();
            case "files" -> services.files();
            default -> null;
        };
        return url == null ? null : url.replaceAll("/+$", "");
    }

    public ServiceCheck check(String name) {
        String url = urlOf(name);
        if (url == null) {
            throw new NotFoundException("Unknown service '" + name + "'. Use greeting, notes or files.");
        }

        long start = System.nanoTime();
        int attempts = 0;
        boolean up = false;
        Integer statusCode = null;
        String error = null;

        for (int attempt = 0; attempt <= http.retries() && !up; attempt++) {
            attempts++;
            try (HttpClient client = newHttpClient()) {
                statusCode = restClient(client).get()
                        .uri(url + "/health/ready")
                        .exchange((request, response) -> response.getStatusCode().value());
                up = statusCode >= 200 && statusCode < 300;
                error = up ? null : "unhealthy (HTTP " + statusCode + ")";
            } catch (RuntimeException exception) {
                statusCode = null;
                error = describe(exception);
            }
        }

        long ms = (System.nanoTime() - start) / 1_000_000;
        return new ServiceCheck(name, status.showUrls() ? url : null, up, statusCode, ms, attempts, error);
    }

    public List<ServiceCheck> checkAll() {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<ServiceCheck>> futures = new ArrayList<>();
            for (String name : NAMES) {
                futures.add(executor.submit(() -> check(name)));
            }
            List<ServiceCheck> checks = new ArrayList<>();
            for (Future<ServiceCheck> future : futures) {
                checks.add(future.get());
            }
            return checks;
        } catch (InterruptedException | ExecutionException exception) {
            throw new IllegalStateException("Status check was interrupted.", exception);
        }
    }

    public HttpClient newHttpClient() {
        return HttpClient.newBuilder().connectTimeout(timeout()).build();
    }

    public RestClient restClient(HttpClient client) {
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(client);
        factory.setReadTimeout(timeout());
        return RestClient.builder().requestFactory(factory).build();
    }

    public static String describe(Throwable exception) {
        if (hasCause(exception, HttpTimeoutException.class)) {
            return "timeout";
        }
        if (hasCause(exception, UnknownHostException.class) || hasCause(exception, UnresolvedAddressException.class)) {
            return "name not resolved";
        }
        if (hasCause(exception, ConnectException.class)) {
            return "connection refused";
        }
        return "request failed";
    }

    private Duration timeout() {
        return Duration.ofSeconds(http.timeoutSeconds());
    }

    private static boolean hasCause(Throwable exception, Class<? extends Throwable> type) {
        for (Throwable current = exception; current != null; current = current.getCause()) {
            if (type.isInstance(current)) {
                return true;
            }
        }
        return false;
    }
}
