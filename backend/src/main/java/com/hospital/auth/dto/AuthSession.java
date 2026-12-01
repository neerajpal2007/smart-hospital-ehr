
package com.hospital.auth.dto;

public record AuthSession(
    AuthResponse response,
    String refreshToken
) {}
