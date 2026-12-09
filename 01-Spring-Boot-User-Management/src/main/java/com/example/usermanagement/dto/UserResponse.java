package com.example.usermanagement.dto;

import com.example.usermanagement.model.Status;

public record UserResponse(String id, String firstName, String lastName, String email, String mobileNumber, Status status) {}
