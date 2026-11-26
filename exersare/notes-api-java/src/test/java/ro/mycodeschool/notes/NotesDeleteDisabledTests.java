package ro.mycodeschool.notes;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = "features.allow-delete=false")
class NotesDeleteDisabledTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("delete: allow-delete false returns 403 with detail")
    void delete_allowDeleteFalse_returns403WithDetail() throws Exception {
        // Act & Assert
        mockMvc.perform(delete("/api/notes/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Deleting notes is disabled (features.allow-delete=false)."));
    }
}
