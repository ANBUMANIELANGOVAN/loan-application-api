package edu.Loan.Application.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import edu.Loan.Application.dto.LoanRequestDTO;
import edu.Loan.Application.dto.LoanResponseDTO;
import edu.Loan.Application.dto.LoanStatusUpdateDTO;
import edu.Loan.Application.entity.Loan;
import edu.Loan.Application.exception.LoanNotFoundException;
import edu.Loan.Application.repository.LoanRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoanService {
	private final LoanRepository loanRepository;

	public LoanResponseDTO createLoan(LoanRequestDTO dto) {

		Loan loan = Loan.builder().applicantName(dto.getApplicantName()).monthlyIncome(dto.getMonthlyIncome())
				.loanAmount(dto.getLoanAmount())
				.status((dto.getLoanAmount() <= dto.getMonthlyIncome() * 5) ? "APPROVED" : "PENDING").build();
		Loan saved = loanRepository.save(loan);
		return mapToResponse(saved);
	}

	public List<LoanResponseDTO> getAllLoans() {
		List<Loan> all = loanRepository.findAll();
		List<LoanResponseDTO> allResponse = new ArrayList<>();
		for (Loan loan : all) {
			allResponse.add(mapToResponse(loan));
		}
		return allResponse;
	}

	public LoanResponseDTO getLoanById(Long id) {

		return mapToResponse(getOrThrow(id));
	}

	public LoanResponseDTO updateLoanStatus(Long id, LoanStatusUpdateDTO dto) {
		Loan loan = getOrThrow(id);
		loan.setStatus(dto.getStatus());
		Loan updated = loanRepository.save(loan);
		return mapToResponse(updated);
	}

	public void deleteLoan(Long id) {
		loanRepository.delete(getOrThrow(id));
	}

	private LoanResponseDTO mapToResponse(Loan loan) {
		LoanResponseDTO response = LoanResponseDTO.builder().id(loan.getId()).applicantName(loan.getApplicantName())
				.loanAmount(loan.getLoanAmount()).status(loan.getStatus()).build();
		return response;
	}

	private Loan getOrThrow(Long id) {
		return loanRepository.findById(id)
				.orElseThrow(() -> new LoanNotFoundException("Loan not found with id: " + id));
	}

}
