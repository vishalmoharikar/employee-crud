package com.example.employeecrud.repository;

import com.example.employeecrud.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * MongoDB Repository for Employee CRUD operations.
 * Extends MongoRepository for out-of-the-box CRUD methods.
 * Custom queries use MongoDB query expressions.
 */
@Repository
public interface EmployeeRepository extends MongoRepository<Employee, String> {

    // Find by unique email
    Optional<Employee> findByEmail(String email);

    // Check if email exists (for duplicate validation)
    boolean existsByEmail(String email);

    // Find all employees by department
    List<Employee> findByDepartment(String department);

    // Find active/inactive employees with pagination
    Page<Employee> findByActive(Boolean active, Pageable pageable);

    // Case-insensitive search by first or last name
    @Query("{ '$or': [ { 'firstName': { '$regex': ?0, '$options': 'i' } }, { 'lastName': { '$regex': ?0, '$options': 'i' } } ] }")
    List<Employee> searchByName(String keyword);

    // Find by department and active status
    List<Employee> findByDepartmentAndActive(String department, Boolean active);

    // Count employees by department
    long countByDepartment(String department);

    // Find employees by designation
    List<Employee> findByDesignation(String designation);

    // Find employees with salary between two values
    List<Employee> findBySalaryBetween(Double minSalary, Double maxSalary);
}
