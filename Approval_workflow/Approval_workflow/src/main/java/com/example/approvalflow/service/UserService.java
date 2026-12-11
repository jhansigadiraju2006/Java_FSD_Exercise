package com.example.approvalflow.service;

import com.example.approvalflow.dto.UserResponseDto;
import com.example.approvalflow.enums.Role;
import com.example.approvalflow.exception.BadRequestException;
import com.example.approvalflow.exception.ResourceNotFoundException;
import com.example.approvalflow.model.User;
import com.example.approvalflow.repository.UserRepository;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public UserService(UserRepository userRepository, MongoTemplate mongoTemplate) {
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<UserResponseDto> findAll() {
        return userRepository.findAll().stream().map(UserResponseDto::from).toList();
    }

    public UserResponseDto findById(String id) {
        return UserResponseDto.from(getUser(id));
    }

    public User getUser(String id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    /** Loads a user and rejects deactivated accounts. {@code label} is used in error messages. */
    public User requireActiveUser(String id, String label) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(label + " not found: " + id));
        if (!user.isActive()) {
            throw new BadRequestException(label + " is inactive");
        }
        return user;
    }

    public UserResponseDto setActive(String id, boolean active) {
        User user = getUser(id);
        user.setActive(active);
        user.setUpdatedAt(Instant.now());
        return UserResponseDto.from(userRepository.save(user));
    }

    /** Active REVIEWER with the fewest open requests (never the request's own creator). */
    public User pickReviewer(String excludeUserId) {
        return userRepository.findByRoleAndActiveTrue(Role.REVIEWER).stream()
                .filter(u -> !u.getId().equals(excludeUserId))
                .min(Comparator.comparingInt(User::getActiveRequestCount))
                .orElseThrow(() -> new BadRequestException("No active reviewer available to assign"));
    }

    /**
     * Atomic $inc so concurrent submits/decisions cannot overwrite each other's counts.
     * The counter never goes below zero.
     */
    public void adjustActiveRequestCount(String userId, int delta) {
        Query query = new Query(Criteria.where("_id").is(userId));
        if (delta < 0) {
            query.addCriteria(Criteria.where("activeRequestCount").gt(0));
        }
        Update update = new Update().inc("activeRequestCount", delta).set("updatedAt", Instant.now());
        mongoTemplate.updateFirst(query, update, User.class);
    }
}
