package ro.mycodeschool.notes.notes;

import java.util.List;

public record NotePageResponse(int page, int pageSize, long total, List<NoteResponse> items) {
}
