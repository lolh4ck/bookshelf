package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    boolean existsByReaderId(Long readerId);
    Page<Loan> findByReaderId(Long readerId, Pageable pageable);
}
