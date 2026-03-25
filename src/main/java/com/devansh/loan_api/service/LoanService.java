package com.devansh.loan_api.service;

import com.devansh.loan_api.dto.*;
import com.devansh.loan_api.exception.ResourceNotFoundException;
import com.devansh.loan_api.model.Loan;
import com.devansh.loan_api.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class LoanService {

    @Autowired
    private LoanIntegrationService integrationService;

    @Autowired
    private LoanRepository repository;

    public LoanResponseDTO getLoanDetails(String loanId) {

        Optional<Loan> existingLoanOpt = repository.findByLoanAccountNumber(loanId);

        //  STEP 1: Check DB (TTL logic)
        if (existingLoanOpt.isPresent()) {
            Loan existingLoan = existingLoanOpt.get();

            if (existingLoan.getLastUpdated() != null &&
                    existingLoan.getLastUpdated().isAfter(LocalDateTime.now().minusMinutes(1))) {

                // 👉 Return cached data
                return mapToResponse(existingLoan);
            }
        }

        //  STEP 2: Call external API
        LoanApiResponseDTO apiResponse = integrationService.fetchLoanDetails(loanId);

        if (apiResponse == null || apiResponse.getEmiDetails() == null) {
            throw new ResourceNotFoundException("Loan not found");
        }

        //  STEP 3: Find due EMI (optional)
        Optional<EmiDTO> dueEmiOpt = apiResponse.getEmiDetails().stream()
                .filter(e -> Boolean.TRUE.equals(e.getDueStatus()))
                .findFirst();

        Loan loan;

        if (existingLoanOpt.isPresent()) {
            loan = existingLoanOpt.get();
        } else {
            loan = new Loan();
            loan.setLoanAccountNumber(apiResponse.getLoanAccountNumber());
        }

        //  STEP 4: Handle due / no due cases
        if (dueEmiOpt.isPresent()) {
            EmiDTO dueEmi = dueEmiOpt.get();

            // Update only if changed
            if (!safeEquals(loan.getDueDate(), dueEmi.getMonth()) ||
                    loan.getEmiAmount() != dueEmi.getEmiAmount()) {

                loan.setDueDate(dueEmi.getMonth());
                loan.setEmiAmount(dueEmi.getEmiAmount());
            }

        } else {
            // 🔥 No dues → clear DB state
            loan.setDueDate(null);
            loan.setEmiAmount(0);
        }

        //  STEP 5: Update timestamp
        loan.setLastUpdated(LocalDateTime.now());

        //  STEP 6: Save
        repository.save(loan);

        //  STEP 7: Return response
        return mapToResponse(loan);
    }

    // Safe string comparison
    private boolean safeEquals(String a, String b) {
        if (a == null) return b == null;
        return a.equals(b);
    }

    // Helper: Entity → DTO
    private LoanResponseDTO mapToResponse(Loan loan) {
        return LoanResponseDTO.builder()
                .loanAccountNumber(loan.getLoanAccountNumber())
                .dueDate(loan.getDueDate())
                .emiAmount(loan.getEmiAmount())
                .build();
    }
}