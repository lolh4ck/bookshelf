package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Query("""
       select b from Book b
       where (:yearFrom is null or b.publishedYear >= :yearFrom)
         and (:yearTo is null or b.publishedYear <= :yearTo)
         and (:onlyAvailable = false or b.availableCopies > 0)
         and (:authorId is null or :authorId in
                (select a.id from Book b2 join b2.authors a where b2 = b))
         and (:genreId is null or :genreId in
                (select g.id from Book b2 join b2.genres g where b2 = b))
       """)
    Page<Book> search(@Param("authorId") Long authorId,
                      @Param("genreId") Long genreId,
                      @Param("yearFrom") Integer yearFrom,
                      @Param("yearTo") Integer yearTo,
                      @Param("onlyAvailable") boolean onlyAvailable,
                      Pageable pageable);
}
