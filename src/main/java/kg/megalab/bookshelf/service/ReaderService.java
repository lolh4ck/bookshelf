package kg.megalab.bookshelf.service;

import kg.megalab.bookshelf.dto.ReaderRequest;
import kg.megalab.bookshelf.dto.ReaderResponse;
import kg.megalab.bookshelf.entity.Reader;
import kg.megalab.bookshelf.exception.BusinessRuleException;
import kg.megalab.bookshelf.exception.NotFoundException;
import kg.megalab.bookshelf.mapper.ReaderMapper;
import kg.megalab.bookshelf.repository.LoanRepository;
import kg.megalab.bookshelf.repository.ReaderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReaderService {
    private final ReaderRepository readerRepository;
    private final LoanRepository loanRepository;
    private final ReaderMapper readerMapper;

    public ReaderService(ReaderRepository readerRepository, LoanRepository loanRepository, ReaderMapper readerMapper) {
        this.readerRepository = readerRepository;
        this.loanRepository = loanRepository;
        this.readerMapper = readerMapper;
    }

    public List<ReaderResponse> findAll() {
        return readerRepository.findAll().stream().map(readerMapper::toResponse).toList();
    }

    public ReaderResponse findById(Long id) {
        return readerMapper.toResponse(findReader(id));
    }

    @Transactional
    public ReaderResponse create(ReaderRequest request) {
        if (readerRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("Читатель с email " + request.email() + " уже существует!");
        }
        Reader reader = readerMapper.toEntity(request);
        return readerMapper.toResponse(readerRepository.save(reader));
    }

    @Transactional
    public ReaderResponse update(Long id, ReaderRequest request) {
        Reader reader = findReader(id);

        if (!reader.getEmail().equals(request.email()) && readerRepository.existsByEmail(request.email())) {
            throw new BusinessRuleException("Читатель с email " + request.email() + " уже существует!");
        }
        reader.setFullName(request.fullName());
        reader.setEmail(request.email());
        reader.setPhone(request.phone());

        return readerMapper.toResponse(reader);
    }

    @Transactional
    public void delete(Long id) {
        Reader reader = findReader(id);

        if (loanRepository.existsByReaderId(id)) {
            throw new BusinessRuleException("У читателя есть история выдач, удалить его нельзя!");
        }
        readerRepository.delete(reader);
    }

    private Reader findReader(Long id) {
        return readerRepository.findById(id).orElseThrow(() -> new NotFoundException("Читатель", id));
    }
}
