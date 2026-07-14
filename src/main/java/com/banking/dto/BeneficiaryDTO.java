package com.banking.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BeneficiaryDTO {
    private Long id;
    private String beneficiaryName;
    private String accountNumber;
    private String bankName;
    private String ifscCode;
    private LocalDateTime addedAt;
}
