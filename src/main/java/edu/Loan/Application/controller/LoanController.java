package edu.Loan.Application.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.Loan.Application.dto.LoanRequestDTO;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/loans")
public class LoanController {
	
	@PostMapping
	public ResponseEntity<String> createLoan(@Valid @RequestBody LoanRequestDTO dto ) {
		
		return ResponseEntity.status(HttpStatus.CREATED).body("ok");
	}
}
