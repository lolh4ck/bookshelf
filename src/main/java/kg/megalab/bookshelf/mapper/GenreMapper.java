package kg.megalab.bookshelf.mapper;

import kg.megalab.bookshelf.dto.GenreRequest;
import kg.megalab.bookshelf.dto.GenreResponse;
import kg.megalab.bookshelf.entity.Genre;
import org.springframework.stereotype.Component;

@Component
public class GenreMapper {
    public Genre toEntity(GenreRequest request) {
        return new Genre(request.name());
    }

    public GenreResponse toResponse(Genre genre) {
        return new GenreResponse(genre.getId(), genre.getName());
    }
}
