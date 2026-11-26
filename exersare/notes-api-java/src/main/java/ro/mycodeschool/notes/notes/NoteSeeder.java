package ro.mycodeschool.notes.notes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import ro.mycodeschool.notes.config.SeedProperties;

import java.time.Instant;
import java.util.stream.IntStream;

@Component
public class NoteSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(NoteSeeder.class);

    private final NoteRepository repository;
    private final SeedProperties seed;

    public NoteSeeder(NoteRepository repository, SeedProperties seed) {
        this.repository = repository;
        this.seed = seed;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seed.enabled() || repository.count() > 0) {
            return;
        }
        var now = Instant.now();
        var notes = IntStream.rangeClosed(1, seed.count())
                .mapToObj(i -> new Note("Seed note " + i, "Created by SEED_ENABLED=true", now))
                .toList();
        repository.saveAll(notes);
        log.info("Seeded {} notes.", seed.count());
    }
}
