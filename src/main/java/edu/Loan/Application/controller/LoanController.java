package edu.Loan.Application.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.Loan.Application.dto.LoanRequestDTO;
import edu.Loan.Application.dto.LoanResponseDTO;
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
	public ResponseEntity<List<LoanResponseDTO>> getAllLoans() {
		return ResponseEntity.status(HttpStatus.OK).body(loanService.getAllLoans());
	}

	@GetMapping("/{id}")
	public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long id) {
		return ResponseEntity.status(HttpStatus.OK).body(loanService.getLoanById(id));
	}
}
