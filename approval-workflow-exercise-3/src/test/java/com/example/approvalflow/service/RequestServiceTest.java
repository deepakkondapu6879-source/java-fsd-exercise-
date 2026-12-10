package com.example.approvalflow.service;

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
import com.example.approvalflow.model.ApprovalRequest.UserSnapshot;
import com.example.approvalflow.model.User;
import com.example.approvalflow.repository.RequestRepository;
import com.example.approvalflow.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RequestNumberService requestNumberService;

    @Mock
    private MongoTemplate mongoTemplate;

    private RequestService requestService;

    private User asha;
    private User ravi;
    private User meena;
    private User priya;
    private User sureshInactive;

    @BeforeEach
    void setUp() {
        UserService userService = new UserService(userRepository, new BCryptPasswordEncoder());
        requestService = new RequestService(requestRepository, userRepository, userService, requestNumberService, mongoTemplate);

        asha = user("6744b0a1f1a2b3c4d5e6f004", "Asha Nair", Role.USER, true);
        ravi = user("6744b0a1f1a2b3c4d5e6f002", "Ravi Kumar", Role.REVIEWER, true);
        meena = user("6744b0a1f1a2b3c4d5e6f003", "Meena Iyer", Role.REVIEWER, true);
        priya = user("6744b0a1f1a2b3c4d5e6f001", "Priya Sharma", Role.ADMIN, true);
        sureshInactive = user("6744b0a1f1a2b3c4d5e6f007", "Suresh Babu", Role.USER, false);
    }

    @Test
    void create_validCreator_createsDraftWithHistory() {
        CreateRequestDto dto = new CreateRequestDto(
                "New monitor for design team",
                "A 27-inch monitor for the design workstation.",
                RequestCategory.IT,
                RequestPriority.MEDIUM,
                asha.getId()
        );
        when(userRepository.findById(asha.getId())).thenReturn(Optional.of(asha));
        when(requestNumberService.next()).thenReturn("REQ-2026-000014");
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(inv -> {
            ApprovalRequest r = inv.getArgument(0);
            r.setId("req-14");
            return r;
        });

        RequestResponseDto response = requestService.create(dto);

        assertEquals("REQ-2026-000014", response.requestNo());
        assertEquals(RequestStatus.DRAFT, response.status());
        assertEquals("Asha Nair", response.createdBy().getName());
        assertEquals(1, response.history().size());
        assertEquals("CREATED", response.history().get(0).getAction());
    }

    @Test
    void create_inactiveCreator_throwsBadRequest() {
        CreateRequestDto dto = new CreateRequestDto(
                "Monitor", "Description", RequestCategory.IT, RequestPriority.LOW, sureshInactive.getId());
        when(userRepository.findById(sureshInactive.getId())).thenReturn(Optional.of(sureshInactive));

        assertThrows(BadRequestException.class, () -> requestService.create(dto));
    }

    @Test
    void create_unknownCreator_throwsNotFound() {
        CreateRequestDto dto = new CreateRequestDto(
                "Monitor", "Description", RequestCategory.IT, RequestPriority.LOW, "unknown-id");
        when(userRepository.findById("unknown-id")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> requestService.create(dto));
    }

    @Test
    void submit_draftRequest_assignsLeastLoadedReviewerAndStartsSla() {
        ApprovalRequest draft = request("req-4", RequestStatus.DRAFT, asha, null);
        when(requestRepository.findByIdAndDeletedFalse("req-4")).thenReturn(Optional.of(draft));
        when(userRepository.findById(asha.getId())).thenReturn(Optional.of(asha));
        when(userRepository.findByRoleAndActiveTrue(Role.REVIEWER)).thenReturn(List.of(ravi, meena));
        when(requestRepository.countByAssignedReviewerUserIdAndStatusAndDeletedFalse(ravi.getId(), RequestStatus.PENDING)).thenReturn(3L);
        when(requestRepository.countByAssignedReviewerUserIdAndStatusAndDeletedFalse(meena.getId(), RequestStatus.PENDING)).thenReturn(1L);
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        RequestResponseDto submitted = requestService.submit("req-4", null);

        assertEquals(RequestStatus.PENDING, submitted.status());
        assertEquals(meena.getId(), submitted.assignedReviewer().getUserId());
        assertNotNull(submitted.sla());
        assertFalse(submitted.sla().isBreached());
        assertEquals(1, asha.getActiveRequestCount());
    }

    @Test
    void approve_pendingByAssignedReviewer_approvesAndDecrementsCounter() {
        asha.setActiveRequestCount(1);
        ApprovalRequest pending = request("req-3", RequestStatus.PENDING, asha, ravi);
        when(requestRepository.findByIdAndDeletedFalse("req-3")).thenReturn(Optional.of(pending));
        when(userRepository.findById(ravi.getId())).thenReturn(Optional.of(ravi));
        when(userRepository.findById(asha.getId())).thenReturn(Optional.of(asha));
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        RequestResponseDto approved = requestService.approve("req-3", new RequestDecisionDto(ravi.getId(), "Budget approved"));

        assertEquals(RequestStatus.APPROVED, approved.status());
        assertEquals("APPROVED", approved.decision().getOutcome());
        assertEquals(0, asha.getActiveRequestCount());
    }

    @Test
    void approve_byStandardUser_throwsForbidden() {
        ApprovalRequest pending = request("req-3", RequestStatus.PENDING, asha, ravi);
        when(requestRepository.findByIdAndDeletedFalse("req-3")).thenReturn(Optional.of(pending));
        when(userRepository.findById(asha.getId())).thenReturn(Optional.of(asha));

        assertThrows(ForbiddenException.class,
                () -> requestService.approve("req-3", new RequestDecisionDto(asha.getId(), "Self approve")));
    }

    @Test
    void approve_escalatedByReviewer_throwsForbidden_whileAdminSucceeds() {
        ApprovalRequest escalated = request("req-5", RequestStatus.ESCALATED, asha, meena);
        when(requestRepository.findByIdAndDeletedFalse("req-5")).thenReturn(Optional.of(escalated));
        when(userRepository.findById(meena.getId())).thenReturn(Optional.of(meena));

        assertThrows(ForbiddenException.class,
                () -> requestService.approve("req-5", new RequestDecisionDto(meena.getId(), "Try approve")));

        when(userRepository.findById(priya.getId())).thenReturn(Optional.of(priya));
        when(userRepository.findById(asha.getId())).thenReturn(Optional.of(asha));
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        RequestResponseDto approved = requestService.approve("req-5", new RequestDecisionDto(priya.getId(), "Admin override"));
        assertEquals(RequestStatus.APPROVED, approved.status());
    }

    @Test
    void approve_draftRequest_throwsConflict() {
        ApprovalRequest draft = request("req-4", RequestStatus.DRAFT, asha, null);
        when(requestRepository.findByIdAndDeletedFalse("req-4")).thenReturn(Optional.of(draft));
        when(userRepository.findById(ravi.getId())).thenReturn(Optional.of(ravi));

        assertThrows(ConflictException.class,
                () -> requestService.approve("req-4", new RequestDecisionDto(ravi.getId(), "Too early")));
    }

    @Test
    void reject_withoutReason_throwsBadRequest() {
        assertThrows(BadRequestException.class,
                () -> requestService.reject("req-3", new RequestDecisionDto(ravi.getId(), "   ")));
    }

    @Test
    void escalate_close_and_archive_fullLifecycle() {
        ApprovalRequest pending = request("req-9", RequestStatus.PENDING, asha, meena);
        when(requestRepository.findByIdAndDeletedFalse("req-9")).thenReturn(Optional.of(pending));
        when(requestRepository.save(any(ApprovalRequest.class))).thenAnswer(inv -> inv.getArgument(0));

        RequestResponseDto escalated = requestService.escalate("req-9", null);
        assertEquals(RequestStatus.ESCALATED, escalated.status());
        assertTrue(escalated.sla().isBreached());

        when(userRepository.findById(priya.getId())).thenReturn(Optional.of(priya));
        when(userRepository.findById(asha.getId())).thenReturn(Optional.of(asha));
        requestService.reject("req-9", new RequestDecisionDto(priya.getId(), "Exceeds budget"));

        RequestResponseDto closed = requestService.close("req-9", new RequestActionDto(priya.getId(), "Closing"));
        assertEquals(RequestStatus.CLOSED, closed.status());

        RequestResponseDto archived = requestService.archive("req-9", new RequestActionDto(priya.getId(), "Archiving"));
        assertTrue(archived.archived());
    }

    @Test
    void softDelete_draftRequest_marksDeleted() {
        ApprovalRequest draft = request("req-7", RequestStatus.DRAFT, asha, null);
        when(requestRepository.findByIdAndDeletedFalse("req-7")).thenReturn(Optional.of(draft));
        when(userRepository.findById(asha.getId())).thenReturn(Optional.of(asha));

        requestService.softDelete("req-7", asha.getId());

        assertTrue(draft.isDeleted());
        assertNotNull(draft.getDeletedAt());
        verify(requestRepository).save(draft);
    }

    private User user(String id, String name, Role role, boolean active) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(name.toLowerCase().replace(" ", "") + "@approvalflow.test");
        user.setRole(role);
        user.setActive(active);
        return user;
    }

    private ApprovalRequest request(String id, RequestStatus status, User creator, User reviewer) {
        ApprovalRequest req = new ApprovalRequest();
        req.setId(id);
        req.setRequestNo("REQ-2026-000001");
        req.setTitle("Test Request");
        req.setDescription("Test Description");
        req.setCategory(RequestCategory.IT);
        req.setPriority(RequestPriority.MEDIUM);
        req.setStatus(status);
        req.setCreatedBy(new UserSnapshot(creator.getId(), creator.getName()));
        if (reviewer != null) {
            req.setAssignedReviewer(new UserSnapshot(reviewer.getId(), reviewer.getName()));
        }
        return req;
    }
}
