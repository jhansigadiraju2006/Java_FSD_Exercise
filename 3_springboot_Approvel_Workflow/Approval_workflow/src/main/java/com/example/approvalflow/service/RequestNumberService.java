package com.example.approvalflow.service;

import com.example.approvalflow.model.ApprovalRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Generates request numbers such as REQ-2026-000014 without a third collection.
 *
 * Each year's counter is an in-memory AtomicLong (thread-safe), seeded from the highest
 * requestNo already stored. The unique index on requests.requestNo is the final safety net:
 * if another application instance took the same number, the insert fails and
 * RequestService calls {@link #reset()} and retries with a re-seeded counter.
 */
@Component
public class RequestNumberService {

    private final MongoTemplate mongoTemplate;
    private final Map<Integer, AtomicLong> counters = new ConcurrentHashMap<>();

    public RequestNumberService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public String next() {
        int year = Year.now(ZoneOffset.UTC).getValue();
        long n = counters.computeIfAbsent(year, this::seed).incrementAndGet();
        return String.format("REQ-%d-%06d", year, n);
    }

    /** Forget cached counters so the next call re-reads the highest stored number. */
    public void reset() {
        counters.clear();
    }

    private AtomicLong seed(int year) {
        Query q = new Query(Criteria.where("requestNo").regex("^REQ-" + year + "-"))
                .with(Sort.by(Sort.Direction.DESC, "requestNo"))
                .limit(1);
        ApprovalRequest top = mongoTemplate.findOne(q, ApprovalRequest.class);
        long last = 0;
        if (top != null && top.getRequestNo() != null) {
            String no = top.getRequestNo();
            try {
                last = Long.parseLong(no.substring(no.lastIndexOf('-') + 1));
            } catch (NumberFormatException ignored) {
                last = 0;
            }
        }
        return new AtomicLong(last);
    }
}
