package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.AuthorRequest;
import kg.megalab.bookshelf.dto.AuthorResponse;
import kg.megalab.bookshelf.entity.Author;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.NotFoundException;
import kg.megalab.bookshelf.mapper.AuthorMapper;
import kg.megalab.bookshelf.repository.AuthorRepository;
import kg.megalab.bookshelf.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuthorService {
    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;
    private final BookRepository bookRepository;

    public AuthorService(AuthorRepository authorRepository, AuthorMapper authorMapper, BookRepository bookRepository) {
        this.authorRepository = authorRepository;
        this.authorMapper = authorMapper;
        this.bookRepository = bookRepository;
    }

    public List<AuthorResponse> findAll() {
        return authorRepository.findAll().stream().map(authorMapper::toResponse).toList();
    }

    public AuthorResponse findById(Long id) {
        return authorMapper.toResponse(findAuthor(id));
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        Author author = authorMapper.toEntity(request);
        return authorMapper.toResponse(authorRepository.save(author));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = findAuthor(id);
        author.setFullName(request.fullName());
        author.setBirthYear(request.birthYear());

        return authorMapper.toResponse(author);
    }

    @Transactional
    public void delete(Long id) {
        Author author = findAuthor(id);

        if(bookRepository.existsByAuthorsId(id)){
            throw new BusinessRuleException("У автора есть книги, удалить его нельзя!");
        }
        authorRepository.delete(author);
    }

    private Author findAuthor(Long id) {
        return authorRepository.findById(id).orElseThrow(() -> new NotFoundException("Автор", id));
    }
}
