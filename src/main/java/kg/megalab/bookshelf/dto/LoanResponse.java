package kg.megalab.bookshelf.dto;

import java.time.LocalDate;

public record LoanResponse(
        Long id,
        Long bookId,
        String bookTitle,
        Long readerId,
        String readerName,
        LocalDate issuedAt,
        LocalDate dueDate,
        LocalDate returnedAt) {
}
