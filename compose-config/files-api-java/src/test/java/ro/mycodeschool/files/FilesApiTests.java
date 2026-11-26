package ro.mycodeschool.files;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FilesApiTests {

    private static final Path STORAGE = createStorage();

    @Autowired
    private MockMvc mockMvc;

    @DynamicPropertySource
    static void storage(DynamicPropertyRegistry registry) {
        registry.add("storage.path", STORAGE::toString);
    }

    private static Path createStorage() {
        try {
            return Files.createTempDirectory("files-api-tests-");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @BeforeEach
    void emptyStorage() throws IOException {
        Files.createDirectories(STORAGE);
        try (Stream<Path> children = Files.list(STORAGE)) {
            for (Path child : children.toList()) {
                Files.delete(child);
            }
        }
    }

    private static MockMultipartFile file(String name, String content) {
        return new MockMultipartFile("file", name, "application/octet-stream", content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("health: storage writable returns 200 on live and ready")
    void health_storageWritable_returns200() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/health/live")).andExpect(status().isOk());
        mockMvc.perform(get("/health/ready")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("health ready: storage folder removed returns 503, live stays 200")
    void healthReady_storageFolderRemoved_returns503() throws Exception {
        // Arrange
        try (Stream<Path> tree = Files.walk(STORAGE)) {
            for (Path path : tree.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }

        // Act & Assert
        mockMvc.perform(get("/health/ready")).andExpect(status().isServiceUnavailable());
        mockMvc.perform(get("/health/live")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("upload, list, download: returns the same content")
    void uploadListDownload_happyPath_returnsSameContent() throws Exception {
        // Act & Assert
        mockMvc.perform(multipart("/api/files").file(file("hello.txt", "Hello files")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/files/hello.txt"))
                .andExpect(jsonPath("$.name").value("hello.txt"))
                .andExpect(jsonPath("$.sizeBytes").value(11))
                .andExpect(jsonPath("$.contentType").value("text/plain"));
        mockMvc.perform(get("/api/files"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.totalBytes").value(11))
                .andExpect(jsonPath("$.items[0].name").value("hello.txt"));
        mockMvc.perform(get("/api/files/hello.txt"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello files"));
    }

    @Test
    @DisplayName("upload: markdown file gets the text/markdown content type")
    void upload_markdownFile_getsMarkdownContentType() throws Exception {
        // Act & Assert
        mockMvc.perform(multipart("/api/files").file(file("notes.md", "# Title")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contentType").value("text/markdown"));
    }

    @Test
    @DisplayName("list: several files are sorted by name")
    void list_severalFiles_sortedByName() throws Exception {
        // Arrange
        mockMvc.perform(multipart("/api/files").file(file("b.txt", "b")));
        mockMvc.perform(multipart("/api/files").file(file("a.txt", "a")));

        // Act & Assert
        mockMvc.perform(get("/api/files"))
                .andExpect(jsonPath("$.items[0].name").value("a.txt"))
                .andExpect(jsonPath("$.items[1].name").value("b.txt"));
    }

    @Test
    @DisplayName("upload: path in the name stores only the file name")
    void upload_pathInName_storesOnlyTheFileName() throws Exception {
        // Act & Assert
        mockMvc.perform(multipart("/api/files").file(file("../../etc/evil.txt", "x")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("evil.txt"));
    }

    @Test
    @DisplayName("upload: file larger than max returns 413 with detail")
    void upload_fileLargerThanMax_returns413WithDetail() throws Exception {
        // Arrange
        var big = new MockMultipartFile("file", "big.txt", "text/plain", new byte[3 * 1024 * 1024]);

        // Act & Assert
        mockMvc.perform(multipart("/api/files").file(big))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.detail").value("file exceeds 2 MB (storage.max-file-mb)."));
    }

    @Test
    @DisplayName("upload: exe extension returns 415 with detail")
    void upload_exeExtension_returns415WithDetail() throws Exception {
        // Act & Assert
        mockMvc.perform(multipart("/api/files").file(file("virus.exe", "x")))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.detail")
                        .value("extension '.exe' is not allowed. Allowed: .txt, .md, .png, .jpg, .pdf"));
    }

    @Test
    @DisplayName("upload: same name twice returns 409")
    void upload_sameNameTwice_returns409() throws Exception {
        // Arrange
        mockMvc.perform(multipart("/api/files").file(file("a.txt", "one"))).andExpect(status().isCreated());

        // Act & Assert
        mockMvc.perform(multipart("/api/files").file(file("a.txt", "two")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("File 'a.txt' already exists."));
    }

    @Test
    @DisplayName("upload: missing file part returns 400")
    void upload_missingFilePart_returns400() throws Exception {
        // Act & Assert
        mockMvc.perform(multipart("/api/files"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("file is required (multipart field 'file')."));
    }

    @Test
    @DisplayName("download: missing file returns 404 with detail")
    void download_missingFile_returns404WithDetail() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/files/nope.txt"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("File 'nope.txt' not found."));
    }

    @Test
    @DisplayName("delete: existing file returns 204 and the file is gone")
    void delete_existingFile_returns204ThenFileIsGone() throws Exception {
        // Arrange
        mockMvc.perform(multipart("/api/files").file(file("a.txt", "x")));

        // Act & Assert
        mockMvc.perform(delete("/api/files/a.txt")).andExpect(status().isNoContent());
        mockMvc.perform(get("/api/files/a.txt")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("config: shows effective storage values")
    void config_showsEffectiveStorageValues() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("files-api"))
                .andExpect(jsonPath("$.profiles[0]").value("default"))
                .andExpect(jsonPath("$.storage.path").value(endsWith(STORAGE.getFileName().toString())))
                .andExpect(jsonPath("$.storage.maxFileMb").value(2))
                .andExpect(jsonPath("$.storage.overwrite").value(false))
                .andExpect(jsonPath("$.storage.allowedExtensions[0]").value(".txt"))
                .andExpect(content().string(containsString("freeMb")));
    }
}
