package edu.Loan.Application.service;

import static org.mockito.ArgumentMatchers.anyString;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import edu.Loan.Application.dto.LoanRequestDTO;

import edu.Loan.Application.dto.LoanResponseDTO;
import edu.Loan.Application.entity.Loan;
import edu.Loan.Application.exception.LoanNotFoundException;
import edu.Loan.Application.repository.LoanRepository;
import static org.mockito.Mockito.never;

import java.util.List;

import edu.Loan.Application.dto.LoanStatusUpdateDTO;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

	@Mock
	private LoanRepository loanRepository;

	@InjectMocks
	private LoanService loanService;

	@Test
	void getLoanById_shouldReturnLoanResponse_whenLoanExists() {
		// 1. ARRANGE
		Loan loan = new Loan();
		loan.setId(1L);
		loan.setApplicantName("Anbu");
		loan.setLoanAmount(100000.0);
		loan.setMonthlyIncome(50000.0);
		loan.setStatus("APPROVED");

		when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));

		// 2. ACT
		LoanResponseDTO response = loanService.getLoanById(1L);

		// 3. ASSERT & VERIFY
		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Anbu", response.getApplicantName());
		assertEquals(100000.0, response.getLoanAmount());
		assertEquals("APPROVED", response.getStatus());

		verify(loanRepository, times(1)).findById(1L);
	}

	@Test
	void getLoanById_shouldThrowLoanNotFoundException_whenLoanDoesNotExist() {
		// 1. ARRANGE
		when(loanRepository.findById(99L)).thenReturn(Optional.empty());

		// 2. ACT & ASSERT
		LoanNotFoundException exception = assertThrows(LoanNotFoundException.class, () -> loanService.getLoanById(99L));

		assertTrue(exception.getMessage().contains("99"));

		// 3. VERIFY
		verify(loanRepository, times(1)).findById(99L);
	}

	@Test
	void createLoan_shouldApprove_whenAmountWithinFiveTimesIncome() {
		// 1. ARRANGE: 50,000 * 5 = 250,000 (exact 5x boundary -> should be APPROVED)
		LoanRequestDTO request = new LoanRequestDTO();
		request.setApplicantName("Anbu");
		request.setMonthlyIncome(50000.0);
		request.setLoanAmount(250000.0);

		// Fake MySQL: take the Loan your service built, give it ID 1L, and return it
		when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
			Loan loanToSave = invocation.getArgument(0);
			loanToSave.setId(1L);
			return loanToSave;
		});

		// 2. ACT
		LoanResponseDTO response = loanService.createLoan(request);

		// 3. ASSERT & VERIFY
		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Anbu", response.getApplicantName());
		assertEquals(250000.0, response.getLoanAmount());
		assertEquals("APPROVED", response.getStatus());

		verify(loanRepository, times(1)).save(any(Loan.class));
	}

	@Test
	void createLoan_shouldSetPending_whenAmountExceedsFiveTimesIncome() {
		// 1. ARRANGE: 250,001 > 250,000 (exceeds 5x income -> should be PENDING)
		LoanRequestDTO request = new LoanRequestDTO();
		request.setApplicantName("Anbu");
		request.setMonthlyIncome(50000.0);
		request.setLoanAmount(250001.0);

		// Fake MySQL: take the Loan your service built, give it ID 1L, and return it
		when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
			Loan loanToSave = invocation.getArgument(0);
			loanToSave.setId(1L);
			return loanToSave;
		});

		// 2. ACT
		LoanResponseDTO response = loanService.createLoan(request);

		// 3. ASSERT & VERIFY
		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("Anbu", response.getApplicantName());
		assertEquals(250001.0, response.getLoanAmount());
		assertEquals("PENDING", response.getStatus());

		verify(loanRepository, times(1)).save(any(Loan.class));
	}

	@Test
	void getAllLoans_shouldReturnPaginatedLoans_whenStatusIsNull() {
		// 1. ARRANGE
		Loan loan1 = new Loan();
		loan1.setId(1L);
		loan1.setApplicantName("Anbu");
		loan1.setLoanAmount(100000.0);
		loan1.setMonthlyIncome(50000.0);
		loan1.setStatus("APPROVED");

		Loan loan2 = new Loan();
		loan2.setId(2L);
		loan2.setApplicantName("Karthik");
		loan2.setLoanAmount(300000.0);
		loan2.setMonthlyIncome(40000.0);
		loan2.setStatus("PENDING");

		Pageable pageable = PageRequest.of(0, 5);
		Page<Loan> loanPage = new PageImpl<>(List.of(loan1, loan2), pageable, 2);

		when(loanRepository.findAll(pageable)).thenReturn(loanPage);

		// 2. ACT
		Page<LoanResponseDTO> responses = loanService.getAllLoans(null, pageable);

		// 3. ASSERT & VERIFY
		assertEquals(2, responses.getTotalElements());
		assertEquals(2, responses.getContent().size());
		assertEquals("Anbu", responses.getContent().get(0).getApplicantName());
		assertEquals("PENDING", responses.getContent().get(1).getStatus());

		verify(loanRepository, times(1)).findAll(pageable);
		verify(loanRepository, never()).findByStatusIgnoreCase(anyString(), any(Pageable.class));
	}

	@Test
	void getAllLoans_shouldReturnFilteredPaginatedLoans_whenStatusIsProvided() {
		// 1. ARRANGE
		Loan loan1 = new Loan();
		loan1.setId(1L);
		loan1.setApplicantName("Anbu");
		loan1.setLoanAmount(100000.0);
		loan1.setMonthlyIncome(50000.0);
		loan1.setStatus("APPROVED");

		Pageable pageable = PageRequest.of(0, 5);
		Page<Loan> loanPage = new PageImpl<>(List.of(loan1), pageable, 1);

		// Passing " approved " below also proves LoanService trims whitespace!
		when(loanRepository.findByStatusIgnoreCase("approved", pageable)).thenReturn(loanPage);

		// 2. ACT
		Page<LoanResponseDTO> responses = loanService.getAllLoans("  approved  ", pageable);

		// 3. ASSERT & VERIFY
		assertEquals(1, responses.getTotalElements());
		assertEquals(1, responses.getContent().size());
		assertEquals("APPROVED", responses.getContent().get(0).getStatus());

		verify(loanRepository, times(1)).findByStatusIgnoreCase("approved", pageable);
		verify(loanRepository, never()).findAll(any(Pageable.class));
	}

	@Test
	void updateLoanStatus_shouldUpdateAndReturnLoanResponse_whenLoanExists() {
		// 1. ARRANGE
		Loan existingLoan = new Loan();
		existingLoan.setId(1L);
		existingLoan.setApplicantName("Anbu");
		existingLoan.setLoanAmount(300000.0);
		existingLoan.setMonthlyIncome(50000.0);
		existingLoan.setStatus("PENDING");

		LoanStatusUpdateDTO updateDTO = new LoanStatusUpdateDTO();
		updateDTO.setStatus("APPROVED");

		when(loanRepository.findById(1L)).thenReturn(Optional.of(existingLoan));
		when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

		// 2. ACT
		LoanResponseDTO response = loanService.updateLoanStatus(1L, updateDTO);

		// 3. ASSERT & VERIFY
		assertNotNull(response);
		assertEquals(1L, response.getId());
		assertEquals("APPROVED", response.getStatus());

		verify(loanRepository, times(1)).findById(1L);
		verify(loanRepository, times(1)).save(existingLoan);
	}

	@Test
	void updateLoanStatus_shouldThrowLoanNotFoundException_whenLoanDoesNotExist() {
		// 1. ARRANGE
		LoanStatusUpdateDTO updateDTO = new LoanStatusUpdateDTO();
		updateDTO.setStatus("APPROVED");

		when(loanRepository.findById(99L)).thenReturn(Optional.empty());

		// 2. ACT & ASSERT
		LoanNotFoundException exception = assertThrows(LoanNotFoundException.class,
				() -> loanService.updateLoanStatus(99L, updateDTO));

		assertTrue(exception.getMessage().contains("99"));

		// 3. VERIFY
		verify(loanRepository, times(1)).findById(99L);
		verify(loanRepository, never()).save(any(Loan.class));
	}

	@Test
	void deleteLoan_shouldDeleteLoan_whenLoanExists() {
		// 1. ARRANGE
		Loan existingLoan = new Loan();
		existingLoan.setId(1L);
		existingLoan.setApplicantName("Anbu");
		existingLoan.setLoanAmount(100000.0);
		existingLoan.setMonthlyIncome(50000.0);
		existingLoan.setStatus("APPROVED");

		when(loanRepository.findById(1L)).thenReturn(Optional.of(existingLoan));

		// 2. ACT
		loanService.deleteLoan(1L);

		// 3. VERIFY (since deleteLoan returns void, verify IS our assertion)
		verify(loanRepository, times(1)).findById(1L);
		verify(loanRepository, times(1)).delete(existingLoan);
	}

	@Test
	void deleteLoan_shouldThrowLoanNotFoundException_whenLoanDoesNotExist() {
		// 1. ARRANGE
		when(loanRepository.findById(99L)).thenReturn(Optional.empty());

		// 2. ACT & ASSERT
		LoanNotFoundException exception = assertThrows(LoanNotFoundException.class, () -> loanService.deleteLoan(99L));

		assertTrue(exception.getMessage().contains("99"));

		// 3. VERIFY
		verify(loanRepository, times(1)).findById(99L);
		verify(loanRepository, never()).delete(any(Loan.class));
	}
}