package edu.Loan.Application.repository;



import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import edu.Loan.Application.entity.Loan;

public interface LoanRepository extends JpaRepository<Loan, Long> {
	Page<Loan> findByStatusIgnoreCase(String status, Pageable pageable);
}
