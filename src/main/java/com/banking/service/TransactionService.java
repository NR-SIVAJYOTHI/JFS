package com.banking.service;

import com.banking.dto.TransactionDTO;
import com.banking.dto.TransferRequest;
import com.banking.entity.Account;
import com.banking.entity.Customer;
import com.banking.entity.Transaction;
import com.banking.entity.TransactionType;
import com.banking.exception.InsufficientFundsException;
import com.banking.exception.ResourceNotFoundException;
import com.banking.repository.AccountRepository;
import com.banking.repository.CustomerRepository;
import com.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public TransactionDTO transferFunds(String username, TransferRequest request) {
        Account fromAccount = accountRepository.findByAccountNumber(request.getFromAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found"));
        Account toAccount = accountRepository.findByAccountNumber(request.getToAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));

        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        boolean ownsAccount = fromAccount.getCustomer().getId().equals(customer.getId());
        if (!ownsAccount) {
            throw new SecurityException("You do not own the source account");
        }

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException("Insufficient balance in account: " + fromAccount.getAccountNumber());
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(request.getAmount());
        transaction.setType(TransactionType.TRANSFER);
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Fund Transfer");
        transaction.setBalanceAfterTransaction(fromAccount.getBalance());
        transactionRepository.save(transaction);

        return mapToDTO(transaction);
    }

    public List<TransactionDTO> getTransactionHistoryByUsername(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return transactionRepository.findByCustomerId(customer.getId())
                .stream().map(this::mapToDTO).toList();
    }

    public List<TransactionDTO> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc()
                .stream().map(this::mapToDTO).toList();
    }

    public TransactionDTO mapToDTO(Transaction t) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(t.getId());
        dto.setReferenceNumber(t.getReferenceNumber());
        dto.setAmount(t.getAmount());
        dto.setType(t.getType());
        dto.setDescription(t.getDescription());
        dto.setTransactionDate(t.getTransactionDate());
        dto.setBalanceAfterTransaction(t.getBalanceAfterTransaction());
        if (t.getFromAccount() != null) dto.setFromAccountNumber(t.getFromAccount().getAccountNumber());
        if (t.getToAccount() != null) dto.setToAccountNumber(t.getToAccount().getAccountNumber());
        return dto;
    }
}
