package com.example.employeemanagement.dto;

import java.time.LocalDate;

/** Output shape returned by employee endpoints. */
public class EmployeeResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String department;
    private String designation;
    private Double salary;
    private LocalDate joiningDate;

    public EmployeeResponse() {
    }

    public EmployeeResponse(Long id, String name, String email, String phone, String department,
                            String designation, Double salary, LocalDate joiningDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.designation = designation;
        this.salary = salary;
        this.joiningDate = joiningDate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
