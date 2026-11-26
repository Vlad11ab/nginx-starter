package ro.mycodeschool.status;

import java.security.Security;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class StatusApplication {

    public static void main(String[] args) {
        Security.setProperty("networkaddress.cache.ttl", "0");
        SpringApplication.run(StatusApplication.class, args);
    }
}
