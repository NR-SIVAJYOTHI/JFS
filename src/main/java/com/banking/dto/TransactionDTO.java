package com.banking.dto;

import com.banking.entity.TransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionDTO {
    private Long id;
    private String referenceNumber;
    private BigDecimal amount;
    private TransactionType type;
    private String description;
    private LocalDateTime transactionDate;
    private BigDecimal balanceAfterTransaction;
    private String fromAccountNumber;
    private String toAccountNumber;
}
