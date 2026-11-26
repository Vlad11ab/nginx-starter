package ro.mycodeschool.notes.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ro.mycodeschool.notes.notes.NotePageResponse;
import ro.mycodeschool.notes.notes.NoteRequest;
import ro.mycodeschool.notes.notes.NoteResponse;
import ro.mycodeschool.notes.notes.NoteService;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @GetMapping
    public NotePageResponse getPage(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(required = false) Integer pageSize) {
        return service.getPage(page, pageSize);
    }

    @GetMapping("/{id}")
    public NoteResponse getById(@PathVariable long id) {
        return service.getById(id);
    }

    @PostMapping
    public ResponseEntity<NoteResponse> create(@Valid @RequestBody NoteRequest request) {
        var note = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(note.id()).toUri();
        return ResponseEntity.created(location).body(note);
    }

    @PutMapping("/{id}")
    public NoteResponse update(@PathVariable long id, @Valid @RequestBody NoteRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
