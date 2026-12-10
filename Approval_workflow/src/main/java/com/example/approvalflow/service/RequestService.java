package com.example.approvalflow.service;

import com.example.approvalflow.dto.ActionDto;
import com.example.approvalflow.dto.CreateRequestDto;
import com.example.approvalflow.dto.RequestDecisionDto;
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
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

/**
 * Workflow rules:
 *
 *   DRAFT --submit--> PENDING --approve--> APPROVED --close--> CLOSED --archive--> (archived)
 *                        |  \--reject---> REJECTED --close-->/
 *                        |--escalate (only after SLA due)--> ESCALATED --approve/reject--> ...
 *
 * Authorization (no login layer is part of the guide, so the acting user's id is sent in the
 * request body and checked here):
 *   - submit:  creator or ADMIN
 *   - approve/reject: REVIEWER or ADMIN, active, not the creator; a REVIEWER must be the
 *     assigned reviewer; reject requires a reason
 *   - escalate: REVIEWER or ADMIN
 *   - close / archive: creator or ADMIN
 *   - delete (soft): creator while DRAFT, or ADMIN; never while PENDING/ESCALATED
 */
@Service
public class RequestService {

    private static final int MAX_PAGE_SIZE = 100;

    private final RequestRepository requestRepository;
    private final UserService userService;
    private final RequestNumberService requestNumberService;
    private final MongoTemplate mongoTemplate;

    public RequestService(RequestRepository requestRepository, UserService userService,
                          RequestNumberService requestNumberService, MongoTemplate mongoTemplate) {
        this.requestRepository = requestRepository;
        this.userService = userService;
        this.requestNumberService = requestNumberService;
        this.mongoTemplate = mongoTemplate;
    }

    // ------------------------------------------------------------------ queries

    /** Soft-deleted requests are filtered out; archived ones only when asked for. */
    public Page<ApprovalRequest> search(RequestStatus status, RequestCategory category,
                                        RequestPriority priority, boolean includeArchived,
                                        int page, int size) {
        if (page < 0) throw new BadRequestException("page must be >= 0");
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        Query query = new Query(Criteria.where("deleted").ne(true));
        if (!includeArchived) query.addCriteria(Criteria.where("archived").ne(true));
        if (status != null) query.addCriteria(Criteria.where("status").is(status));
        if (category != null) query.addCriteria(Criteria.where("category").is(category));
        if (priority != null) query.addCriteria(Criteria.where("priority").is(priority));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        List<ApprovalRequest> content = mongoTemplate.find(Query.of(query).with(pageable), ApprovalRequest.class);
        return PageableExecutionUtils.getPage(content, pageable,
                () -> mongoTemplate.count(Query.of(query).limit(-1).skip(-1), ApprovalRequest.class));
    }

    public ApprovalRequest getById(String id) {
        return getActive(id);
    }

    public List<ApprovalRequest> findByUser(String userId) {
        userService.getUser(userId);   // 404 if the user does not exist
        return requestRepository.findByCreatedByUserIdAndDeletedFalse(userId);
    }

    // ------------------------------------------------------------------ commands

    public ApprovalRequest create(CreateRequestDto dto) {
        User creator = userService.requireActiveUser(dto.createdByUserId(), "Creator");
        Instant now = Instant.now();

        ApprovalRequest r = new ApprovalRequest();
        r.setTitle(dto.title().trim());
        r.setDescription(dto.description().trim());
        r.setCategory(dto.category());
        r.setPriority(dto.priority());
        r.setStatus(RequestStatus.DRAFT);
        r.setCreatedBy(new UserSnapshot(creator.getId(), creator.getName()));
        r.setCreatedAt(now);
        r.setUpdatedAt(now);
        r.getHistory().add(new HistoryEntry("CREATED", null, RequestStatus.DRAFT,
                actor(creator), "Request created", now));
        return saveWithNewNumber(r);
    }

