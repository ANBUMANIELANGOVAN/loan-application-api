package edu.Loan.Application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@NoArgsConstructor
@AllArgsConstructor
@Data

public class LoanRequestDTO {
	@NotBlank
	private String applicantName;
	@NotNull
	@Positive
	private Double loanAmount;
	@NotNull
	@Positive
	private  Double monthlyIncome;
}
