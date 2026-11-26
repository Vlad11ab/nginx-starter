package ro.mycodeschool.status;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "http.retries=0")
@AutoConfigureMockMvc
class StatusUnhealthyTest {

    private static final FakeServices FAKE = new FakeServices();

    @DynamicPropertySource
    static void services(DynamicPropertyRegistry registry) {
        registry.add("services.greeting", () -> FAKE.url("/greeting"));
        registry.add("services.notes", () -> FAKE.url("/notes"));
        registry.add("services.files", () -> FAKE.url("/broken"));
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void statusByName_whenServiceAnswers503_reportsUnhealthyWithStatusCode() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/status/files"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.up").value(false))
                .andExpect(jsonPath("$.statusCode").value(503))
                .andExpect(jsonPath("$.attempts").value(1))
                .andExpect(jsonPath("$.error").value("unhealthy (HTTP 503)"));
    }
}
