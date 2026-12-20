package edu.Loan.Application.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

//LoanApplication (edu.Loan.Application.entity)
//
//@Entity mapped to table loan_applications.
//
//Fields: id (Long, auto-increment primary key), applicantName (String), loanAmount (Double), 
//monthlyIncome (Double), status (String).
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Loan {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long id;
	private String applicantName;
	private Double loanAmount;
	private Double monthlyIncome;
	private String status;
	
	
}
