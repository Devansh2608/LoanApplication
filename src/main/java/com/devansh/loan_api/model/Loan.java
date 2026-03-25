package com.devansh.loan_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String loanAccountNumber;

    private String dueDate;
    private int emiAmount;

    private LocalDateTime lastUpdated; // 🔥 NEW FIELD
}