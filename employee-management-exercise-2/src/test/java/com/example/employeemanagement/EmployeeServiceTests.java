package com.example.employeemanagement;

import com.example.employeemanagement.exception.DuplicateEmployeeException;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.service.EmployeeService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceTests {
    @Test
    void createNormalizesEmailBeforeSaving() {
        EmployeeRepository repository = mock(EmployeeRepository.class);
        EmployeeService service = new EmployeeService(repository);
        Employee input = employee("  Anita Sharma ", " ANITA.SHARMA@EXAMPLE.COM ", " IT ");
        when(repository.existsByEmailIgnoreCase("anita.sharma@example.com")).thenReturn(false);
        when(repository.save(input)).thenReturn(input);

        Employee saved = service.create(input);

        assertEquals("anita.sharma@example.com", saved.getEmail());
        assertEquals("Anita Sharma", saved.getName());
        assertEquals("IT", saved.getDepartment());
        verify(repository).save(input);
    }

    @Test
    void createRejectsDuplicateEmailIgnoringCase() {
        EmployeeRepository repository = mock(EmployeeRepository.class);
        EmployeeService service = new EmployeeService(repository);
        Employee input = employee("Anita Sharma", "ANITA@EXAMPLE.COM", "IT");
        when(repository.existsByEmailIgnoreCase("anita@example.com")).thenReturn(true);

        assertThrows(DuplicateEmployeeException.class, () -> service.create(input));
        verify(repository, never()).save(any(Employee.class));
    }

    private Employee employee(String name, String email, String department) {
        Employee employee = new Employee();
        employee.setName(name);
        employee.setEmail(email);
        employee.setDepartment(department);
        employee.setSalary(45000);
        return employee;
    }
}
