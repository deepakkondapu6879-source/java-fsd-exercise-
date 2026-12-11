package com.example.approvalflow.repository;
import com.example.approvalflow.enums.RequestStatus; import com.example.approvalflow.model.ApprovalRequest; import org.springframework.data.mongodb.repository.MongoRepository; import java.util.*;
public interface RequestRepository extends MongoRepository<ApprovalRequest,String> {
 Optional<ApprovalRequest> findByRequestNo(String requestNo);
 List<ApprovalRequest> findByCreatedByUserIdAndDeletedFalse(String userId);
 List<ApprovalRequest> findByAssignedReviewerUserIdAndStatusAndDeletedFalse(String reviewerId, RequestStatus status);
 List<ApprovalRequest> findByDeletedFalseAndArchivedFalse(); boolean existsByRequestNo(String requestNo);
}
