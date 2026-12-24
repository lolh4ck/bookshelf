package kg.megalab.bookshelf.mapper;

import kg.megalab.bookshelf.dto.ReaderRequest;
import kg.megalab.bookshelf.dto.ReaderResponse;
import kg.megalab.bookshelf.entity.Reader;
import org.springframework.stereotype.Component;

@Component
public class ReaderMapper {
    public Reader toEntity(ReaderRequest request) {
        return new Reader(
                request.fullName(),
                request.email(),
                request.phone());
    }

    public ReaderResponse toResponse(Reader reader) {
        return new ReaderResponse(
                reader.getId(),
                reader.getFullName(),
                reader.getEmail(),
                reader.getPhone());
    }
}
