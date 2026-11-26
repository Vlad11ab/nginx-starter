package ro.mycodeschool.notes.notes;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.mycodeschool.notes.config.FeaturesProperties;
import ro.mycodeschool.notes.config.NoteLimitsProperties;
import ro.mycodeschool.notes.config.PagingProperties;
import ro.mycodeschool.notes.errors.BadRequestException;
import ro.mycodeschool.notes.errors.ForbiddenException;
import ro.mycodeschool.notes.errors.NotFoundException;

import java.time.Instant;

@Service
@Transactional
public class NoteService {

    private final NoteRepository repository;
    private final PagingProperties paging;
    private final NoteLimitsProperties limits;
    private final FeaturesProperties features;

    public NoteService(NoteRepository repository, PagingProperties paging, NoteLimitsProperties limits,
                       FeaturesProperties features) {
        this.repository = repository;
        this.paging = paging;
        this.limits = limits;
        this.features = features;
    }

    @Transactional(readOnly = true)
    public NotePageResponse getPage(int page, Integer pageSize) {
        int size = pageSize == null ? paging.defaultPageSize() : pageSize;
        if (page < 1) {
            throw new BadRequestException("page must be at least 1.");
        }
        if (size < 1) {
            throw new BadRequestException("pageSize must be at least 1.");
        }
        if (size > paging.maxPageSize()) {
            throw new BadRequestException("pageSize must be at most " + paging.maxPageSize() + ".");
        }
        var result = repository.findAll(PageRequest.of(page - 1, size, Sort.by("id")));
        return new NotePageResponse(page, size, result.getTotalElements(),
                result.getContent().stream().map(NoteResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public NoteResponse getById(long id) {
        return NoteResponse.from(find(id));
    }

    public NoteResponse create(NoteRequest request) {
        ensureTitleLength(request.title());
        var note = repository.save(new Note(request.title(), request.content(), Instant.now()));
        return NoteResponse.from(note);
    }

    public NoteResponse update(long id, NoteRequest request) {
        ensureTitleLength(request.title());
        var note = find(id);
        note.update(request.title(), request.content(), Instant.now());
        return NoteResponse.from(repository.save(note));
    }

    public void delete(long id) {
        if (!features.allowDelete()) {
            throw new ForbiddenException("Deleting notes is disabled (features.allow-delete=false).");
        }
        repository.delete(find(id));
    }

    private Note find(long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Note " + id + " not found."));
    }

    private void ensureTitleLength(String title) {
        if (title.length() > limits.maxTitleLength()) {
            throw new BadRequestException("title must have at most " + limits.maxTitleLength() + " characters.");
        }
    }
}
