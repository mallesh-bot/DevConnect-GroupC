package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/** PATCH body. Omitted and explicit-null fields are both left unchanged; skills, if sent, replaces the whole list. */
public record PatchDeveloperRequest(
        @Size(min = 2, max = 100) String name,
        @Email @Size(max = 100) String email,
        @Pattern(regexp = "^\\+[1-9]\\d{0,2}-\\d{5,16}$",
                message = "must follow +<country code>-<number>, e.g. +91-9876543210") String phoneNumber,
        @Size(max = 1000) String bio,
        @Size(max = 255) String city,
        @PositiveOrZero @Max(60) Double yearsOfExperience,
        @Size(max = 255) String githubUrl,
        @Size(max = 255) String linkedInUrl,
        List<String> skills) {
}
