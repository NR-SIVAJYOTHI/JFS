package com.banking.service;

import com.banking.dto.AccountDTO;
import com.banking.dto.CreateAccountRequest;
import com.banking.entity.Account;
import com.banking.entity.AccountStatus;
import com.banking.entity.Customer;
import com.banking.exception.ResourceNotFoundException;
import com.banking.repository.AccountRepository;
import com.banking.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public List<AccountDTO> getAccountsByUsername(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return accountRepository.findByCustomerId(customer.getId())
                .stream().map(this::mapToDTO).toList();
    }

    public List<AccountDTO> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId)
                .stream().map(this::mapToDTO).toList();
    }

    public List<AccountDTO> getAllAccounts() {
        return accountRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    public AccountDTO getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
        return mapToDTO(account);
    }

    @Transactional
    public AccountDTO createAccount(CreateAccountRequest request) {
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        Account account = new Account();
        account.setCustomer(customer);
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        //account.setAccountNumber(generateAccountNumber());
        account.setAccountNumber(request.getAccountNumber());
        accountRepository.save(account);
        return mapToDTO(account);
    }

    @Transactional
    public AccountDTO updateAccountStatus(Long accountId, AccountStatus status) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        account.setStatus(status);
        accountRepository.save(account);
        return mapToDTO(account);
    }

    private String generateAccountNumber() {
        String number;
        do {
            long epochPart = Instant.now().toEpochMilli() % 1_000_000L;
            int randomPart = ThreadLocalRandom.current().nextInt(1000, 9999);
            number = String.format("ACC%06d%04d", epochPart, randomPart);
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    public AccountDTO mapToDTO(Account account) {
        AccountDTO dto = new AccountDTO();
        dto.setId(account.getId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setAccountType(account.getAccountType());
        dto.setBalance(account.getBalance());
        dto.setStatus(account.getStatus());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setCustomerName(account.getCustomer().getFirstName() + " " + account.getCustomer().getLastName());
        dto.setCustomerId(account.getCustomer().getId());
        return dto;
    }
}
