package ro.mycodeschool.files.storage;

import java.time.Instant;

public record StoredFile(String name, long sizeBytes, Instant modifiedAt) {
}
