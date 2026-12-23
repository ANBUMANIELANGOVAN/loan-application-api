package edu.Loan.Application.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import edu.Loan.Application.dto.LoanRequestDTO;
import edu.Loan.Application.dto.LoanResponseDTO;
import edu.Loan.Application.exception.LoanNotFoundException;
import edu.Loan.Application.service.LoanService;

@WebMvcTest(LoanController.class)
class LoanControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private LoanService loanService;

	@Test
	void createLoan_shouldReturnCreatedLoan_whenRequestIsValid() throws Exception {
		LoanResponseDTO response = LoanResponseDTO.builder()
				.id(1L)
				.applicantName("Anbu")
				.loanAmount(200000.0)
				.status("APPROVED")
				.build();

		when(loanService.createLoan(any(LoanRequestDTO.class))).thenReturn(response);

		String validJson = """
				{
				  "applicantName": "Anbu",
				  "monthlyIncome": 50000.0,
				  "loanAmount": 200000.0
				}
				""";

		// Note: if your LoanController.createLoan returns ResponseEntity.ok(...), change isCreated() to isOk()
		mockMvc.perform(post("/api/loans")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validJson))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.applicantName").value("Anbu"))
				.andExpect(jsonPath("$.status").value("APPROVED"));

		verify(loanService, times(1)).createLoan(any(LoanRequestDTO.class));
	}

	@Test
	void createLoan_shouldReturn400_whenRequestFailsValidation() throws Exception {
		String invalidJson = """
				{
				  "applicantName": "",
				  "monthlyIncome": -1000.0,
				  "loanAmount": 0.0
				}
				""";

		mockMvc.perform(post("/api/loans")
						.contentType(MediaType.APPLICATION_JSON)
						.content(invalidJson))
				.andExpect(status().isBadRequest());

		// Validation must reject the request BEFORE LoanService is ever called
		verify(loanService, never()).createLoan(any(LoanRequestDTO.class));
	}

	@Test
	void getLoanById_shouldReturn200_whenLoanExists() throws Exception {
		LoanResponseDTO response = LoanResponseDTO.builder()
				.id(2L)
				.applicantName("Divya")
				.loanAmount(200000.0)
				.status("APPROVED")
				.build();

		when(loanService.getLoanById(2L)).thenReturn(response);

		mockMvc.perform(get("/api/loans/2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(2))
				.andExpect(jsonPath("$.applicantName").value("Divya"))
				.andExpect(jsonPath("$.status").value("APPROVED"));
	}

	@Test
	void getLoanById_shouldReturn404_whenLoanDoesNotExist() throws Exception {
		when(loanService.getLoanById(99L))
				.thenThrow(new LoanNotFoundException("Loan not found with id: 99"));

		mockMvc.perform(get("/api/loans/99"))
				.andExpect(status().isNotFound());
	}

	@Test
	void getAllLoans_shouldReturn200WithPaginatedContent() throws Exception {
		LoanResponseDTO dto = LoanResponseDTO.builder()
				.id(2L)
				.applicantName("Divya")
				.loanAmount(200000.0)
				.status("APPROVED")
				.build();

		Page<LoanResponseDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 2), 1);

		when(loanService.getAllLoans(eq("approved"), any(Pageable.class))).thenReturn(page);

		mockMvc.perform(get("/api/loans")
						.param("status", "approved")
						.param("page", "0")
						.param("size", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].applicantName").value("Divya"))
				.andExpect(jsonPath("$.totalElements").value(1));

		verify(loanService, times(1)).getAllLoans(eq("approved"), any(Pageable.class));
	}
}