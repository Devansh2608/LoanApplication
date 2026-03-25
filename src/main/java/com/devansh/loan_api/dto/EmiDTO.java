package com.devansh.loan_api.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmiDTO {
    private String month;
    private int emiAmount;
    private Boolean paidStatus;
    private Boolean dueStatus;
}