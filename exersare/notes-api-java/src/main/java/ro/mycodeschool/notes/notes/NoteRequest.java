package ro.mycodeschool.notes.notes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NoteRequest(@NotBlank String title, @NotBlank @Size(max = 10000) String content) {
}
