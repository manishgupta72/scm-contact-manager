package com.scm.forms;

// Import statements for validation annotations
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
// Import statements for Lombok annotations
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Lombok annotations for generating boilerplate code
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserForm {

    // Validation for username
    @NotBlank(message = "Username is required")
    @Size(min = 2, max = 20, message = "Username must be between 2 to 20 characters")
    private String name;

    // Validation for email
    @Email(message = "Please enter a valid email address")
    @NotBlank(message = "Email is required")
    @Pattern(regexp = "^[a-zA-Z0-9+_.-]+@[a-zA-Z0-9.-]+$", message = "Please enter a valid email address")
    private String email;

    // Validation for password
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 8 characters")
    private String password;

    // Validation for about section
    @NotBlank(message = "About is required")
    private String about;

    // Validation for phone number
    @NotBlank(message = "Mobile Number is required")
    @Size(min = 10, max = 10, message = "Phone Number must be 10 digits")
    private String phoneNumber;
}
