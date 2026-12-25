package kg.megalab.bookshelf.dto;

import java.util.List;

public record BookResponse(
        Long id,
        String title,
        String isbn,
        Integer publishedYear,
        int totalCopies,
        int availableCopies,
        List<String> authors,
        List<String> genres) {
}
