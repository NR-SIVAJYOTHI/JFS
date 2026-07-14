package com.banking.controller;

import com.banking.dto.ApiResponse;
import com.banking.dto.BeneficiaryDTO;
import com.banking.service.BeneficiaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BeneficiaryDTO>>> getBeneficiaries(Principal principal) {
        List<BeneficiaryDTO> list = beneficiaryService.getBeneficiariesByUsername(principal.getName());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BeneficiaryDTO>> addBeneficiary(
            Principal principal, @RequestBody BeneficiaryDTO dto) {
        BeneficiaryDTO added = beneficiaryService.addBeneficiary(principal.getName(), dto);
        return ResponseEntity.ok(ApiResponse.success("Beneficiary added successfully", added));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBeneficiary(
            Principal principal, @PathVariable Long id) {
        beneficiaryService.deleteBeneficiary(principal.getName(), id);
        return ResponseEntity.ok(ApiResponse.success("Beneficiary deleted", null));
    }
}
