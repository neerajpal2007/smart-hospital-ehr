
package com.hospital.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(
        Authentication authentication
    ) {
        return Map.of(
            "username", authentication.getName(),
            "authorities", authentication.getAuthorities()
        );
    }

    @GetMapping("/admin-test")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> adminTest() {
        return Map.of(
            "message",
            "Welcome Admin. You have administrative access."
        );
    }

    @GetMapping("/doctor-test")
    @PreAuthorize("hasRole('DOCTOR')")
    public Map<String, String> doctorTest() {
        return Map.of(
            "message",
            "Welcome Doctor."
        );
    }
}
