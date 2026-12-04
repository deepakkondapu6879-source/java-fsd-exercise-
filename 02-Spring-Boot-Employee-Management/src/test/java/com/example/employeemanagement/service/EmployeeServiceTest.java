package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.exception.DuplicateEmailException;
import com.example.employeemanagement.exception.EmployeeNotFoundException;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createEmployeeTrimsFieldsAndNormalizesEmail() {
        when(employeeRepository.existsByEmail("karthik@example.com")).thenReturn(false);
        Employee saved = employee("Karthik", "karthik@example.com");
        saved.setId(1L);
        when(employeeRepository.save(any(Employee.class))).thenReturn(saved);

        EmployeeResponse response = employeeService.createEmployee(request(" Karthik ", " KARTHIK@example.com "));

        assertEquals(1L, response.getId());
        assertEquals("karthik@example.com", response.getEmail());
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployeeRejectsDuplicateEmail() {
        when(employeeRepository.existsByEmail("karthik@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class,
                () -> employeeService.createEmployee(request("Karthik", "karthik@example.com")));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeByIdReportsMissingEmployee() {
        when(employeeRepository.findById(44L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(44L));
    }

    private EmployeeRequest request(String name, String email) {
        EmployeeRequest request = new EmployeeRequest();
        request.setName(name);
        request.setEmail(email);
        request.setPhone("9876543210");
        request.setDepartment("Engineering");
        request.setDesignation("Developer");
        request.setSalary(65000.0);
        request.setJoiningDate(LocalDate.of(2024, 4, 1));
        return request;
    }

    private Employee employee(String name, String email) {
        return new Employee(name, email, "9876543210", "Engineering", "Developer",
                65000.0, LocalDate.of(2024, 4, 1));
    }
}
