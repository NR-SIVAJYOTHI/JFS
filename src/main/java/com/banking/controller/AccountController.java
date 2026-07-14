package com.banking.controller;

import com.banking.dto.AccountDTO;
import com.banking.dto.ApiResponse;
import com.banking.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/my-accounts")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> getMyAccounts(Principal principal) {
        List<AccountDTO> accounts = accountService.getAccountsByUsername(principal.getName());
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AccountDTO>> getAccountById(@PathVariable Long id) {
        AccountDTO account = accountService.getAccountById(id);
        return ResponseEntity.ok(ApiResponse.success(account));
    }
}
