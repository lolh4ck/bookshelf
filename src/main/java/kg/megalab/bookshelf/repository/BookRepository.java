package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByIsbn(String isbn);
    boolean existsByAuthorsId(Long authorId);
    boolean existsByGenresId(Long genreId);

    @EntityGraph(attributePaths = {"authors", "genres"})
    List<Book> findAllBy();

    @EntityGraph(attributePaths = {"authors", "genres"})
    Optional<Book> findWithDetailsById(Long id);
}
