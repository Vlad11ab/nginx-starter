package ro.mycodeschool.files.storage;

import java.util.List;

public record FileListResponse(String path, int count, long totalBytes, List<StoredFile> items) {
}
