package edu.Loan.Application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class LoanResponseDTO {

//	Carries id, applicantName, loanAmount, and status.
	
	private Long id;
	private String applicantName;
	private Double loanAmount;
	private String status;
}
