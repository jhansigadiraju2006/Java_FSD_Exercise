package com.example.approvalflow.controller;

import com.example.approvalflow.common.ApiResponse;
import com.example.approvalflow.dto.ActionDto;
import com.example.approvalflow.dto.CreateRequestDto;
import com.example.approvalflow.dto.PageResponse;
import com.example.approvalflow.dto.RequestDecisionDto;
import com.example.approvalflow.dto.RequestResponseDto;
import com.example.approvalflow.enums.RequestCategory;
import com.example.approvalflow.enums.RequestPriority;
import com.example.approvalflow.enums.RequestStatus;
import com.example.approvalflow.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RequestResponseDto>> create(@Valid @RequestBody CreateRequestDto dto) {
        var saved = requestService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Request created", RequestResponseDto.from(saved)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<RequestResponseDto>>> list(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) RequestCategory category,
            @RequestParam(required = false) RequestPriority priority,
            @RequestParam(defaultValue = "false") boolean includeArchived,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = requestService.search(status, category, priority, includeArchived, page, size);
        return ResponseEntity.ok(ApiResponse.success("Requests fetched",
                PageResponse.from(result, RequestResponseDto::from)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RequestResponseDto>> get(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Request fetched",
                RequestResponseDto.from(requestService.getById(id))));
    }

    @GetMapping("/by-user/{userId}")
    public ResponseEntity<ApiResponse<List<RequestResponseDto>>> byUser(@PathVariable String userId) {
        var list = requestService.findByUser(userId).stream().map(RequestResponseDto::from).toList();
        return ResponseEntity.ok(ApiResponse.success("User requests fetched", list));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ApiResponse<RequestResponseDto>> submit(
            @PathVariable String id, @Valid @RequestBody ActionDto dto) {
        return ok("Request submitted", requestService.submit(id, dto));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<RequestResponseDto>> approve(
            @PathVariable String id, @Valid @RequestBody RequestDecisionDto dto) {
        return ok("Request approved", requestService.approve(id, dto));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<RequestResponseDto>> reject(
            @PathVariable String id, @Valid @RequestBody RequestDecisionDto dto) {
        return ok("Request rejected", requestService.reject(id, dto));
    }

    @PostMapping("/{id}/escalate")
    public ResponseEntity<ApiResponse<RequestResponseDto>> escalate(
            @PathVariable String id, @Valid @RequestBody ActionDto dto) {
        return ok("Request escalated", requestService.escalate(id, dto));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<ApiResponse<RequestResponseDto>> close(
            @PathVariable String id, @Valid @RequestBody ActionDto dto) {
        return ok("Request closed", requestService.close(id, dto));
    }

    @PostMapping("/{id}/archive")
    public ResponseEntity<ApiResponse<RequestResponseDto>> archive(
            @PathVariable String id, @Valid @RequestBody ActionDto dto) {
        return ok("Request archived", requestService.archive(id, dto));
    }

    /** Soft delete. The acting user is passed as a query parameter because DELETE has no body. */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable String id, @RequestParam String actorUserId) {
        requestService.softDelete(id, actorUserId);
        return ResponseEntity.ok(ApiResponse.success("Request deleted", null));
    }

    private ResponseEntity<ApiResponse<RequestResponseDto>> ok(
            String message, com.example.approvalflow.model.ApprovalRequest r) {
        return ResponseEntity.ok(ApiResponse.success(message, RequestResponseDto.from(r)));
    }
}
