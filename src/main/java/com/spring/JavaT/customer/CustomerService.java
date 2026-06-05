package com.spring.JavaT.customer;

import com.spring.JavaT.common.EntityStatus;
import com.spring.JavaT.common.validation.NationalIdValidation;
import com.spring.JavaT.common.validation.PhoneValidation;
import com.spring.JavaT.customer.dto.CreateCustomerRequest;
import com.spring.JavaT.customer.dto.CustomerDto;
import com.spring.JavaT.customer.dto.UpdateCustomerRequest;
import com.spring.JavaT.exception.DuplicateResourceException;
import com.spring.JavaT.exception.ResourceNotFoundException;
import com.spring.JavaT.user.Role;
import com.spring.JavaT.user.User;
import com.spring.JavaT.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;

    @Transactional
    public CustomerDto create(CreateCustomerRequest request) {
        String nationalId = NationalIdValidation.normalize(request.getNationalId());
        if (customerRepository.existsByNationalId(nationalId)) {
            throw new DuplicateResourceException("Customer", "nationalId", nationalId);
        }
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Customer", "email", request.getEmail());
        }
        Customer customer = Customer.builder()
                .firstName(request.getFirstName().strip())
                .lastName(request.getLastName().strip())
                .nationalId(nationalId)
                .email(request.getEmail().strip().toLowerCase())
                .countryCode(PhoneValidation.defaultCountryCode(request.getCountryCode()))
                .phoneNumber(PhoneValidation.normalizeLocal(request.getPhoneNumber()))
                .address(request.getAddress().strip())
                .build();
        customer.setStatus(EntityStatus.ACTIVE);
        return toDto(customerRepository.save(customer));
    }

    @Transactional
    public CustomerDto createFromRegistration(User user, String nationalId, String address) {
        CreateCustomerRequest req = new CreateCustomerRequest();
        req.setFirstName(user.getFirstName());
        req.setLastName(user.getLastName());
        req.setNationalId(nationalId);
        req.setEmail(user.getEmail());
        req.setPhoneNumber(user.getPhoneNumber() != null ? user.getPhoneNumber() : "788000000");
        req.setCountryCode(user.getCountryCode());
        req.setAddress(address);
        Customer customer = Customer.builder()
                .user(user)
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .nationalId(NationalIdValidation.normalize(req.getNationalId()))
                .email(req.getEmail())
                .countryCode(PhoneValidation.defaultCountryCode(user.getCountryCode()))
                .phoneNumber(PhoneValidation.normalizeLocal(req.getPhoneNumber()))
                .address(req.getAddress().strip())
                .build();
        customer.setStatus(EntityStatus.ACTIVE);
        return toDto(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerDto getById(Long id) {
        return toDto(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public CustomerDto getByUserEmail(String email) {
        return customerRepository.findByEmail(email)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "email", email));
    }

    @Transactional(readOnly = true)
    public List<CustomerDto> getAll() {
        return customerRepository.findAll().stream().filter(c -> !c.isDeleted()).map(this::toDto).toList();
    }

    @Transactional
    public CustomerDto deactivate(Long id) {
        Customer customer = findOrThrow(id);
        customer.setStatus(EntityStatus.INACTIVE);
        return toDto(customerRepository.save(customer));
    }

    @Transactional
    public CustomerDto activate(Long id) {
        Customer customer = findOrThrow(id);
        customer.setStatus(EntityStatus.ACTIVE);
        return toDto(customerRepository.save(customer));
    }

    @Transactional
    public CustomerDto update(Long id, UpdateCustomerRequest request) {
        Customer customer = findOrThrow(id);
        if (request.getFirstName() != null) {
            customer.setFirstName(request.getFirstName().strip());
        }
        if (request.getLastName() != null) {
            customer.setLastName(request.getLastName().strip());
        }
        if (request.getPhoneNumber() != null) {
            customer.setPhoneNumber(PhoneValidation.normalizeLocal(request.getPhoneNumber()));
        }
        if (request.getCountryCode() != null) {
            customer.setCountryCode(PhoneValidation.defaultCountryCode(request.getCountryCode()));
        }
        if (request.getAddress() != null) {
            customer.setAddress(request.getAddress().strip());
        }
        if (request.getStatus() != null) {
            customer.setStatus(request.getStatus());
        }
        return toDto(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<CustomerDto> getRegisteredCustomers() {
        return customerRepository.findAll().stream()
                .filter(c -> !c.isDeleted())
                .filter(c -> c.getUser() != null)
                .map(this::toDto)
                .toList();
    }

    public Customer findOrThrow(Long id) {
        return customerRepository.findById(id)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }

    public Customer findByUserEmailOrThrow(String email) {
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "email", email));
    }

    public boolean existsByNationalIdOrEmail(String nationalId, String email) {
        return customerRepository.existsByNationalId(nationalId)
                || customerRepository.existsByEmail(email);
    }

    private CustomerDto toDto(Customer c) {
        Role userRole = null;
        if (c.getUser() != null) {
            userRole = c.getUser().getRole();
        } else {
            userRole = userRepository.findByEmail(c.getEmail())
                    .map(User::getRole)
                    .orElse(null);
        }
        return CustomerDto.builder()
                .id(c.getId())
                .userId(c.getUser() != null ? c.getUser().getId() : null)
                .firstName(c.getFirstName())
                .lastName(c.getLastName())
                .fullName(c.getFullName())
                .nationalId(c.getNationalId())
                .email(c.getEmail())
                .phoneNumber(c.getPhoneNumber())
                .countryCode(c.getCountryCode())
                .fullPhone(PhoneValidation.formatFull(c.getCountryCode(), c.getPhoneNumber()))
                .address(c.getAddress())
                .status(c.getStatus())
                .userRole(userRole)
                .createdAt(c.getCreatedAt())
                .build();
    }
}
