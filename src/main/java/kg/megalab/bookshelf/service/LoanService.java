package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.LoanCreateRequest;
import kg.megalab.bookshelf.dto.LoanResponse;
import kg.megalab.bookshelf.dto.PageResponse;
import kg.megalab.bookshelf.entity.Book;
import kg.megalab.bookshelf.entity.Loan;
import kg.megalab.bookshelf.entity.Reader;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.InvalidRequestException;
import kg.megalab.bookshelf.exception.NotFoundException;
import kg.megalab.bookshelf.mapper.LoanMapper;
import kg.megalab.bookshelf.repository.BookRepository;
import kg.megalab.bookshelf.repository.LoanRepository;
import kg.megalab.bookshelf.repository.ReaderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class LoanService {
    private static final int LOAN_DAYS = 14;
    private static final Set<String> SORTABLE = Set.of("issuedAt", "dueDate", "returnedAt");

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final LoanMapper loanMapper;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository, ReaderRepository readerRepository, LoanMapper loanMapper) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.readerRepository = readerRepository;
        this.loanMapper = loanMapper;
    }

    @Transactional
    public LoanResponse issue(LoanCreateRequest request) {
        Book book = bookRepository.findById(request.bookId()).orElseThrow(() -> new NotFoundException("Книга", request.bookId()));

        Reader reader = readerRepository.findById(request.readerId()).orElseThrow(() -> new NotFoundException("Читатель", request.readerId()));
        book.issueCopy();

        Loan loan = new Loan(book, reader, LocalDate.now(), LocalDate.now().plusDays(LOAN_DAYS));
        return loanMapper.toResponse(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId).orElseThrow(() -> new NotFoundException("Выдача", loanId));

        if (loan.getReturnedAt() != null) {
            throw new BusinessRuleException("Книга по этой выдаче уже возвращена!");
        }
        loan.markReturned(LocalDate.now());
        loan.getBook().returnCopy();

        return loanMapper.toResponse(loan);
    }

    public PageResponse<LoanResponse> findByReader(Long readerId, Pageable pageable) {
        if (!readerRepository.existsById(readerId)) {
            throw new NotFoundException("Читатель", readerId);
        }
        validateSort(pageable);

        Pageable sortedPageable = PageRequest.of(pageable.getPageNumber(),
                pageable.getPageSize(), pageable.getSort().and(Sort.by("id")));

        Page<LoanResponse> page = loanRepository.findByReaderId(readerId, sortedPageable).map(loanMapper::toResponse);

        return PageResponse.from(page);
    }

    private void validateSort(Pageable pageable) {
        for(Sort.Order order : pageable.getSort()) {
            if(!SORTABLE.contains(order.getProperty())) {
                throw new InvalidRequestException("Сортировка по полю " + order.getProperty() + " не поддерживается!");
            }
        }
    }
}
