package com.example.employeemanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

/** Input shape for creating and updating an employee. */
public class EmployeeRequest {

    @NotBlank(message = "Name must not be empty")
    private String name;

    @NotBlank(message = "Email must not be empty")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Phone must not be empty")
    @Pattern(regexp = "^\\d{10}$", message = "Phone must contain exactly 10 digits")
    private String phone;

    @NotBlank(message = "Department must not be empty")
    private String department;

    @NotBlank(message = "Designation must not be empty")
    private String designation;

    @NotNull(message = "Salary must be provided")
    @Positive(message = "Salary must be greater than zero")
    private Double salary;

    @NotNull(message = "Joining date must be provided in yyyy-MM-dd format")
    private LocalDate joiningDate;

    public EmployeeRequest() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public Double getSalary() { return salary; }
    public void setSalary(Double salary) { this.salary = salary; }
    public LocalDate getJoiningDate() { return joiningDate; }
    public void setJoiningDate(LocalDate joiningDate) { this.joiningDate = joiningDate; }
}
