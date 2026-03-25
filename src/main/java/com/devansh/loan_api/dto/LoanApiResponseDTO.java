package com.devansh.loan_api.dto;

import lombok.Data;
import java.util.List;

@Data
public class LoanApiResponseDTO {
    private String loanAccountNumber;
    private List<EmiDTO> emiDetails;
}