package ro.mycodeschool.greeting.web;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ro.mycodeschool.greeting.config.AppProperties;
import ro.mycodeschool.greeting.errors.BadRequestException;

@RestController
public class HelloController {

    private static final Logger log = LoggerFactory.getLogger(HelloController.class);

    private final AppProperties app;

    public HelloController(AppProperties app) {
        this.app = app;
    }

    @GetMapping("/hello")
    public HelloResponse hello(@RequestParam(required = false) String name, HttpServletRequest request) {
        String person = name == null || name.isBlank() ? "world" : name.trim();

        if (person.length() > app.maxNameLength()) {
            throw new BadRequestException("name must have at most " + app.maxNameLength() + " characters.");
        }

        log.info("Greeting {} in {}", person, app.language());
        log.debug("Request from {}", request.getRemoteAddr());

        String word = "ro".equals(app.language()) && AppProperties.DEFAULT_GREETING.equals(app.greeting())
                ? "Salut"
                : app.greeting();

        return new HelloResponse(
                word + ", " + person + "!",
                app.name(),
                app.language(),
                Hostname.get(),
                app.signature() == null || app.signature().isEmpty() ? null : app.signature());
    }
}
