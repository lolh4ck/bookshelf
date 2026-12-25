package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.GenreRequest;
import kg.megalab.bookshelf.dto.GenreResponse;
import kg.megalab.bookshelf.entity.Genre;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.NotFoundException;
import kg.megalab.bookshelf.mapper.GenreMapper;
import kg.megalab.bookshelf.repository.BookRepository;
import kg.megalab.bookshelf.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GenreService {
    private final GenreRepository genreRepository;
    private final GenreMapper genreMapper;
    private final BookRepository bookRepository;

    public GenreService(GenreRepository genreRepository, GenreMapper genreMapper, BookRepository bookRepository) {
        this.genreRepository = genreRepository;
        this.genreMapper = genreMapper;
        this.bookRepository = bookRepository;
    }

    public List<GenreResponse> findAll() {
        return genreRepository.findAll().stream().map(genreMapper::toResponse).toList();
    }

    public GenreResponse findById(Long id) {
        return genreMapper.toResponse(findGenre(id));
    }

    @Transactional
    public GenreResponse create(GenreRequest request) {
        if (genreRepository.existsByName(request.name())) {
            throw new BusinessRuleException("Жанр с названием " + request.name() + " уже существует!");
        }
        Genre genre = genreMapper.toEntity(request);
        return genreMapper.toResponse(genreRepository.save(genre));
    }

    @Transactional
    public GenreResponse update(Long id, GenreRequest request) {
        Genre genre = findGenre(id);

        if (!genre.getName().equals(request.name()) && genreRepository.existsByName(request.name())) {
            throw new BusinessRuleException("Жанр с названием " + request.name() + " уже существует!");
        }
        genre.setName(request.name());
        return genreMapper.toResponse(genre);
    }

    @Transactional
    public void delete(Long id) {
        Genre genre = findGenre(id);

        if(bookRepository.existsByGenresId(id)){
            throw new BusinessRuleException("У жанра есть книги, удалить нельзя!");
        }
        genreRepository.delete(genre);
    }

    private Genre findGenre(Long id) {
        return genreRepository.findById(id).orElseThrow(() -> new NotFoundException("Жанр", id));
    }
}
