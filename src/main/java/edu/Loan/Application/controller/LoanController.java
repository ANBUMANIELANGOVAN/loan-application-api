package edu.Loan.Application.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import edu.Loan.Application.dto.LoanRequestDTO;
import edu.Loan.Application.dto.LoanResponseDTO;
import edu.Loan.Application.dto.LoanStatusUpdateDTO;
import edu.Loan.Application.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {
	private final LoanService loanService;

	@PostMapping
	public ResponseEntity<LoanResponseDTO> createLoan(@Valid @RequestBody LoanRequestDTO dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(loanService.createLoan(dto));
	}

	@GetMapping
	public ResponseEntity<Page<LoanResponseDTO>> getAllLoans(@RequestParam(required = false) String status,
			@PageableDefault(size = 5, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
		return ResponseEntity.ok(loanService.getAllLoans(status, pageable));
	}

	@GetMapping("/{id}")
	public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long id) {
		return ResponseEntity.status(HttpStatus.OK).body(loanService.getLoanById(id));
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<LoanResponseDTO> updateLoanStatus(@PathVariable Long id,
			@Valid @RequestBody LoanStatusUpdateDTO dto) {
		return ResponseEntity.status(HttpStatus.OK).body(loanService.updateLoanStatus(id, dto));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteLoan(@PathVariable Long id) {
		loanService.deleteLoan(id);
		return ResponseEntity.noContent().build();
	}
}
