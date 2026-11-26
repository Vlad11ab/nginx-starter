package ro.mycodeschool.files;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import ro.mycodeschool.files.config.StorageProperties;
import ro.mycodeschool.files.errors.ConflictException;
import ro.mycodeschool.files.errors.UnsupportedMediaTypeException;
import ro.mycodeschool.files.storage.FileService;
import ro.mycodeschool.files.storage.StorageNotWritableException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileServiceTests {

    @TempDir
    Path temp;

    private static MockMultipartFile file(String name, String content) {
        return new MockMultipartFile("file", name, "text/plain", content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    @DisplayName("save: configured extensions replace the default list")
    void save_extensionsConfigured_replacesTheDefaultList() {
        // Arrange
        var service = new FileService(new StorageProperties(temp.toString(), 2, List.of(".txt"), false));

        // Act & Assert
        assertThat(service.save(file("a.txt", "x")).replaced()).isFalse();
        assertThatThrownBy(() -> service.save(file("a.md", "x")))
                .isInstanceOf(UnsupportedMediaTypeException.class)
                .hasMessage("extension '.md' is not allowed. Allowed: .txt");
    }

    @Test
    @DisplayName("save: same name twice with overwrite replaces the content")
    void save_sameNameTwiceWithOverwrite_replacesTheContent() throws IOException {
        // Arrange
        var service = new FileService(new StorageProperties(temp.toString(), 2, List.of(".txt"), true));
        service.save(file("a.txt", "one"));

        // Act
        var result = service.save(file("a.txt", "second"));

        // Assert
        assertThat(result.replaced()).isTrue();
        assertThat(Files.readString(temp.resolve("a.txt"))).isEqualTo("second");
    }

    @Test
    @DisplayName("save: same name twice without overwrite throws conflict")
    void save_sameNameTwiceWithoutOverwrite_throwsConflict() {
        // Arrange
        var service = new FileService(new StorageProperties(temp.toString(), 2, List.of(".txt"), false));
        service.save(file("a.txt", "one"));

        // Act & Assert
        assertThatThrownBy(() -> service.save(file("a.txt", "two")))
                .isInstanceOf(ConflictException.class)
                .hasMessage("File 'a.txt' already exists.");
    }

    @Test
    @DisplayName("startup: storage path that is a file fails with a clear message")
    void startup_storagePathIsAFile_failsWithClearMessage() throws IOException {
        // Arrange
        Path notAFolder = Files.writeString(temp.resolve("not-a-folder"), "x");

        // Act & Assert
        assertThatThrownBy(() -> new FileService(new StorageProperties(notAFolder.toString(), 2, List.of(".txt"), false)))
                .isInstanceOf(StorageNotWritableException.class)
                .hasMessage("storage.path '" + notAFolder + "' is not writable.");
    }
}
