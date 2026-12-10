package com.example.approvalflow.service;

import com.example.approvalflow.model.ApprovalRequest;
import com.example.approvalflow.repository.RequestRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RequestNumberServiceTest {

    @Mock
    private RequestRepository requestRepository;

    @Test
    void next_incrementsFromExistingMaxRequestNumber() {
        int year = Year.now().getValue();
        ApprovalRequest latest = new ApprovalRequest();
        latest.setRequestNo("REQ-" + year + "-000013");

        when(requestRepository.findTopByOrderByRequestNoDesc()).thenReturn(Optional.of(latest));
        when(requestRepository.existsByRequestNo(anyString())).thenReturn(false);

        RequestNumberService service = new RequestNumberService(requestRepository);

        assertEquals("REQ-" + year + "-000014", service.next());
        assertEquals("REQ-" + year + "-000015", service.next());
    }
}
