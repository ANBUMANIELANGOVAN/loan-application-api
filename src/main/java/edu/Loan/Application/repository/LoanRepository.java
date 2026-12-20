package edu.Loan.Application.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.Loan.Application.entity.Loan;

public interface LoanRepository extends JpaRepository<Loan, Long> {

}
