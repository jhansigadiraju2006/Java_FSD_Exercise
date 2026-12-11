package com.training.approvalworkflow.service;

import com.training.approvalworkflow.common.PageResponseDto;
import com.training.approvalworkflow.dto.CreateUserRequestDto;
import com.training.approvalworkflow.dto.UpdateUserRequestDto;
import com.training.approvalworkflow.dto.UpdateUserStatusDto;
import com.training.approvalworkflow.dto.UserResponseDto;
import com.training.approvalworkflow.common.exception.BadRequestException;
import com.training.approvalworkflow.common.exception.ResourceNotFoundException;
import com.training.approvalworkflow.mapper.DtoMapper;
import com.training.approvalworkflow.model.User;
import com.training.approvalworkflow.repository.UserRepository;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }
    public UserResponseDto create(CreateUserRequestDto dto) {
        if (users.existsByEmailIgnoreCase(dto.email())) {
            throw new BadRequestException("Email is already registered");
        }
        Instant now = Instant.now();
        User user = new User();
        user.setName(dto.name().trim());
        user.setEmail(dto.email().trim().toLowerCase());
        user.setRole(dto.role());
        user.setActive(true);
        user.setActiveRequestCount(0);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        return DtoMapper.user(users.save(user));
    }

    public User get(String id) {
        return users.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public PageResponseDto<UserResponseDto> list(Integer page, Integer size) {
        int p = Math.max(0, page == null ? 0 : page);
        int n = Math.min(100, Math.max(1, size == null ? 20 : size));

        List<UserResponseDto> all = users.findAll().stream()
                .sorted(Comparator.comparing(User::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .map(DtoMapper::user)
                .toList();

        int from = Math.min(p * n, all.size());
        int to = Math.min(from + n, all.size());
        int totalPages = (int) Math.ceil((double) all.size() / n);
        return new PageResponseDto<>(all.subList(from, to), p, n, all.size(), totalPages,
                p >= Math.max(0, totalPages - 1));
    }

    public UserResponseDto update(String id, UpdateUserRequestDto dto) {
        User user = get(id);
        users.findByEmailIgnoreCase(dto.email())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Email is already in use");
                });
        user.setName(dto.name().trim());
        user.setEmail(dto.email().trim().toLowerCase());
        user.setUpdatedAt(Instant.now());
        return DtoMapper.user(users.save(user));
    }

    public UserResponseDto active(String id, UpdateUserStatusDto dto) {
        User user = get(id);
        user.setActive(dto.active());
        user.setUpdatedAt(Instant.now());
        return DtoMapper.user(users.save(user));
    }
}
