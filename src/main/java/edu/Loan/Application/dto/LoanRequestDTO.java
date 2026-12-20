package edu.Loan.Application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class LoanRequestDTO {
	@NotBlank
	private String applicantName;
	@NotNull
	@Positive(message = "Loan amount must be greater than 0")
	private Double loanAmount;
	@NotNull
	@Positive(message = "monthlyIncome must be greater than 0")
	private Double monthlyIncome;
}
