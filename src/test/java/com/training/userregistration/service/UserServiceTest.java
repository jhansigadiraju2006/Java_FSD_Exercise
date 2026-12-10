package com.training.userregistration.service;

import com.training.userregistration.dto.RegisterRequest;
import com.training.userregistration.dto.UpdateUserRequest;
import com.training.userregistration.dto.UserResponse;
import com.training.userregistration.exception.DuplicateEmailException;
import com.training.userregistration.exception.ResourceNotFoundException;
import com.training.userregistration.model.Status;
import com.training.userregistration.model.User;
import com.training.userregistration.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private RegisterRequest registerRequest() {
        RegisterRequest r = new RegisterRequest();
        r.setFirstName(" Arun ");
        r.setLastName("Kumar");
        r.setEmail("  Arun@Example.com ");
        r.setPassword("StrongPass123");
        r.setMobileNumber("9876543210");
        return r;
    }

    @Test
    void register_hashesPassword_normalizesEmail_andDefaultsToActive() {
        when(userRepository.existsByEmailIgnoreCase("arun@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass123")).thenReturn("HASHED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId("abc123");
            return u;
        });

        UserResponse response = userService.register(registerRequest());

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals("HASHED", saved.getValue().getPassword());
        assertEquals("arun@example.com", saved.getValue().getEmail());
        assertEquals("Arun", saved.getValue().getFirstName());
        assertEquals(Status.ACTIVE, saved.getValue().getStatus());
        assertEquals("abc123", response.id());
    }

    @Test
    void register_duplicateEmail_throwsAndDoesNotSave() {
        when(userRepository.existsByEmailIgnoreCase("arun@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> userService.register(registerRequest()));
        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserById_unknownId_throwsNotFound() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUserById("missing"));
    }

    @Test
    void updateUser_withoutStatus_keepsExistingStatus() {
        User existing = new User("Arun", "Kumar", "arun@example.com", "HASH", "9876543210", Status.INACTIVE);
        existing.setId("abc123");
        when(userRepository.findById("abc123")).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("arun@example.com", "abc123")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Arun Raj");
        request.setLastName("Kumar");
        request.setEmail("arun@example.com");
        request.setMobileNumber("9876543210");

        UserResponse response = userService.updateUser("abc123", request);

        assertEquals("Arun Raj", response.firstName());
        assertEquals(Status.INACTIVE, response.status());
    }

    @Test
    void updateUser_emailUsedByAnotherUser_throwsDuplicate() {
        User existing = new User("Arun", "Kumar", "arun@example.com", "HASH", "9876543210", Status.ACTIVE);
        existing.setId("abc123");
        when(userRepository.findById("abc123")).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("taken@example.com", "abc123")).thenReturn(true);

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFirstName("Arun");
        request.setLastName("Kumar");
        request.setEmail("taken@example.com");
        request.setMobileNumber("9876543210");

        assertThrows(DuplicateEmailException.class, () -> userService.updateUser("abc123", request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_unknownId_throwsNotFound() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser("missing"));
        verify(userRepository, never()).delete(any());
    }
}
