package com.training.approvalworkflow.mapper;

import com.training.approvalworkflow.dto.DecisionResponseDto;
import com.training.approvalworkflow.dto.HistoryEntryResponseDto;
import com.training.approvalworkflow.dto.RequestActorDto;
import com.training.approvalworkflow.dto.RequestResponseDto;
import com.training.approvalworkflow.dto.SlaResponseDto;
import com.training.approvalworkflow.dto.UserResponseDto;
import com.training.approvalworkflow.model.ApprovalRequest;
import com.training.approvalworkflow.model.User;
import java.util.List;
import java.util.Objects;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static UserResponseDto user(User u) {
        return new UserResponseDto(
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getRole(),
                Boolean.TRUE.equals(u.getActive()),
                Objects.requireNonNullElse(u.getActiveRequestCount(), 0));
    }

    public static RequestResponseDto request(ApprovalRequest r) {
        List<HistoryEntryResponseDto> history = r.getHistory() == null
                ? List.of()
                : r.getHistory().stream()
                        .map(h -> new HistoryEntryResponseDto(
                                h.getAction(),
                                h.getFromStatus(),
                                h.getToStatus(),
                                actor(h.getPerformedBy()),
                                h.getRemarks(),
                                h.getAt()))
                        .toList();

        SlaResponseDto sla = r.getSla() == null
                ? null
                : new SlaResponseDto(r.getSla().getDueAt(), r.getSla().getBreached(), r.getSla().getBreachedAt());

        DecisionResponseDto decision = r.getDecision() == null
                ? null
                : new DecisionResponseDto(
                        r.getDecision().getOutcome(),
                        actor(r.getDecision().getBy()),
                        r.getDecision().getReason(),
                        r.getDecision().getAt());

        return new RequestResponseDto(
                r.getId(),
                r.getRequestNo(),
                r.getTitle(),
                r.getDescription(),
                r.getCategory(),
                r.getPriority(),
                r.getStatus(),
                actor(r.getCreatedBy()),
                actor(r.getAssignedReviewer()),
                r.getSubmittedAt(),
                sla,
                r.getEscalatedAt(),
                decision,
                r.getClosedAt(),
                r.getArchived(),
                r.getArchivedAt(),
                r.getDeleted(),
                r.getDeletedAt(),
                history,
                r.getCreatedAt(),
                r.getUpdatedAt(),
                r.getVersion());
    }

    private static RequestActorDto actor(ApprovalRequest.UserSnapshot s) {
        return s == null ? null : new RequestActorDto(s.getUserId(), s.getName(), null);
    }

    private static RequestActorDto actor(ApprovalRequest.DecisionActor a) {
        return a == null ? null : new RequestActorDto(a.getUserId(), a.getName(), a.getRole());
    }
}
