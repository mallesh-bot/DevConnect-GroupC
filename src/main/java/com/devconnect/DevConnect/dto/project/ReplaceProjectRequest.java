package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;

import java.util.List;

/** PUT body: full replacement. Optional fields (skills, gitHubUrl) are cleared when null. */
public record ReplaceProjectRequest(
        @NotBlank @Size(max = 255) String projectTitle,
        @NotBlank @Size(max = 2000) String projectDescription,
        List<String> skills,
        @Size(max = 255) String gitHubUrl,
        @NotNull Long ownerId) {
}
