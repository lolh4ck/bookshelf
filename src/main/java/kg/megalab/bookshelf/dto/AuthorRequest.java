package kg.megalab.bookshelf.dto;

import jakarta.validation.constraints.*;

public record AuthorRequest(
        @NotBlank @Size(max = 150) String fullName,
        Integer birthYear
) {
}
