package com.example.employeecrud;

import com.example.employeecrud.dto.EmployeeRequest;
import com.example.employeecrud.dto.EmployeeResponse;
import com.example.employeecrud.exception.DuplicateResourceException;
import com.example.employeecrud.exception.ResourceNotFoundException;
import com.example.employeecrud.model.Employee;
import com.example.employeecrud.repository.EmployeeRepository;
import com.example.employeecrud.service.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private EmployeeRequest validRequest;
    private Employee savedEmployee;

    @BeforeEach
    void setUp() {
        validRequest = EmployeeRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("9876543210")
                .department("Engineering")
                .designation("Software Engineer")
                .salary(75000.0)
                .address("Pune, Maharashtra")
                .active(true)
                .build();

        savedEmployee = Employee.builder()
                .id("emp-001")
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("9876543210")
                .department("Engineering")
                .designation("Software Engineer")
                .salary(75000.0)
                .address("Pune, Maharashtra")
                .active(true)
                .build();
    }

    @Test
    void shouldCreateEmployeeSuccessfully() {
        when(employeeRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        EmployeeResponse response = employeeService.createEmployee(validRequest);

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getFirstName()).isEqualTo("John");
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void shouldThrowWhenEmailAlreadyExists() {
        when(employeeRepository.existsByEmail(validRequest.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(validRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void shouldGetEmployeeByIdSuccessfully() {
        when(employeeRepository.findById("emp-001")).thenReturn(Optional.of(savedEmployee));

        EmployeeResponse response = employeeService.getEmployeeById("emp-001");

        assertThat(response.getId()).isEqualTo("emp-001");
        assertThat(response.getLastName()).isEqualTo("Doe");
    }

    @Test
    void shouldThrowWhenEmployeeNotFound() {
        when(employeeRepository.findById("bad-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById("bad-id"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void shouldDeleteEmployeeSuccessfully() {
        when(employeeRepository.findById("emp-001")).thenReturn(Optional.of(savedEmployee));
        doNothing().when(employeeRepository).delete(savedEmployee);

        assertThatCode(() -> employeeService.deleteEmployee("emp-001"))
                .doesNotThrowAnyException();

        verify(employeeRepository, times(1)).delete(savedEmployee);
    }
}
