package com.example.approvalflow.repository;

import com.example.approvalflow.enums.RequestStatus;
import com.example.approvalflow.model.ApprovalRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RequestRepository extends MongoRepository<ApprovalRequest, String> {

    Optional<ApprovalRequest> findByRequestNo(String requestNo);

    Optional<ApprovalRequest> findByIdAndDeletedFalse(String id);

    List<ApprovalRequest> findByDeletedFalse();

    Page<ApprovalRequest> findByDeletedFalse(Pageable pageable);

    List<ApprovalRequest> findByCreatedByUserIdAndDeletedFalse(String userId);

    List<ApprovalRequest> findByAssignedReviewerUserIdAndDeletedFalse(String reviewerId);

    List<ApprovalRequest> findByAssignedReviewerUserIdAndStatusAndDeletedFalse(
            String reviewerId, RequestStatus status);

    List<ApprovalRequest> findByStatusAndDeletedFalse(RequestStatus status);

    long countByAssignedReviewerUserIdAndStatusAndDeletedFalse(String reviewerId, RequestStatus status);

    boolean existsByRequestNo(String requestNo);

    Optional<ApprovalRequest> findTopByOrderByRequestNoDesc();
}
