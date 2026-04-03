package com.example.employeecrud.service;

import com.example.employeecrud.dto.EmployeeRequest;
import com.example.employeecrud.dto.EmployeeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface defining all Employee business operations.
 */
public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse getEmployeeById(String id);

    EmployeeResponse getEmployeeByEmail(String email);

    Page<EmployeeResponse> getAllEmployees(Pageable pageable);

    EmployeeResponse updateEmployee(String id, EmployeeRequest request);

    void deleteEmployee(String id);

    List<EmployeeResponse> getEmployeesByDepartment(String department);

    List<EmployeeResponse> searchEmployeesByName(String keyword);

    Page<EmployeeResponse> getActiveEmployees(Boolean active, Pageable pageable);

    List<EmployeeResponse> getEmployeesBySalaryRange(Double min, Double max);
}
