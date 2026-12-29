package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.BookCreateRequest;
import kg.megalab.bookshelf.dto.BookFilter;
import kg.megalab.bookshelf.dto.BookResponse;
import kg.megalab.bookshelf.dto.PageResponse;
import kg.megalab.bookshelf.entity.Author;
import kg.megalab.bookshelf.entity.Book;
import kg.megalab.bookshelf.entity.Genre;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.InvalidRequestException;
import kg.megalab.bookshelf.exception.NotFoundException;
import kg.megalab.bookshelf.mapper.BookMapper;
import kg.megalab.bookshelf.repository.AuthorRepository;
import kg.megalab.bookshelf.repository.BookRepository;
import kg.megalab.bookshelf.repository.GenreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class BookService {
    private static final Set<String> SORTABLE = Set.of("title", "publishedYear", "availableCopies");
    
    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public BookService(BookRepository bookRepository, BookMapper bookMapper,
                       AuthorRepository authorRepository, GenreRepository genreRepository) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }

    public PageResponse<BookResponse> findAll(BookFilter f, Pageable pageable) {
        validateSort(pageable);

        if (f.yearFrom() != null && f.yearTo() != null && f.yearFrom() > f.yearTo()) {
            throw new InvalidRequestException("yearFrom не может быть больше yearTo");
        }

        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(),
                pageable.getPageSize(), pageable.getSort().and(Sort.by("id")));

        Page<BookResponse> page = bookRepository.search(f.authorId(), f.genreId(),
                        f.yearFrom(), f.yearTo(), Boolean.TRUE.equals(f.onlyAvailable()), sortedPageable).map(bookMapper::toResponse);

        return PageResponse.from(page);
    }

    private void validateSort(Pageable pageable) {
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE.contains(order.getProperty())) {
                throw new InvalidRequestException("Сортировка по полю " + order.getProperty() + " не поддерживается");
            }
        }
    }

    public BookResponse findById(Long id) {
        Book book = bookRepository.findWithDetailsById(id).orElseThrow(() -> new NotFoundException("Книга", id));

        return bookMapper.toResponse(book);
    }

    @Transactional
    public BookResponse create(BookCreateRequest request) {
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new BusinessRuleException("Книга с ISBN " + request.isbn() + " уже есть в каталоге");
        }
        Book book = bookMapper.toEntity(request);
        findAuthors(request.authorIds()).forEach(book::addAuthor);
        book.replaceGenres(findGenres(request.genreIds()));

        return bookMapper.toResponse(bookRepository.save(book));
    }

    private List<Author> findAuthors(Set<Long> ids) {
        List<Author> authors = authorRepository.findAllById(ids);

        for (Long id : ids) {
            if (authors.stream().noneMatch(author -> author.getId().equals(id))) {
                throw new NotFoundException("Автор", id);
            }
        }
        return authors;
    }

    private List<Genre> findGenres(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<Genre> genres = genreRepository.findAllById(ids);
        for (Long id : ids) {
            if (genres.stream().noneMatch(genre -> genre.getId().equals(id))) {
                throw new NotFoundException("Жанр", id);
            }
        }
        return genres;
    }

    @Transactional
    public BookResponse update(Long id, BookCreateRequest request) {
        Book book = findBook(id);

        if (!book.getIsbn().equals(request.isbn()) && bookRepository.existsByIsbn(request.isbn())) {
            throw new BusinessRuleException("Книга с ISBN " + request.isbn() + " уже есть в каталоге");
        }
        book.setTitle(request.title());
        book.setIsbn(request.isbn());
        book.setPublishedYear(request.publishedYear());
        book.changeTotalCopies(request.totalCopies());
        book.replaceAuthors(findAuthors(request.authorIds()));
        book.replaceGenres(findGenres(request.genreIds()));

        return bookMapper.toResponse(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = findBook(id);
        bookRepository.delete(book);
    }

    private Book findBook(Long id) {
        return bookRepository.findById(id).orElseThrow(() -> new NotFoundException("Книга", id));
    }
}
