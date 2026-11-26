package ro.mycodeschool.greeting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class GreetingApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void hello_withoutName_greetsTheWorld() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/hello"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello, world!"))
                .andExpect(jsonPath("$.app").value("Greeting API"))
                .andExpect(jsonPath("$.language").value("en"))
                .andExpect(jsonPath("$.signature").doesNotExist());
    }

    @Test
    void hello_withName_greetsThePerson() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/hello").param("name", "  Vlad "));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello, Vlad!"));
    }

    @Test
    void hello_withTooLongName_returnsBadRequest() throws Exception {
        // Arrange
        String name = "a".repeat(21);

        // Act
        var result = mockMvc.perform(get("/hello").param("name", name));

        // Assert
        result.andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("name must have at most 20 characters."));
    }

    @Test
    void config_showsEffectiveValues() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/config"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("greeting-api"))
                .andExpect(jsonPath("$.profiles[0]").value("default"))
                .andExpect(jsonPath("$.port").value(8080))
                .andExpect(jsonPath("$.instance").isNotEmpty())
                .andExpect(jsonPath("$.app.name").value("Greeting API"))
                .andExpect(jsonPath("$.app.maxNameLength").value(20));
    }

    @Test
    void health_reportsLiveAndReady() throws Exception {
        // Arrange

        // Act
        var live = mockMvc.perform(get("/health/live"));
        var ready = mockMvc.perform(get("/health/ready"));

        // Assert
        live.andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        ready.andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }
}