    public ApprovalRequest submit(String id, ActionDto dto) {
        ApprovalRequest r = getActive(id);
        User actor = userService.requireActiveUser(dto.actorUserId(), "User");
        requireCreatorOrAdmin(r, actor, "submit");
        requireStatus(r, "submitted", RequestStatus.DRAFT);

        User reviewer = userService.pickReviewer(r.getCreatedBy().userId());
        Instant now = Instant.now();
        r.setStatus(RequestStatus.PENDING);
        r.setSubmittedAt(now);
        r.setAssignedReviewer(new UserSnapshot(reviewer.getId(), reviewer.getName()));
        r.setSla(new SlaInfo(now.plus(r.getPriority().slaWindow()), false, null));
        move(r, "SUBMITTED", RequestStatus.DRAFT, RequestStatus.PENDING, actor, dto.remarks(), now);

        ApprovalRequest saved = requestRepository.save(r);
        userService.adjustActiveRequestCount(r.getCreatedBy().userId(), +1);
        return saved;
    }

    public ApprovalRequest approve(String id, RequestDecisionDto dto) {
        return decide(id, dto, true);
    }

    public ApprovalRequest reject(String id, RequestDecisionDto dto) {
        return decide(id, dto, false);
    }

    public ApprovalRequest escalate(String id, ActionDto dto) {
        ApprovalRequest r = getActive(id);
        User actor = userService.requireActiveUser(dto.actorUserId(), "User");
        if (actor.getRole() == Role.USER) {
            throw new ForbiddenException("Only a reviewer or admin can escalate a request");
        }
        requireStatus(r, "escalated", RequestStatus.PENDING);

        Instant now = Instant.now();
        SlaInfo sla = r.getSla();
        if (sla == null || sla.dueAt() == null || now.isBefore(sla.dueAt())) {
            throw new ConflictException("Request cannot be escalated before its SLA due time");
        }
        r.setSla(new SlaInfo(sla.dueAt(), true, now));
        r.setStatus(RequestStatus.ESCALATED);
        r.setEscalatedAt(now);
        move(r, "ESCALATED", RequestStatus.PENDING, RequestStatus.ESCALATED, actor,
                blankToDefault(dto.remarks(), "SLA breached"), now);
        return requestRepository.save(r);
    }

    public ApprovalRequest close(String id, ActionDto dto) {
        ApprovalRequest r = getActive(id);
        User actor = userService.requireActiveUser(dto.actorUserId(), "User");
        requireCreatorOrAdmin(r, actor, "close");
        requireStatus(r, "closed", RequestStatus.APPROVED, RequestStatus.REJECTED);

        Instant now = Instant.now();
        RequestStatus from = r.getStatus();
        r.setStatus(RequestStatus.CLOSED);
        r.setClosedAt(now);
        move(r, "CLOSED", from, RequestStatus.CLOSED, actor, dto.remarks(), now);
        return requestRepository.save(r);
    }

    public ApprovalRequest archive(String id, ActionDto dto) {
        ApprovalRequest r = getActive(id);
        User actor = userService.requireActiveUser(dto.actorUserId(), "User");
        requireCreatorOrAdmin(r, actor, "archive");
        requireStatus(r, "archived", RequestStatus.CLOSED);
        if (r.isArchived()) throw new ConflictException("Request is already archived");

        Instant now = Instant.now();
        r.setArchived(true);
        r.setArchivedAt(now);
        move(r, "ARCHIVED", RequestStatus.CLOSED, RequestStatus.CLOSED, actor, dto.remarks(), now);
        return requestRepository.save(r);
    }

