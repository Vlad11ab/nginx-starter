package ro.mycodeschool.greeting;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"app.language=ro", "app.signature=from compose"})
@AutoConfigureMockMvc
class RomanianAndSignatureTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void hello_usesSalutAndReturnsSignature() throws Exception {
        // Arrange

        // Act
        var result = mockMvc.perform(get("/hello").param("name", "Ana"));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Salut, Ana!"))
                .andExpect(jsonPath("$.language").value("ro"))
                .andExpect(jsonPath("$.signature").value("from compose"));
    }
}
