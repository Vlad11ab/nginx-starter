package ro.mycodeschool.status;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "status.show-urls=false")
@AutoConfigureMockMvc
class StatusShowUrlsFalseTest {

    private static final FakeServices FAKE = new FakeServices();

    @DynamicPropertySource
    static void services(DynamicPropertyRegistry registry) {
        registry.add("services.greeting", () -> FAKE.url("/greeting"));
        registry.add("services.notes", () -> FAKE.url("/notes"));
        registry.add("services.files", () -> FakeServices.closedPortUrl());
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void status_omitsUrlField() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/status/greeting"));

        // Assert
        result.andExpect(jsonPath("$.url").doesNotExist());
    }

    @Test
    void config_hidesUrls() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/config"));

        // Assert
        result.andExpect(jsonPath("$.services.greeting").value("(hidden)"))
                .andExpect(jsonPath("$.status.showUrls").value(false));
    }
}
