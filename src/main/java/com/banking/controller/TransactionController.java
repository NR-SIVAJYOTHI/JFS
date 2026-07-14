package com.banking.controller;

import com.banking.dto.ApiResponse;
import com.banking.dto.TransactionDTO;
import com.banking.dto.TransferRequest;
import com.banking.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<TransactionDTO>> transfer(
            Principal principal, @Valid @RequestBody TransferRequest request) {
        TransactionDTO result = transactionService.transferFunds(principal.getName(), request);
        return ResponseEntity.ok(ApiResponse.success("Transfer successful", result));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getHistory(Principal principal) {
        List<TransactionDTO> history = transactionService.getTransactionHistoryByUsername(principal.getName());
        return ResponseEntity.ok(ApiResponse.success(history));
    }
}
