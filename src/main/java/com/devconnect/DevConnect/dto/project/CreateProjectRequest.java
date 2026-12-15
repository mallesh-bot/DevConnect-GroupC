package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;

import java.util.List;

/** POST body. ownerId must reference an existing developer. */
public record CreateProjectRequest(
        @NotBlank @Size(max = 255) String projectTitle,
        @NotBlank @Size(max = 2000) String projectDescription,
        List<String> skills,
        @Size(max = 255) String gitHubUrl,
        @NotNull Long ownerId) {
}
