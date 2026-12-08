package com.hospital.auth.service;

import com.hospital.auth.dto.AuthSession;
import com.hospital.auth.dto.RegisterRequest;
import com.hospital.auth.security.JwtService;
import com.hospital.user.entity.User;
import com.hospital.user.enums.Role;
import com.hospital.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock AuthenticationManager authenticationManager;
    @Mock JwtService jwtService;
    @Mock RefreshTokenService refreshTokenService;
    @InjectMocks AuthService service;

    @Test
    void registerRejectsExistingUsernameOrEmail() {
        when(userRepository.existsByUsername("existing")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> service.register(new RegisterRequest("existing", "x@example.com", "Password123"))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerNormalizesIdentityAndCreatesPatientSession() {
        when(userRepository.existsByUsername("new_user")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(refreshTokenService.create(any(User.class))).thenReturn("refresh-token");
        when(jwtService.generateToken(any(User.class))).thenReturn("access-token");
        when(jwtService.getExpirationMs()).thenReturn(900_000L);

        AuthSession session = service.register(
            new RegisterRequest(" new_user ", " NEW@EXAMPLE.COM ", "Password123")
        );

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();

        assertEquals("new_user", saved.getUsername());
        assertEquals("new@example.com", saved.getEmail());
        assertEquals("encoded-password", saved.getPasswordHash());
        assertEquals(Role.PATIENT, saved.getRole());
        assertEquals("access-token", session.response().accessToken());
        assertEquals("refresh-token", session.refreshToken());
    }
}
