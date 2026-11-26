package ro.mycodeschool.notes;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import ro.mycodeschool.notes.notes.NoteRepository;
import ro.mycodeschool.notes.notes.NoteSeeder;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {"seed.enabled=true", "seed.count=3"})
class NotesSeedTests {

    @Autowired
    private NoteSeeder seeder;

    @Autowired
    private NoteRepository repository;

    @Test
    @DisplayName("seed: enabled on an empty table inserts the configured count")
    void seed_enabledOnEmptyTable_insertsConfiguredCount() {
        // Arrange
        repository.deleteAll();

        // Act
        seeder.run(null);

        // Assert
        assertThat(repository.count()).isEqualTo(3);
    }

    @Test
    @DisplayName("seed: non-empty table is left untouched")
    void seed_nonEmptyTable_isLeftUntouched() {
        // Arrange
        repository.deleteAll();
        seeder.run(null);

        // Act
        seeder.run(null);

        // Assert
        assertThat(repository.count()).isEqualTo(3);
    }
}
