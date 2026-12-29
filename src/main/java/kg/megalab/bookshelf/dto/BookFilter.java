package kg.megalab.bookshelf.dto;

public record BookFilter(
        Long authorId,
        Long genreId,
        Integer yearFrom,
        Integer yearTo,
        Boolean onlyAvailable
) {
}
