package kg.megalab.bookshelf.controller;

import jakarta.validation.Valid;
import kg.megalab.bookshelf.dto.BookCreateRequest;
import kg.megalab.bookshelf.dto.BookFilter;
import kg.megalab.bookshelf.dto.BookResponse;
import kg.megalab.bookshelf.dto.PageResponse;
import kg.megalab.bookshelf.service.BookService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public PageResponse<BookResponse> findAll(BookFilter filter,
                                              @PageableDefault(size = 20, sort = "title") Pageable pageable) {
        return bookService.findAll(filter, pageable);
    }

    @GetMapping("/{id}")
    public BookResponse findById(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookCreateRequest request) {
        BookResponse response = bookService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/books/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public BookResponse update(@PathVariable Long id, @Valid @RequestBody BookCreateRequest request) {
        return bookService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
