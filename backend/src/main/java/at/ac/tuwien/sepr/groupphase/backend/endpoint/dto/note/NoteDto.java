package at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.note;

import jakarta.validation.constraints.Size;

public record NoteDto(
    Long id,

    @Size(max = 10_000, message = "The length of the note cannot exceed 10.000 characters")
    String content
) {
}