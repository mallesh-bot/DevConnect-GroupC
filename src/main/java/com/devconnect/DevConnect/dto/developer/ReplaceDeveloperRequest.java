package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/** PUT body: full replacement. Optional fields (city, urls, skills) are cleared when null. */
public record ReplaceDeveloperRequest(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 100) String email,
        @NotBlank @Pattern(regexp = "^\\+[1-9]\\d{0,2}-\\d{5,16}$",
                message = "must follow +<country code>-<number>, e.g. +91-9876543210") String phoneNumber,
        @NotBlank @Size(max = 1000) String bio,
        @Size(max = 255) String city,
        @NotNull @PositiveOrZero @Max(60) Double yearsOfExperience,
        @Size(max = 255) String githubUrl,
        @Size(max = 255) String linkedInUrl,
        List<String> skills) {
}
