package ro.mycodeschool.status;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StatusApiTest {

    private static final FakeServices FAKE = new FakeServices();
    private static final String CLOSED = FakeServices.closedPortUrl();

    @DynamicPropertySource
    static void services(DynamicPropertyRegistry registry) {
        registry.add("services.greeting", () -> FAKE.url("/greeting"));
        registry.add("services.notes", () -> FAKE.url("/notes"));
        registry.add("services.files", () -> CLOSED);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void status_whenFilesIsDown_returns503WithFullBody() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/status"));

        // Assert
        result.andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.allUp").value(false))
                .andExpect(jsonPath("$.services.length()").value(3))
                .andExpect(jsonPath("$.services[0].name").value("greeting"))
                .andExpect(jsonPath("$.services[0].up").value(true))
                .andExpect(jsonPath("$.services[0].statusCode").value(200))
                .andExpect(jsonPath("$.services[0].error").doesNotExist())
                .andExpect(jsonPath("$.services[2].name").value("files"))
                .andExpect(jsonPath("$.services[2].up").value(false))
                .andExpect(jsonPath("$.services[2].statusCode").isEmpty())
                .andExpect(jsonPath("$.services[2].attempts").value(2))
                .andExpect(jsonPath("$.services[2].error").value("connection refused"));
    }

    @Test
    void statusByName_forGreeting_reportsUp() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/status/greeting"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.up").value(true))
                .andExpect(jsonPath("$.attempts").value(1))
                .andExpect(jsonPath("$.url").value(FAKE.url("/greeting")));
    }

    @Test
    void statusByName_forFiles_reportsDown() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/status/files"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.up").value(false))
                .andExpect(jsonPath("$.url").value(CLOSED));
    }

    @Test
    void statusByName_forUnknownService_returnsNotFound() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/status/x"));

        // Assert
        result.andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Unknown service 'x'. Use greeting, notes or files."));
    }

    @Test
    void instances_countsAnswersPerInstance() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/instances").param("times", "3"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.times").value(3))
                .andExpect(jsonPath("$.instances.greeting-fake").value(3));
    }

    @Test
    void instances_withTimesOutOfRange_returnsBadRequest() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/instances").param("times", "51"));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("times must be between 1 and 50."));
    }

    @Test
    void config_showsEffectiveValues() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/config"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("status-api"))
                .andExpect(jsonPath("$.profiles[0]").value("default"))
                .andExpect(jsonPath("$.port").value(8080))
                .andExpect(jsonPath("$.services.notes").value(FAKE.url("/notes")))
                .andExpect(jsonPath("$.http.timeoutSeconds").value(3))
                .andExpect(jsonPath("$.http.retries").value(1))
                .andExpect(jsonPath("$.status.showUrls").value(true));
    }

    @Test
    void health_liveIsOkAndReadyIsUnavailableWhenFilesIsDown() throws Exception {
        // Arrange

        // Act
        var live = mockMvc.perform(get("/health/live"));
        var ready = mockMvc.perform(get("/health/ready"));

        // Assert
        live.andExpect(status().isOk());
        ready.andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("DOWN"))
                .andExpect(jsonPath("$.components.services.details.message").value("Down: files"));
    }
}