    /** Soft delete: the document stays in MongoDB with deleted=true. */
    public void softDelete(String id, String actorUserId) {
        ApprovalRequest r = getActive(id);
        User actor = userService.requireActiveUser(actorUserId, "User");
        boolean admin = actor.getRole() == Role.ADMIN;
        boolean creator = actor.getId().equals(r.getCreatedBy().userId());

        if (!admin && !(creator && r.getStatus() == RequestStatus.DRAFT)) {
            throw new ForbiddenException("Only an admin, or the creator of a DRAFT, can delete a request");
        }
        if (r.getStatus() == RequestStatus.PENDING || r.getStatus() == RequestStatus.ESCALATED) {
            throw new ConflictException("A request under review cannot be deleted");
        }
        Instant now = Instant.now();
        r.setDeleted(true);
        r.setDeletedAt(now);
        move(r, "DELETED", r.getStatus(), r.getStatus(), actor, "Soft deleted", now);
        requestRepository.save(r);
    }

    // ------------------------------------------------------------------ helpers

    private ApprovalRequest decide(String id, RequestDecisionDto dto, boolean approve) {
        ApprovalRequest r = getActive(id);
        User reviewer = userService.requireActiveUser(dto.reviewerUserId(), "Reviewer");

        if (reviewer.getRole() == Role.USER) {
            throw new ForbiddenException("Only a reviewer or admin can approve or reject requests");
        }
        if (reviewer.getId().equals(r.getCreatedBy().userId())) {
            throw new ForbiddenException("You cannot decide your own request");
        }
        UserSnapshot assigned = r.getAssignedReviewer();
        if (reviewer.getRole() == Role.REVIEWER && assigned != null
                && !assigned.userId().equals(reviewer.getId())) {
            throw new ForbiddenException("This request is assigned to another reviewer");
        }
        requireStatus(r, approve ? "approved" : "rejected", RequestStatus.PENDING, RequestStatus.ESCALATED);
        if (!approve && (dto.reason() == null || dto.reason().isBlank())) {
            throw new BadRequestException("A reason is required to reject a request");
        }

        Instant now = Instant.now();
        RequestStatus from = r.getStatus();
        RequestStatus to = approve ? RequestStatus.APPROVED : RequestStatus.REJECTED;
        String reason = dto.reason() == null ? null : dto.reason().trim();

        r.setStatus(to);
        r.setDecision(new Decision(to.name(), actor(reviewer), reason, now));
        move(r, to.name(), from, to, reviewer, reason, now);

        ApprovalRequest saved = requestRepository.save(r);
        userService.adjustActiveRequestCount(r.getCreatedBy().userId(), -1);
        return saved;
    }

    private ApprovalRequest getActive(String id) {
        return requestRepository.findById(id)
                .filter(r -> !r.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Request not found: " + id));
    }

    private void requireStatus(ApprovalRequest r, String verb, RequestStatus... allowed) {
        for (RequestStatus s : allowed) {
            if (r.getStatus() == s) return;
        }
        throw new ConflictException("Request " + r.getRequestNo() + " is " + r.getStatus()
                + " and cannot be " + verb);
    }

    private void requireCreatorOrAdmin(ApprovalRequest r, User actor, String verb) {
        boolean creator = actor.getId().equals(r.getCreatedBy().userId());
        if (!creator && actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only the creator or an admin can " + verb + " this request");
        }
    }

    /** Appends a history entry and touches updatedAt. */
    private void move(ApprovalRequest r, String action, RequestStatus from, RequestStatus to,
                      User by, String remarks, Instant at) {
        r.getHistory().add(new HistoryEntry(action, from, to, actor(by), remarks, at));
        r.setUpdatedAt(at);
    }

    private DecisionActor actor(User u) {
        return new DecisionActor(u.getId(), u.getName(), u.getRole().name());
    }

    private String blankToDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    /** Retries with a freshly seeded counter if another instance already used the number. */
    private ApprovalRequest saveWithNewNumber(ApprovalRequest r) {
        for (int attempt = 0; ; attempt++) {
            r.setRequestNo(requestNumberService.next());
            try {
                return requestRepository.save(r);
            } catch (DuplicateKeyException e) {
                if (attempt >= 2) throw e;
                requestNumberService.reset();
                r.setId(null);        // a failed insert may leave these set, which would turn
                r.setVersion(null);   // the retry into an update instead of an insert
            }
        }
    }
}
