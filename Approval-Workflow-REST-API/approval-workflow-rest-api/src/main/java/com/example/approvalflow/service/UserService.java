package com.example.approvalflow.service;
import com.example.approvalflow.dto.UserResponseDto; import com.example.approvalflow.exception.*; import com.example.approvalflow.model.User; import com.example.approvalflow.repository.UserRepository;
import org.springframework.stereotype.Service; import java.util.*;
@Service public class UserService {
 private final UserRepository users; public UserService(UserRepository users){this.users=users;}
 public List<UserResponseDto> list(){return users.findAll().stream().map(this::dto).toList();}
 public UserResponseDto get(String id){return dto(users.findById(id).orElseThrow(()->new ResourceNotFoundException("User not found")));}
 public User getActiveUser(String id){User u=users.findById(id).orElseThrow(()->new ResourceNotFoundException("User not found: "+id));if(!u.isActive())throw new BadRequestException("User is inactive");return u;}
 public UserResponseDto setActive(String id,boolean active){User u=users.findById(id).orElseThrow(()->new ResourceNotFoundException("User not found"));u.setActive(active);u.setUpdatedAt(java.time.Instant.now());u.setVersion(u.getVersion()+1);return dto(users.save(u));}
 private UserResponseDto dto(User u){return new UserResponseDto(u.getId(),u.getName(),u.getEmail(),u.getRole(),u.isActive(),u.getActiveRequestCount());}
}
