package com.banking.service;

import com.banking.dto.BeneficiaryDTO;
import com.banking.entity.Beneficiary;
import com.banking.entity.Customer;
import com.banking.exception.ResourceNotFoundException;
import com.banking.repository.BeneficiaryRepository;
import com.banking.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final CustomerRepository customerRepository;

    public List<BeneficiaryDTO> getBeneficiariesByUsername(String username) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        return beneficiaryRepository.findByCustomerId(customer.getId())
                .stream().map(this::mapToDTO).toList();
    }

    @Transactional
    public BeneficiaryDTO addBeneficiary(String username, BeneficiaryDTO dto) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (beneficiaryRepository.existsByCustomerIdAndAccountNumber(customer.getId(), dto.getAccountNumber())) {
            throw new IllegalArgumentException("Beneficiary with this account number already exists");
        }

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setCustomer(customer);
        beneficiary.setBeneficiaryName(dto.getBeneficiaryName());
        beneficiary.setAccountNumber(dto.getAccountNumber());
        beneficiary.setBankName(dto.getBankName());
        beneficiary.setIfscCode(dto.getIfscCode());
        beneficiaryRepository.save(beneficiary);
        return mapToDTO(beneficiary);
    }

    @Transactional
    public void deleteBeneficiary(String username, Long beneficiaryId) {
        Customer customer = customerRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        Beneficiary beneficiary = beneficiaryRepository.findById(beneficiaryId)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary not found"));
        if (!beneficiary.getCustomer().getId().equals(customer.getId())) {
            throw new SecurityException("Unauthorized to delete this beneficiary");
        }
        beneficiaryRepository.delete(beneficiary);
    }

    private BeneficiaryDTO mapToDTO(Beneficiary beneficiary) {
        BeneficiaryDTO dto = new BeneficiaryDTO();
        dto.setId(beneficiary.getId());
        dto.setBeneficiaryName(beneficiary.getBeneficiaryName());
        dto.setAccountNumber(beneficiary.getAccountNumber());
        dto.setBankName(beneficiary.getBankName());
        dto.setIfscCode(beneficiary.getIfscCode());
        dto.setAddedAt(beneficiary.getAddedAt());
        return dto;
    }
}
