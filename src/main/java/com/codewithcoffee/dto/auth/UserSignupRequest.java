package com.codewithcoffee.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
public class UserSignupRequest {
    @NotNull(message = "Username must not be null")
    private String username;

    @Email(message = "Email id should be valid")
    private String email;

    @Size(min = 8,message = "Password must be 8 characters long")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must contain upper/lowercase letters, a number, and a special character"
    )
    private String password;

    private String role;
}
