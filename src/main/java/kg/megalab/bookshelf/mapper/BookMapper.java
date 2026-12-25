package kg.megalab.bookshelf.mapper;

import kg.megalab.bookshelf.dto.BookCreateRequest;
import kg.megalab.bookshelf.dto.BookResponse;
import kg.megalab.bookshelf.entity.Author;
import kg.megalab.bookshelf.entity.Book;
import kg.megalab.bookshelf.entity.Genre;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {
    public Book toEntity(BookCreateRequest request) {
        return new Book(
                request.title(),
                request.isbn(),
                request.publishedYear(),
                request.totalCopies());
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.getPublishedYear(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getAuthors().stream().map(Author::getFullName).toList(),
                book.getGenres().stream().map(Genre::getName).toList());
    }
}
