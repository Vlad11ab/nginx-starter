package ro.mycodeschool.notes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ro.mycodeschool.notes.notes.NoteRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class NotesApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private NoteRepository repository;

    @BeforeEach
    void emptyTable() {
        repository.deleteAll();
    }

    private static String body(String title, String content) {
        return """
                {"title": "%s", "content": "%s"}
                """.formatted(title, content);
    }

    @Test
    @DisplayName("health ready: database up returns 200")
    void healthReady_databaseUp_returns200() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/health/ready"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("health live: returns 200")
    void healthLive_returns200() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/health/live")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("crud happy path: create, read, update, delete")
    void crud_happyPath_createsReadsUpdatesAndDeletes() throws Exception {
        // Arrange
        var created = mockMvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON)
                        .content(body("First", "Hello")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("First"))
                .andExpect(jsonPath("$.updatedAt").isEmpty())
                .andReturn();
        var location = created.getResponse().getHeader("Location");

        // Act & Assert
        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("Hello"));
        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(body("Edited", "Changed")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Edited"))
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());
        mockMvc.perform(delete(location)).andExpect(status().isNoContent());
        mockMvc.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("get by id: missing note returns 404 with detail")
    void getById_missingNote_returns404WithDetail() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/notes/7"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Note 7 not found."));
    }

    @Test
    @DisplayName("create: empty title returns 400")
    void create_emptyTitle_returns400() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON).content(body("", "text")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("title must not be blank."));
    }

    @Test
    @DisplayName("create: title longer than configured returns 400 with detail")
    void create_titleLongerThanConfigured_returns400WithDetail() throws Exception {
        // Arrange
        var title = "x".repeat(101);

        // Act & Assert
        mockMvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON).content(body(title, "text")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("title must have at most 100 characters."));
    }

    @Test
    @DisplayName("get page: pageSize above max returns 400 with detail")
    void getPage_pageSizeAboveMax_returns400WithDetail() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/notes?pageSize=51"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("pageSize must be at most 50."));
    }

    @Test
    @DisplayName("get page: page below one returns 400")
    void getPage_pageBelowOne_returns400() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/notes?page=0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("page must be at least 1."));
    }

    @Test
    @DisplayName("get page: missing pageSize uses the configured default")
    void getPage_missingPageSize_usesConfiguredDefault() throws Exception {
        // Arrange
        for (int i = 1; i <= 12; i++) {
            mockMvc.perform(post("/api/notes").contentType(MediaType.APPLICATION_JSON).content(body("Note " + i, "text")))
                    .andExpect(status().isCreated());
        }

        // Act & Assert
        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.total").value(12))
                .andExpect(jsonPath("$.items.length()").value(10));
    }

    @Test
    @DisplayName("config: shows effective values without credentials")
    void config_showsEffectiveValuesWithoutCredentials() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("notes-api"))
                .andExpect(jsonPath("$.profiles[0]").value("default"))
                .andExpect(jsonPath("$.paging.maxPageSize").value(50))
                .andExpect(jsonPath("$.paging.defaultPageSizeWithinMax").doesNotExist())
                .andExpect(jsonPath("$.features.allowDelete").value(true))
                .andExpect(jsonPath("$.notes.maxTitleLength").value(100))
                .andExpect(jsonPath("$.database.url").value(org.hamcrest.Matchers.startsWith("jdbc:mysql://")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("password"))));
    }
}
