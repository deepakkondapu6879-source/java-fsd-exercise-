package com.example.employeemanagement.service;

import com.example.employeemanagement.exception.DuplicateEmployeeException;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.model.Employee;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Locale;

@Service
public class EmployeeService {
    private final EmployeeRepository repo;

    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }

    public Employee create(Employee employee) {
        normalizeEmail(employee);
        if (repo.existsByEmailIgnoreCase(employee.getEmail())) {
            throw new DuplicateEmployeeException("An employee with this email already exists");
        }
        return repo.save(employee);
    }

    public List<Employee> getAll() {
        return repo.findAll();
    }

    public Employee getById(String id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    public Employee update(String id, Employee data) {
        Employee employee = getById(id);
        normalizeEmail(data);
        if (repo.existsByEmailIgnoreCaseAndIdNot(data.getEmail(), id)) {
            throw new DuplicateEmployeeException("An employee with this email already exists");
        }
        employee.setName(data.getName().trim());
        employee.setEmail(data.getEmail());
        employee.setDepartment(data.getDepartment().trim());
        employee.setSalary(data.getSalary());
        return repo.save(employee);
    }

    public void delete(String id) {
        repo.delete(getById(id));
    }

    public List<Employee> byDepartment(String department) {
        return repo.findByDepartmentIgnoreCase(department.trim());
    }

    private void normalizeEmail(Employee employee) {
        employee.setEmail(employee.getEmail().trim().toLowerCase(Locale.ROOT));
        employee.setName(employee.getName().trim());
        employee.setDepartment(employee.getDepartment().trim());
    }
}
