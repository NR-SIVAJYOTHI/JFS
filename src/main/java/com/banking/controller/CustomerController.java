package com.banking.controller;

import com.banking.dto.ApiResponse;
import com.banking.dto.CustomerDTO;
import com.banking.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<CustomerDTO>> getProfile(Principal principal) {
        CustomerDTO dto = customerService.getCustomerByUsername(principal.getName());
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<CustomerDTO>> updateProfile(
            Principal principal, @RequestBody CustomerDTO dto) {
        CustomerDTO updated = customerService.updateCustomer(principal.getName(), dto);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }
}
