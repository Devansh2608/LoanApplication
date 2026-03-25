package com.devansh.loan_api.service;

import com.devansh.loan_api.dto.LoanApiResponseDTO;
import com.devansh.loan_api.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class LoanIntegrationService {

    @Value("${external.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public LoanApiResponseDTO fetchLoanDetails(String loanId) {
        try {
            String url = apiUrl + loanId;
            return restTemplate.getForObject(url, LoanApiResponseDTO.class);

        } catch (HttpClientErrorException.NotFound ex) {
            //  External API returned 404
            throw new ResourceNotFoundException("Loan not found for id: " + loanId);

        } catch (HttpClientErrorException ex) {
            //  Other 4xx errors
            throw new RuntimeException("Client error while calling external API: " + ex.getStatusCode());

        } catch (Exception e) {
            //  Any other error (5xx, SSL, network etc.)
            e.printStackTrace();
            throw new RuntimeException("External API call failed");
        }
    }
}