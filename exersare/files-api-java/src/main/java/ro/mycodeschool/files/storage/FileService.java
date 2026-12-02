package ro.mycodeschool.files.storage;

import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ro.mycodeschool.files.config.StorageProperties;
import ro.mycodeschool.files.errors.BadRequestException;
import ro.mycodeschool.files.errors.ConflictException;
import ro.mycodeschool.files.errors.NotFoundException;
import ro.mycodeschool.files.errors.PayloadTooLargeException;
import ro.mycodeschool.files.errors.UnsupportedMediaTypeException;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
public class FileService {

    private static final String PROBE_NAME = ".healthcheck";

    private final StorageProperties properties;
    private final Path root;

    public FileService(StorageProperties properties) {
        this.properties = properties;
        this.root = Path.of(properties.path()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(root);
        } catch (IOException | RuntimeException e) {
            throw new StorageNotWritableException(properties.path());
        }
        if (!canWrite()) {
            throw new StorageNotWritableException(properties.path());
        }
    }

    public Path rootPath() {
        return root;
    }

    public boolean canWrite() {
        var probe = root.resolve(PROBE_NAME);
        try {
            if (!Files.isDirectory(root)) {
                return false;
            }
            Files.writeString(probe, "ok");
            Files.delete(probe);
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    public Long freeMb() {
        try {
            return Files.getFileStore(root).getUsableSpace() / (1024 * 1024);
        } catch (IOException e) {
            return null;
        }
    }

    public FileListResponse list() {
        try (Stream<Path> children = Files.list(root)) {
            List<StoredFile> items = children
                    .filter(Files::isRegularFile)
                    .filter(p -> !p.getFileName().toString().equals(PROBE_NAME))
                    .map(FileService::describe)
                    .sorted(Comparator.comparing(StoredFile::name))
                    .toList();
            long total = items.stream().mapToLong(StoredFile::sizeBytes).sum();
            return new FileListResponse(root.toString(), items.size(), total, items);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public SaveResult save(MultipartFile file) {
        if (file == null) {
            throw new BadRequestException("file is required (multipart field 'file').");
        }
        String name = cleanName(file.getOriginalFilename());
        if (name == null) {
            throw new BadRequestException("file name is empty or invalid.");
        }
        String extension = extensionOf(name);
        List<String> allowed = properties.effectiveExtensions();
        if (!allowed.contains(extension)) {
            throw new UnsupportedMediaTypeException(
                    "extension '" + extension + "' is not allowed. Allowed: " + String.join(", ", allowed));
        }
        if (file.getSize() > properties.maxFileBytes()) {
            throw new PayloadTooLargeException("file exceeds " + properties.maxFileMb() + " MB (storage.max-file-mb).");
        }
        Path target = root.resolve(name);
        boolean replaced = Files.exists(target);
        if (replaced && !properties.overwrite()) {
            throw new ConflictException("File '" + name + "' already exists.");
        }
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        StoredFile stored = describe(target);
        return new SaveResult(
                new UploadedFileResponse(name, stored.sizeBytes(), contentTypeOf(name).toString(), stored.modifiedAt()),
                replaced);
    }

    public Path open(String name) {
        return existing(name);
    }

    public MediaType contentTypeOf(String name) {
        if (name.toLowerCase().endsWith(".md")) {
            return MediaType.parseMediaType("text/markdown");
        }
        return MediaTypeFactory.getMediaType(name).orElse(MediaType.APPLICATION_OCTET_STREAM);
    }

    public void delete(String name) {
        try {
            Files.delete(existing(name));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path existing(String name) {
        String clean = cleanName(name);
        if (clean == null || clean.equals(PROBE_NAME) || !Files.isRegularFile(root.resolve(clean))) {
            throw new NotFoundException("File '" + name + "' not found.");
        }
        return root.resolve(clean);
    }

    private static StoredFile describe(Path path) {
        try {
            return new StoredFile(path.getFileName().toString(), Files.size(path), Files.getLastModifiedTime(path).toInstant());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String cleanName(String name) {
        String normalized = (name == null ? "" : name).replace('\\', '/');
        String clean = normalized.substring(normalized.lastIndexOf('/') + 1).trim();
        return clean.isEmpty() || clean.equals(".") || clean.equals("..") ? null : clean;
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 || dot == name.length() - 1 ? "" : name.substring(dot).toLowerCase();
    }
}
