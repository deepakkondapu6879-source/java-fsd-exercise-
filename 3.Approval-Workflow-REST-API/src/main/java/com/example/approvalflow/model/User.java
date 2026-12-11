package com.example.approvalflow.model;
import com.example.approvalflow.enums.Role;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection="users")
public class User {
 @Id private String id; private String name; private String email; private String passwordHash; private Role role;
 private boolean active=true; private int activeRequestCount; private Instant lastLoginAt; private Instant createdAt; private Instant updatedAt; private int version;
}
