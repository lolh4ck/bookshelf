package kg.megalab.bookshelf.controller;

import jakarta.validation.Valid;
import kg.megalab.bookshelf.dto.LoanResponse;
import kg.megalab.bookshelf.dto.PageResponse;
import kg.megalab.bookshelf.dto.ReaderRequest;
import kg.megalab.bookshelf.dto.ReaderResponse;
import kg.megalab.bookshelf.service.LoanService;
import kg.megalab.bookshelf.service.ReaderService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/readers")
public class ReaderController {
    private final ReaderService readerService;
    private final LoanService loanService;

    public ReaderController(ReaderService readerService, LoanService loanService) {
        this.readerService = readerService;
        this.loanService = loanService;
    }

    @GetMapping
    public List<ReaderResponse> findAll() {
        return readerService.findAll();
    }

    @GetMapping("/{id}")
    public ReaderResponse findById(@PathVariable Long id) {
        return readerService.findById(id);
    }

    @PostMapping
    public ResponseEntity<ReaderResponse> create(@Valid @RequestBody ReaderRequest request) {
        ReaderResponse response = readerService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/readers/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    public ReaderResponse update(@PathVariable Long id, @Valid @RequestBody ReaderRequest request) {
        return readerService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        readerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/loans")
    public PageResponse<LoanResponse> findLoans(@PathVariable Long id,
                                                @PageableDefault(size = 20, sort = "issuedAt",
                                                direction = Sort.Direction.DESC)Pageable pageable) {
        return loanService.findByReader(id, pageable);
    }
}
