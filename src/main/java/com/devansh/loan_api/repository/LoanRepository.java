package com.devansh.loan_api.repository;

import com.devansh.loan_api.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface LoanRepository extends JpaRepository<Loan, Long> {



    Optional<Loan> findByLoanAccountNumber(String loanAccountNumber);

}