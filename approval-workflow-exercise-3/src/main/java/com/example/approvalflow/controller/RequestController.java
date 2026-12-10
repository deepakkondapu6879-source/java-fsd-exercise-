package com.example.approvalflow.controller;

import com.example.approvalflow.common.ApiResponse;
import com.example.approvalflow.common.PagedResponse;
import com.example.approvalflow.dto.*;
import com.example.approvalflow.enums.RequestCategory;
import com.example.approvalflow.enums.RequestPriority;
import com.example.approvalflow.enums.RequestStatus;
import com.example.approvalflow.service.RequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
@Tag(name = "Approval Requests", description = "Create, submit, review, escalate, close, and archive requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @Operation(summary = "Create a new DRAFT approval request")
    @PostMapping
    public ResponseEntity<ApiResponse<RequestResponseDto>> create(@Valid @RequestBody CreateRequestDto dto) {
        RequestResponseDto created = requestService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Request created", created));
    }

    @Operation(summary = "List, filter, and paginate non-deleted requests")
    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<RequestResponseDto>>> list(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) RequestPriority priority,
            @RequestParam(required = false) RequestCategory category,
            @RequestParam(required = false) Boolean archived,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(ApiResponse.success(
                "Requests fetched successfully",
                requestService.list(status, priority, category, archived, page, size, sortBy, direction)
        ));
    }

    @Operation(summary = "Get a request by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RequestResponseDto>> getById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Request fetched successfully",
                requestService.getById(id)
        ));
    }

    @Operation(summary = "List non-deleted requests created by a user")
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<List<RequestResponseDto>>> getByUser(@PathVariable String userId) {
        return ResponseEntity.ok(ApiResponse.success(
                "User requests fetched successfully",
                requestService.getByUser(userId)
        ));
    }

    @Operation(summary = "List non-deleted requests assigned to a reviewer")
    @GetMapping("/by-reviewer/{reviewerId}")
    public ResponseEntity<ApiResponse<List<RequestResponseDto>>> getByReviewer(
            @PathVariable String reviewerId,
            @RequestParam(required = false) RequestStatus status) {
        return ResponseEntity.ok(ApiResponse.success(
                "Reviewer requests fetched successfully",
                requestService.getByReviewer(reviewerId, status)
        ));
    }

    @Operation(summary = "Update a DRAFT request")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RequestResponseDto>> updateDraft(
            @PathVariable String id,
            @Valid @RequestBody UpdateRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Request updated",
                requestService.updateDraft(id, dto)
        ));
    }

    @Operation(summary = "Submit a DRAFT request for approval")
    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<RequestResponseDto>> submit(
            @PathVariable String id,
            @Valid @RequestBody(required = false) SubmitRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Request submitted",
                requestService.submit(id, dto)
        ));
    }

    @Operation(summary = "Approve a PENDING or ESCALATED request")
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<RequestResponseDto>> approve(
            @PathVariable String id,
            @Valid @RequestBody RequestDecisionDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Request approved",
                requestService.approve(id, dto)
        ));
    }

    @Operation(summary = "Reject a PENDING or ESCALATED request")
    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<RequestResponseDto>> reject(
            @PathVariable String id,
            @Valid @RequestBody RequestDecisionDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Request rejected",
                requestService.reject(id, dto)
        ));
    }

    @Operation(summary = "Escalate a PENDING request on SLA breach")
    @PostMapping("/{id}/escalate")
    public ResponseEntity<ApiResponse<RequestResponseDto>> escalate(
            @PathVariable String id,
            @Valid @RequestBody(required = false) RequestActionDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Request escalated",
                requestService.escalate(id, dto)
        ));
    }

    @Operation(summary = "Reassign reviewer for a PENDING request (ADMIN only)")
    @PatchMapping("/{id}/reviewer")
    public ResponseEntity<ApiResponse<RequestResponseDto>> reassignReviewer(
            @PathVariable String id,
            @Valid @RequestBody ReassignReviewerDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Reviewer reassigned",
                requestService.reassignReviewer(id, dto)
        ));
    }

    @Operation(summary = "Close an APPROVED or REJECTED request")
    @PostMapping("/{id}/close")
    public ResponseEntity<ApiResponse<RequestResponseDto>> close(
            @PathVariable String id,
            @Valid @RequestBody(required = false) RequestActionDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Request closed",
                requestService.close(id, dto)
        ));
    }

    @Operation(summary = "Archive a CLOSED request")
    @PostMapping("/{id}/archive")
    public ResponseEntity<ApiResponse<RequestResponseDto>> archive(
            @PathVariable String id,
            @Valid @RequestBody(required = false) RequestActionDto dto) {
        return ResponseEntity.ok(ApiResponse.success(
                "Request archived",
                requestService.archive(id, dto)
        ));
    }

    @Operation(summary = "Soft-delete a DRAFT request")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> softDelete(
            @PathVariable String id,
            @RequestParam(required = false) String actorUserId) {
        requestService.softDelete(id, actorUserId);
        return ResponseEntity.ok(ApiResponse.success("Request deleted", null));
    }
}
