package com.example.employeecrud.service;

import com.example.employeecrud.dto.EmployeeRequest;
import com.example.employeecrud.dto.EmployeeResponse;
import com.example.employeecrud.exception.DuplicateResourceException;
import com.example.employeecrud.exception.ResourceNotFoundException;
import com.example.employeecrud.model.Employee;
import com.example.employeecrud.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of EmployeeService.
 * Handles all CRUD business logic and maps between domain models and DTOs.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    // ─── CREATE ──────────────────────────────────────────────────────────────

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        log.info("Creating employee with email: {}", request.getEmail());

        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Employee with email '" + request.getEmail() + "' already exists");
        }

        Employee employee = mapToEntity(request);
        Employee saved = employeeRepository.save(employee);
        log.info("Employee created with ID: {}", saved.getId());
        return mapToResponse(saved);
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    @Override
    public EmployeeResponse getEmployeeById(String id) {
        log.info("Fetching employee by ID: {}", id);
        Employee employee = findEmployeeById(id);
        return mapToResponse(employee);
    }

    @Override
    public EmployeeResponse getEmployeeByEmail(String email) {
        log.info("Fetching employee by email: {}", email);
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee with email '" + email + "' not found"));
        return mapToResponse(employee);
    }

    @Override
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {
        log.info("Fetching all employees - page: {}, size: {}",
                pageable.getPageNumber(), pageable.getPageSize());
        return employeeRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<EmployeeResponse> getEmployeesByDepartment(String department) {
        log.info("Fetching employees by department: {}", department);
        return employeeRepository.findByDepartment(department)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeResponse> searchEmployeesByName(String keyword) {
        log.info("Searching employees by name keyword: {}", keyword);
        return employeeRepository.searchByName(keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<EmployeeResponse> getActiveEmployees(Boolean active, Pageable pageable) {
        log.info("Fetching employees with active={}", active);
        return employeeRepository.findByActive(active, pageable)
                .map(this::mapToResponse);
    }

    @Override
    public List<EmployeeResponse> getEmployeesBySalaryRange(Double min, Double max) {
        log.info("Fetching employees with salary between {} and {}", min, max);
        return employeeRepository.findBySalaryBetween(min, max)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────

    @Override
    public EmployeeResponse updateEmployee(String id, EmployeeRequest request) {
        log.info("Updating employee with ID: {}", id);
        Employee existing = findEmployeeById(id);

        // If email is being changed, check it's not taken by another employee
        if (!existing.getEmail().equalsIgnoreCase(request.getEmail())) {
            if (employeeRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException(
                        "Email '" + request.getEmail() + "' is already in use by another employee");
            }
        }

        // Patch fields
        existing.setFirstName(request.getFirstName());
        existing.setLastName(request.getLastName());
        existing.setEmail(request.getEmail());
        existing.setPhone(request.getPhone());
        existing.setDepartment(request.getDepartment());
        existing.setDesignation(request.getDesignation());
        existing.setSalary(request.getSalary());
        existing.setAddress(request.getAddress());
        existing.setActive(request.getActive());

        Employee updated = employeeRepository.save(existing);
        log.info("Employee updated: {}", updated.getId());
        return mapToResponse(updated);
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    @Override
    public void deleteEmployee(String id) {
        log.info("Deleting employee with ID: {}", id);
        Employee employee = findEmployeeById(id);
        employeeRepository.delete(employee);
        log.info("Employee deleted: {}", id);
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private Employee findEmployeeById(String id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee with ID '" + id + "' not found"));
    }

    private Employee mapToEntity(EmployeeRequest request) {
        return Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .department(request.getDepartment())
                .designation(request.getDesignation())
                .salary(request.getSalary())
                .address(request.getAddress())
                .active(request.getActive() != null ? request.getActive() : true)
                .build();
    }

    private EmployeeResponse mapToResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .department(employee.getDepartment())
                .designation(employee.getDesignation())
                .salary(employee.getSalary())
                .address(employee.getAddress())
                .active(employee.getActive())
                .createdAt(employee.getCreatedAt())
                .updatedAt(employee.getUpdatedAt())
                .build();
    }
}
