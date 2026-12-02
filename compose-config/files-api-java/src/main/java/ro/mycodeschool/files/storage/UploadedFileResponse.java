package ro.mycodeschool.files.storage;

import java.time.Instant;

public record UploadedFileResponse(String name, long sizeBytes, String contentType, Instant modifiedAt) {
}
