package com.example.employeecrud.controller;

import com.example.employeecrud.dto.ApiResponse;
import com.example.employeecrud.dto.EmployeeRequest;
import com.example.employeecrud.dto.EmployeeResponse;
import com.example.employeecrud.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller exposing all Employee CRUD endpoints.
 *
 * Base URL: /api/v1/employees
 *
 * Endpoints:
 *  POST    /                        → Create employee
 *  GET     /                        → Get all (paginated)
 *  GET     /{id}                    → Get by ID
 *  GET     /email/{email}           → Get by email
 *  PUT     /{id}                    → Full update
 *  DELETE  /{id}                    → Delete
 *  GET     /department/{dept}       → Get by department
 *  GET     /search?keyword=         → Search by name
 *  GET     /active?status=          → Filter active/inactive
 *  GET     /salary?min=&max=        → Filter by salary range
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    // ─── CREATE ──────────────────────────────────────────────────────────────

    /**
     * POST /api/v1/employees
     * Create a new employee.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {
        log.info("POST /api/v1/employees");
        EmployeeResponse response = employeeService.createEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Employee created successfully", response));
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    /**
     * GET /api/v1/employees
     * Get all employees with pagination and sorting.
     * Query params: page (default 0), size (default 10), sort (default "firstName")
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<EmployeeResponse>>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "firstName") String sort) {
        log.info("GET /api/v1/employees - page={}, size={}, sort={}", page, size, sort);
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort).ascending());
        Page<EmployeeResponse> employees = employeeService.getAllEmployees(pageable);
        return ResponseEntity.ok(ApiResponse.success(employees));
    }

    /**
     * GET /api/v1/employees/{id}
     * Get a single employee by their MongoDB ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(@PathVariable String id) {
        log.info("GET /api/v1/employees/{}", id);
        EmployeeResponse response = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/v1/employees/email/{email}
     * Get employee by email address.
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeByEmail(
            @PathVariable String email) {
        log.info("GET /api/v1/employees/email/{}", email);
        EmployeeResponse response = employeeService.getEmployeeByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/v1/employees/department/{department}
     * Get all employees in a specific department.
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getByDepartment(
            @PathVariable String department) {
        log.info("GET /api/v1/employees/department/{}", department);
        List<EmployeeResponse> employees = employeeService.getEmployeesByDepartment(department);
        return ResponseEntity.ok(ApiResponse.success(employees));
    }

    /**
     * GET /api/v1/employees/search?keyword=john
     * Search employees by first or last name (case-insensitive).
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> searchByName(
            @RequestParam String keyword) {
        log.info("GET /api/v1/employees/search?keyword={}", keyword);
        List<EmployeeResponse> employees = employeeService.searchEmployeesByName(keyword);
        return ResponseEntity.ok(ApiResponse.success(employees));
    }

    /**
     * GET /api/v1/employees/active?status=true
     * Get active or inactive employees with pagination.
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<Page<EmployeeResponse>>> getByActiveStatus(
            @RequestParam(defaultValue = "true") Boolean status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("GET /api/v1/employees/active?status={}", status);
        Pageable pageable = PageRequest.of(page, size);
        Page<EmployeeResponse> employees = employeeService.getActiveEmployees(status, pageable);
        return ResponseEntity.ok(ApiResponse.success(employees));
    }

    /**
     * GET /api/v1/employees/salary?min=30000&max=80000
     * Get employees within a salary range.
     */
    @GetMapping("/salary")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getBySalaryRange(
            @RequestParam Double min,
            @RequestParam Double max) {
        log.info("GET /api/v1/employees/salary?min={}&max={}", min, max);
        List<EmployeeResponse> employees = employeeService.getEmployeesBySalaryRange(min, max);
        return ResponseEntity.ok(ApiResponse.success(employees));
    }

    // ─── UPDATE ──────────────────────────────────────────────────────────────

    /**
     * PUT /api/v1/employees/{id}
     * Fully update an existing employee.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable String id,
            @Valid @RequestBody EmployeeRequest request) {
        log.info("PUT /api/v1/employees/{}", id);
        EmployeeResponse response = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(ApiResponse.success("Employee updated successfully", response));
    }

    // ─── DELETE ──────────────────────────────────────────────────────────────

    /**
     * DELETE /api/v1/employees/{id}
     * Permanently delete an employee by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable String id) {
        log.info("DELETE /api/v1/employees/{}", id);
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success("Employee deleted successfully", null));
    }
}
