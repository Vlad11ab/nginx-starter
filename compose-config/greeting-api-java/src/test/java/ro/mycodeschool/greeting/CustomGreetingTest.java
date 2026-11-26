package ro.mycodeschool.greeting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"app.language=ro", "app.greeting=Servus"})
@AutoConfigureMockMvc
class CustomGreetingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void hello_customGreetingWinsOverRomanianDefault() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/hello").param("name", "Ana"));

        // Assert
        result.andExpect(jsonPath("$.message").value("Servus, Ana!"));
    }
}
