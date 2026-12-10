package com.example.approvalflow.service;

import com.example.approvalflow.common.PagedResponse;
import com.example.approvalflow.dto.*;
import com.example.approvalflow.enums.RequestCategory;
import com.example.approvalflow.enums.RequestPriority;
import com.example.approvalflow.enums.RequestStatus;
import com.example.approvalflow.enums.Role;
import com.example.approvalflow.exception.BadRequestException;
import com.example.approvalflow.exception.ConflictException;
import com.example.approvalflow.exception.ForbiddenException;
import com.example.approvalflow.exception.ResourceNotFoundException;
import com.example.approvalflow.model.ApprovalRequest;
import com.example.approvalflow.model.ApprovalRequest.Decision;
import com.example.approvalflow.model.ApprovalRequest.DecisionActor;
import com.example.approvalflow.model.ApprovalRequest.HistoryEntry;
import com.example.approvalflow.model.ApprovalRequest.SlaInfo;
import com.example.approvalflow.model.ApprovalRequest.UserSnapshot;
import com.example.approvalflow.model.User;
import com.example.approvalflow.repository.RequestRepository;
import com.example.approvalflow.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class RequestService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "createdAt", "updatedAt", "submittedAt", "requestNo", "priority", "status", "title"
    );

    private final RequestRepository requestRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final RequestNumberService requestNumberService;
    private final MongoTemplate mongoTemplate;

    public RequestService(
            RequestRepository requestRepository,
            UserRepository userRepository,
            UserService userService,
            RequestNumberService requestNumberService,
            MongoTemplate mongoTemplate) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.requestNumberService = requestNumberService;
        this.mongoTemplate = mongoTemplate;
    }

    public RequestResponseDto create(CreateRequestDto dto) {
        User creator = userService.findActiveUserOrThrow(dto.createdByUserId(), "Creator");
        Instant now = Instant.now();

        ApprovalRequest request = new ApprovalRequest();
        request.setRequestNo(requestNumberService.next());
        request.setTitle(dto.title().trim());
        request.setDescription(dto.description().trim());
        request.setCategory(dto.category());
        request.setPriority(dto.priority());
        request.setStatus(RequestStatus.DRAFT);
        request.setCreatedBy(new UserSnapshot(creator.getId(), creator.getName()));
        request.setArchived(false);
        request.setDeleted(false);
        request.setCreatedAt(now);
        request.setUpdatedAt(now);
        request.setVersion(0);
        request.getHistory().add(new HistoryEntry(
                "CREATED",
                null,
                RequestStatus.DRAFT,
                toDecisionActor(creator),
                null,
                now
        ));

        return RequestResponseDto.from(requestRepository.save(request));
    }

    public PagedResponse<RequestResponseDto> list(
            RequestStatus status,
            RequestPriority priority,
            RequestCategory category,
            Boolean archived,
            int page,
            int size,
            String sortBy,
            String direction) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String safeSort = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "createdAt";
        Sort.Direction sortDir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(sortDir, safeSort));

        Query query = new Query();
        query.addCriteria(Criteria.where("deleted").is(false));
        if (status != null) {
            query.addCriteria(Criteria.where("status").is(status));
        }
        if (priority != null) {
            query.addCriteria(Criteria.where("priority").is(priority));
        }
        if (category != null) {
            query.addCriteria(Criteria.where("category").is(category));
        }
        if (archived != null) {
            query.addCriteria(Criteria.where("archived").is(archived));
        }

        long total = mongoTemplate.count(query, ApprovalRequest.class);
        query.with(pageable);
        List<RequestResponseDto> content = mongoTemplate.find(query, ApprovalRequest.class)
                .stream()
                .map(RequestResponseDto::from)
                .toList();

        Page<RequestResponseDto> pageResult = new PageImpl<>(content, pageable, total);
        return PagedResponse.from(pageResult);
    }

    public RequestResponseDto getById(String id) {
        return RequestResponseDto.from(findActiveRequestOrThrow(id));
    }

    public List<RequestResponseDto> getByUser(String userId) {
        userService.findUserOrThrow(userId, "User");
        return requestRepository.findByCreatedByUserIdAndDeletedFalse(userId)
                .stream()
                .map(RequestResponseDto::from)
                .toList();
    }

    public List<RequestResponseDto> getByReviewer(String reviewerId, RequestStatus status) {
        userService.findUserOrThrow(reviewerId, "Reviewer");
        List<ApprovalRequest> requests = (status != null)
                ? requestRepository.findByAssignedReviewerUserIdAndStatusAndDeletedFalse(reviewerId, status)
                : requestRepository.findByAssignedReviewerUserIdAndDeletedFalse(reviewerId);
        return requests.stream().map(RequestResponseDto::from).toList();
    }

    public RequestResponseDto updateDraft(String id, UpdateRequestDto dto) {
        ApprovalRequest request = findActiveRequestOrThrow(id);
        ensureNotArchived(request);
        if (request.getStatus() != RequestStatus.DRAFT) {
            throw new ConflictException("Only DRAFT requests can be edited");
        }

        User actor = userService.findActiveUserOrThrow(dto.actorUserId(), "User");
        ensureOwnerOrAdmin(request, actor, "Only the creator or an ADMIN can edit this draft");

        request.setTitle(dto.title().trim());
        request.setDescription(dto.description().trim());
        request.setCategory(dto.category());
        request.setPriority(dto.priority());
        request.setUpdatedAt(Instant.now());
        request.setVersion(request.getVersion() + 1);

        return RequestResponseDto.from(requestRepository.save(request));
    }

    public RequestResponseDto submit(String id, SubmitRequestDto dto) {
        ApprovalRequest request = findActiveRequestOrThrow(id);
        ensureNotArchived(request);
        if (request.getStatus() != RequestStatus.DRAFT) {
            throw new ConflictException("Only DRAFT requests can be submitted");
        }

        User creator = userService.findActiveUserOrThrow(request.getCreatedBy().getUserId(), "Creator");
        User actor = (dto != null && dto.submittedByUserId() != null && !dto.submittedByUserId().isBlank())
                ? userService.findActiveUserOrThrow(dto.submittedByUserId(), "Submitter")
                : creator;
        ensureOwnerOrAdmin(request, actor, "Only the creator or an ADMIN can submit this request");

        User reviewer = resolveReviewer(dto != null ? dto.reviewerUserId() : null);

        Instant now = Instant.now();
        Instant dueAt = now.plus(request.getPriority().getSlaHours(), ChronoUnit.HOURS);

        request.setStatus(RequestStatus.PENDING);
        request.setSubmittedAt(now);
        request.setAssignedReviewer(new UserSnapshot(reviewer.getId(), reviewer.getName()));
        request.setSla(new SlaInfo(dueAt, false, null));
        request.setUpdatedAt(now);
        request.setVersion(request.getVersion() + 1);
        request.getHistory().add(new HistoryEntry(
                "SUBMITTED",
                RequestStatus.DRAFT,
                RequestStatus.PENDING,
                toDecisionActor(actor),
                dto != null ? trimToNull(dto.remarks()) : null,
                now
        ));

        creator.setActiveRequestCount(creator.getActiveRequestCount() + 1);
        creator.setUpdatedAt(now);
        userRepository.save(creator);

        return RequestResponseDto.from(requestRepository.save(request));
    }

    public RequestResponseDto approve(String id, RequestDecisionDto dto) {
        return decide(id, dto, RequestStatus.APPROVED);
    }

    public RequestResponseDto reject(String id, RequestDecisionDto dto) {
        if (dto.reason() == null || dto.reason().isBlank()) {
            throw new BadRequestException("Rejection reason is required");
        }
        return decide(id, dto, RequestStatus.REJECTED);
    }

    public RequestResponseDto escalate(String id, RequestActionDto dto) {
        ApprovalRequest request = findActiveRequestOrThrow(id);
        ensureNotArchived(request);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ConflictException("Only PENDING requests can be escalated");
        }

        DecisionActor actor = resolveSystemOrAdminActor(dto != null ? dto.actorUserId() : null);
        Instant now = Instant.now();

        SlaInfo sla = request.getSla();
        if (sla == null) {
            sla = new SlaInfo(now, true, now);
        } else {
            sla.setBreached(true);
            sla.setBreachedAt(now);
        }

        request.setStatus(RequestStatus.ESCALATED);
        request.setEscalatedAt(now);
        request.setSla(sla);
        request.setUpdatedAt(now);
        request.setVersion(request.getVersion() + 1);
        request.getHistory().add(new HistoryEntry(
                "ESCALATED",
                RequestStatus.PENDING,
                RequestStatus.ESCALATED,
                actor,
                dto != null && trimToNull(dto.remarks()) != null
                        ? dto.remarks().trim()
                        : "SLA exceeded: escalated for admin decision",
                now
        ));

        return RequestResponseDto.from(requestRepository.save(request));
    }

    public RequestResponseDto reassignReviewer(String id, ReassignReviewerDto dto) {
        ApprovalRequest request = findActiveRequestOrThrow(id);
        ensureNotArchived(request);
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ConflictException("Only PENDING requests can be reassigned");
        }

        User admin = userService.findActiveUserOrThrow(dto.adminUserId(), "Admin");
        if (admin.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only an ADMIN can reassign reviewers");
        }

        User newReviewer = userService.findActiveUserOrThrow(dto.reviewerUserId(), "Reviewer");
        if (newReviewer.getRole() != Role.REVIEWER) {
            throw new BadRequestException("Assigned user must have REVIEWER role");
        }

        request.setAssignedReviewer(new UserSnapshot(newReviewer.getId(), newReviewer.getName()));
        request.setUpdatedAt(Instant.now());
        request.setVersion(request.getVersion() + 1);

        return RequestResponseDto.from(requestRepository.save(request));
    }

    public RequestResponseDto close(String id, RequestActionDto dto) {
        ApprovalRequest request = findActiveRequestOrThrow(id);
        ensureNotArchived(request);
        RequestStatus current = request.getStatus();
        if (current != RequestStatus.APPROVED && current != RequestStatus.REJECTED) {
            throw new ConflictException("Only APPROVED or REJECTED requests can be closed");
        }

        DecisionActor actor = resolveSystemOrAdminActor(dto != null ? dto.actorUserId() : null);
        Instant now = Instant.now();

        request.setStatus(RequestStatus.CLOSED);
        request.setClosedAt(now);
        request.setUpdatedAt(now);
        request.setVersion(request.getVersion() + 1);
        request.getHistory().add(new HistoryEntry(
                "CLOSED",
                current,
                RequestStatus.CLOSED,
                actor,
                dto != null ? trimToNull(dto.remarks()) : null,
                now
        ));

        return RequestResponseDto.from(requestRepository.save(request));
    }

    public RequestResponseDto archive(String id, RequestActionDto dto) {
        ApprovalRequest request = findActiveRequestOrThrow(id);
        ensureNotArchived(request);
        if (request.getStatus() != RequestStatus.CLOSED) {
            throw new ConflictException("Only CLOSED requests can be archived");
        }

        DecisionActor actor = resolveSystemOrAdminActor(dto != null ? dto.actorUserId() : null);
        Instant now = Instant.now();

        request.setArchived(true);
        request.setArchivedAt(now);
        request.setUpdatedAt(now);
        request.setVersion(request.getVersion() + 1);
        request.getHistory().add(new HistoryEntry(
                "ARCHIVED",
                RequestStatus.CLOSED,
                RequestStatus.CLOSED,
                actor,
                dto != null ? trimToNull(dto.remarks()) : null,
                now
        ));

        return RequestResponseDto.from(requestRepository.save(request));
    }

    public void softDelete(String id, String actorUserId) {
        ApprovalRequest request = findActiveRequestOrThrow(id);
        ensureNotArchived(request);
        if (request.getStatus() != RequestStatus.DRAFT) {
            throw new ConflictException("Only DRAFT requests can be deleted");
        }

        if (actorUserId != null && !actorUserId.isBlank()) {
            User actor = userService.findActiveUserOrThrow(actorUserId, "User");
            ensureOwnerOrAdmin(request, actor, "Only the creator or an ADMIN can delete this draft");
        }

        Instant now = Instant.now();
        request.setDeleted(true);
        request.setDeletedAt(now);
        request.setUpdatedAt(now);
        request.setVersion(request.getVersion() + 1);
        requestRepository.save(request);
    }

    private RequestResponseDto decide(String id, RequestDecisionDto dto, RequestStatus targetStatus) {
        ApprovalRequest request = findActiveRequestOrThrow(id);
        ensureNotArchived(request);

        User actor = userService.findActiveUserOrThrow(dto.reviewerUserId(), "Reviewer");
        if (actor.getRole() == Role.USER) {
            throw new ForbiddenException("Users with USER role cannot approve or reject requests");
        }

        RequestStatus currentStatus = request.getStatus();
        if (currentStatus == RequestStatus.PENDING) {
            if (actor.getRole() == Role.REVIEWER
                    && request.getAssignedReviewer() != null
                    && !actor.getId().equals(request.getAssignedReviewer().getUserId())) {
                throw new ForbiddenException("Request is assigned to a different reviewer");
            }
        } else if (currentStatus == RequestStatus.ESCALATED) {
            if (actor.getRole() != Role.ADMIN) {
                throw new ForbiddenException("Only an ADMIN can decide an ESCALATED request");
            }
        } else {
            throw new ConflictException("Request cannot be decided from status: " + currentStatus);
        }

        Instant now = Instant.now();
        String cleanReason = trimToNull(dto.reason());
        DecisionActor actorSnapshot = toDecisionActor(actor);

        request.setStatus(targetStatus);
        request.setDecision(new Decision(targetStatus.name(), actorSnapshot, cleanReason, now));
        request.setUpdatedAt(now);
        request.setVersion(request.getVersion() + 1);
        request.getHistory().add(new HistoryEntry(
                targetStatus.name(),
                currentStatus,
                targetStatus,
                actorSnapshot,
                cleanReason,
                now
        ));

        ApprovalRequest saved = requestRepository.save(request);

        if (request.getCreatedBy() != null && request.getCreatedBy().getUserId() != null) {
            userRepository.findById(request.getCreatedBy().getUserId()).ifPresent(creator -> {
                creator.setActiveRequestCount(Math.max(0, creator.getActiveRequestCount() - 1));
                creator.setUpdatedAt(now);
                userRepository.save(creator);
            });
        }

        return RequestResponseDto.from(saved);
    }

    private User resolveReviewer(String requestedReviewerId) {
        if (requestedReviewerId != null && !requestedReviewerId.isBlank()) {
            User reviewer = userService.findActiveUserOrThrow(requestedReviewerId, "Reviewer");
            if (reviewer.getRole() != Role.REVIEWER && reviewer.getRole() != Role.ADMIN) {
                throw new BadRequestException("Assigned reviewer must have REVIEWER or ADMIN role");
            }
            return reviewer;
        }

        List<User> reviewers = userRepository.findByRoleAndActiveTrue(Role.REVIEWER);
        if (reviewers.isEmpty()) {
            throw new ConflictException("No active reviewer available for assignment");
        }

        return reviewers.stream()
                .min(Comparator.comparingLong(r ->
                        requestRepository.countByAssignedReviewerUserIdAndStatusAndDeletedFalse(
                                r.getId(), RequestStatus.PENDING)))
                .orElse(reviewers.get(0));
    }

    private DecisionActor resolveSystemOrAdminActor(String actorUserId) {
        if (actorUserId == null || actorUserId.isBlank()) {
            return new DecisionActor(null, "System", "SYSTEM");
        }
        User actor = userService.findActiveUserOrThrow(actorUserId, "Actor");
        if (actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only an ADMIN can perform this action");
        }
        return toDecisionActor(actor);
    }

    private ApprovalRequest findActiveRequestOrThrow(String id) {
        return requestRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
    }

    private void ensureNotArchived(ApprovalRequest request) {
        if (request.isArchived()) {
            throw new ConflictException("Archived requests are read-only");
        }
    }

    private void ensureOwnerOrAdmin(ApprovalRequest request, User actor, String message) {
        boolean isAdmin = actor.getRole() == Role.ADMIN;
        boolean isOwner = request.getCreatedBy() != null
                && actor.getId().equals(request.getCreatedBy().getUserId());
        if (!isAdmin && !isOwner) {
            throw new ForbiddenException(message);
        }
    }

    private DecisionActor toDecisionActor(User user) {
        return new DecisionActor(user.getId(), user.getName(), user.getRole().name());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
