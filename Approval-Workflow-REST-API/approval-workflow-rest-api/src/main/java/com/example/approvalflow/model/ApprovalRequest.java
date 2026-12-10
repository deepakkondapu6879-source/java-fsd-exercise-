package com.example.approvalflow.model;
import com.example.approvalflow.enums.*;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.*;
@Data @NoArgsConstructor @AllArgsConstructor
@Document(collection="requests")
public class ApprovalRequest {
 @Id private String id; private String requestNo; private String title; private String description;
 private RequestCategory category; private RequestPriority priority; private RequestStatus status;
 private UserSnapshot createdBy; private UserSnapshot assignedReviewer; private Instant submittedAt; private SlaInfo sla;
 private Instant escalatedAt; private Decision decision; private Instant closedAt; private boolean archived; private Instant archivedAt;
 private boolean deleted; private Instant deletedAt; private List<HistoryEntry> history=new ArrayList<>(); private Instant createdAt; private Instant updatedAt; private int version;
 @Data @NoArgsConstructor @AllArgsConstructor public static class UserSnapshot { private String userId; private String name; }
 @Data @NoArgsConstructor @AllArgsConstructor public static class SlaInfo { private Instant dueAt; private boolean breached; private Instant breachedAt; }
 @Data @NoArgsConstructor @AllArgsConstructor public static class Decision { private String outcome; private DecisionActor by; private String reason; private Instant at; }
 @Data @NoArgsConstructor @AllArgsConstructor public static class DecisionActor { private String userId; private String name; private String role; }
 @Data @NoArgsConstructor @AllArgsConstructor public static class HistoryEntry { private String action; private RequestStatus fromStatus; private RequestStatus toStatus; private DecisionActor performedBy; private String remarks; private Instant at; }
}
