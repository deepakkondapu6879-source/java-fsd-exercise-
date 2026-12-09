package com.example.employeemanagement.model;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
@Document(collection="employees")
public class Employee {
 @Id private String id;
 @NotBlank(message="Name is required") private String name;
 @NotBlank(message="Email is required") @Email(message="Enter a valid email address") @Indexed(unique=true) private String email;
 @NotBlank(message="Department is required") private String department;
 @PositiveOrZero(message="Salary must be zero or greater") private double salary;
 public Employee() {}
 public String getId(){return id;} public void setId(String id){this.id=id;}
 public String getName(){return name;} public void setName(String name){this.name=name;}
 public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
 public String getDepartment(){return department;} public void setDepartment(String department){this.department=department;}
 public double getSalary(){return salary;} public void setSalary(double salary){this.salary=salary;}
}
