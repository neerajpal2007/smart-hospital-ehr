
package com.hospital.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50)
    @Pattern(
        regexp = "^[a-zA-Z0-9_]+$",
        message = "Username can contain letters, numbers and underscores"
    )
    String username,

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    @Size(max = 120)
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72)
    String password

) {}
