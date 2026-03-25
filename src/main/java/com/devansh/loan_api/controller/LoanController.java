package com.devansh.loan_api.controller;

import com.devansh.loan_api.dto.LoanResponseDTO;
import com.devansh.loan_api.service.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/loan")
public class LoanController {

    @Autowired
    private LoanService service;

    @GetMapping("/{loanId}")
    public ResponseEntity<LoanResponseDTO> getLoan(@PathVariable String loanId) {
        return ResponseEntity.ok(service.getLoanDetails(loanId));
    }
}