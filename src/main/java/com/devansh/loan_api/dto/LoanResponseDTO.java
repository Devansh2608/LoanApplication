package com.devansh.loan_api.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoanResponseDTO {
    private String loanAccountNumber;
    private String dueDate;
    private int emiAmount;
}