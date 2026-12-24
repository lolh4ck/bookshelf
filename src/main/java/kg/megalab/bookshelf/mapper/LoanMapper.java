package kg.megalab.bookshelf.mapper;

import kg.megalab.bookshelf.dto.LoanResponse;
import kg.megalab.bookshelf.entity.Loan;
import org.springframework.stereotype.Component;

@Component
public class LoanMapper {
    public LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getReader().getId(),
                loan.getReader().getFullName(),
                loan.getIssuedAt(),
                loan.getDueDate(),
                loan.getReturnedAt());
    }
}
