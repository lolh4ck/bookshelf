package kg.megalab.bookshelf.repository;

import kg.megalab.bookshelf.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    boolean existsByReaderId(Long readerId);
    List<Loan> findByReaderIdOrderByIssuedAtDesc(Long readerId);
}
