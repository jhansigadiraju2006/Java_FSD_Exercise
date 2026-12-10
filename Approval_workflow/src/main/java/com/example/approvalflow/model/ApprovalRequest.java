package com.example.approvalflow.model;

import com.example.approvalflow.enums.RequestCategory;
import com.example.approvalflow.enums.RequestPriority;
import com.example.approvalflow.enums.RequestStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Collection 2: requests.
 * SLA, decision and history are embedded sub-documents, not separate collections.
 */
@Document(collection = "requests")
public class ApprovalRequest {

    // ----- embedded value types -----
    public record UserSnapshot(String userId, String name) { }

    public record SlaInfo(Instant dueAt, boolean breached, Instant breachedAt) { }

    public record DecisionActor(String userId, String name, String role) { }

    public record Decision(String outcome, DecisionActor by, String reason, Instant at) { }

    public record HistoryEntry(String action, RequestStatus fromStatus, RequestStatus toStatus,
                               DecisionActor performedBy, String remarks, Instant at) { }

    // ----- fields -----
    @Id
    private String id;
    @Indexed(unique = true)
    private String requestNo;
    private String title;
    private String description;
    private RequestCategory category;
    private RequestPriority priority;
    private RequestStatus status;
    private UserSnapshot createdBy;
    private UserSnapshot assignedReviewer;   // nullable
    private Instant submittedAt;             // nullable
    private SlaInfo sla;                     // nullable
    private Instant escalatedAt;             // nullable
    private Decision decision;               // nullable
    private Instant closedAt;                // nullable
    private boolean archived;
    private Instant archivedAt;
    private boolean deleted;
    private Instant deletedAt;
    private List<HistoryEntry> history = new ArrayList<>();
    private Instant createdAt;
    private Instant updatedAt;
    @Version
    private Integer version;

    public ApprovalRequest() { }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public RequestCategory getCategory() { return category; }
    public void setCategory(RequestCategory category) { this.category = category; }
    public RequestPriority getPriority() { return priority; }
    public void setPriority(RequestPriority priority) { this.priority = priority; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public UserSnapshot getCreatedBy() { return createdBy; }
    public void setCreatedBy(UserSnapshot createdBy) { this.createdBy = createdBy; }
    public UserSnapshot getAssignedReviewer() { return assignedReviewer; }
    public void setAssignedReviewer(UserSnapshot assignedReviewer) { this.assignedReviewer = assignedReviewer; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
    public SlaInfo getSla() { return sla; }
    public void setSla(SlaInfo sla) { this.sla = sla; }
    public Instant getEscalatedAt() { return escalatedAt; }
    public void setEscalatedAt(Instant escalatedAt) { this.escalatedAt = escalatedAt; }
    public Decision getDecision() { return decision; }
    public void setDecision(Decision decision) { this.decision = decision; }
    public Instant getClosedAt() { return closedAt; }
    public void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public Instant getArchivedAt() { return archivedAt; }
    public void setArchivedAt(Instant archivedAt) { this.archivedAt = archivedAt; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }
    public List<HistoryEntry> getHistory() { return history; }
    public void setHistory(List<HistoryEntry> history) { this.history = history == null ? new ArrayList<>() : history; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
}
