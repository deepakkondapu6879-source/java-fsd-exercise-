package com.example.usermanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserRequest {
    @NotBlank @Size(max = 60) private String firstName;
    @NotBlank @Size(max = 60) private String lastName;
    @NotBlank @Email @Size(max = 160) private String email;
    // Required by the service for creation; optional during profile updates.
    @Size(min = 8, max = 100) private String password;
    @NotBlank @Pattern(regexp = "[0-9]{10}", message = "must contain exactly 10 digits") private String mobileNumber;

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }
}
