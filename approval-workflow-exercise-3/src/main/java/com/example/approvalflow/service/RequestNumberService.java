package com.example.approvalflow.service;

import com.example.approvalflow.model.ApprovalRequest;
import com.example.approvalflow.repository.RequestRepository;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Concurrency-safe unique request number generator (REQ-YYYY-NNNNNN)
 * without requiring an extra MongoDB collection.
 */
@Service
public class RequestNumberService {

    private static final Pattern REQUEST_NO_PATTERN = Pattern.compile("^REQ-(\\d{4})-(\\d+)$");

    private final RequestRepository requestRepository;
    private final AtomicLong sequence = new AtomicLong(0);
    private volatile boolean initialized = false;
    private volatile int seededYear = Year.now().getValue();

    public RequestNumberService(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    public String next() {
        int currentYear = Year.now().getValue();
        ensureInitialized(currentYear);

        String candidate;
        do {
            long nextVal = sequence.incrementAndGet();
            candidate = String.format("REQ-%d-%06d", currentYear, nextVal);
        } while (requestRepository.existsByRequestNo(candidate));

        return candidate;
    }

    private void ensureInitialized(int currentYear) {
        if (initialized && seededYear == currentYear) {
            return;
        }
        synchronized (this) {
            if (!initialized || seededYear != currentYear) {
                long maxSeq = requestRepository.findTopByOrderByRequestNoDesc()
                        .map(ApprovalRequest::getRequestNo)
                        .map(no -> extractSequenceForYear(no, currentYear))
                        .orElse(0L);
                sequence.set(maxSeq);
                seededYear = currentYear;
                initialized = true;
            }
        }
    }

    private long extractSequenceForYear(String requestNo, int targetYear) {
        if (requestNo == null) {
            return 0L;
        }
        Matcher matcher = REQUEST_NO_PATTERN.matcher(requestNo);
        if (!matcher.matches()) {
            return 0L;
        }
        int year = Integer.parseInt(matcher.group(1));
        if (year != targetYear) {
            return 0L;
        }
        return Long.parseLong(matcher.group(2));
    }
}
