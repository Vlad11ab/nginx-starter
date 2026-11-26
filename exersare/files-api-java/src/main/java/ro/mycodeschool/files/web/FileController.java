package ro.mycodeschool.files.web;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;
import ro.mycodeschool.files.storage.FileListResponse;
import ro.mycodeschool.files.storage.FileService;
import ro.mycodeschool.files.storage.SaveResult;
import ro.mycodeschool.files.storage.UploadedFileResponse;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService service;

    public FileController(FileService service) {
        this.service = service;
    }

    @GetMapping
    public FileListResponse list() {
        return service.list();
    }

    @GetMapping("/{name}")
    public ResponseEntity<Resource> download(@PathVariable String name) {
        Path path = service.open(name);
        String fileName = path.getFileName().toString();
        return ResponseEntity.ok()
                .contentType(service.contentTypeOf(fileName))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                .body(new FileSystemResource(path));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UploadedFileResponse> upload(@RequestParam(value = "file", required = false) MultipartFile file) {
        SaveResult result = service.save(file);
        if (result.replaced()) {
            return ResponseEntity.ok(result.file());
        }
        URI location = URI.create("/api/files/" + UriUtils.encodePathSegment(result.file().name(), StandardCharsets.UTF_8));
        return ResponseEntity.created(location).body(result.file());
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name) {
        service.delete(name);
        return ResponseEntity.noContent().build();
    }
}
