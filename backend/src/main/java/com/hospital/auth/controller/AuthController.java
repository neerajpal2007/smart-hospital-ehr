
package com.hospital.auth.controller;

import com.hospital.auth.dto.*;
import com.hospital.auth.service.AuthService;
import com.hospital.config.AuthCookieService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthCookieService cookieService;

    public AuthController(
        AuthService authService,
        AuthCookieService cookieService
    ) {
        this.authService = authService;
        this.cookieService = cookieService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
        @Valid @RequestBody RegisterRequest request,
        HttpServletResponse response
    ) {
        AuthSession session = authService.register(request);

        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookieService.create(session.refreshToken()).toString()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(session.response());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletResponse response
    ) {
        AuthSession session = authService.login(request);

        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookieService.create(session.refreshToken()).toString()
        );

        return ResponseEntity.ok(session.response());
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
        @CookieValue(name = "refresh_token", required = false)
        String refreshToken,
        HttpServletResponse response
    ) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        AuthSession session = authService.refresh(refreshToken);

        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookieService.create(session.refreshToken()).toString()
        );

        return ResponseEntity.ok(session.response());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
        @CookieValue(name = "refresh_token", required = false)
        String refreshToken,
        HttpServletResponse response
    ) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }

        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookieService.clear().toString()
        );

        return ResponseEntity.noContent().build();
    }
}
