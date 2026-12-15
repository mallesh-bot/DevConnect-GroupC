package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;

import java.util.List;

/** PATCH body. Omitted and explicit-null fields are both left unchanged; skills, if sent, replaces the whole list. */
public record PatchProjectRequest(
        @Size(min = 1, max = 255) String projectTitle,
        @Size(min = 1, max = 2000) String projectDescription,
        List<String> skills,
        @Size(max = 255) String gitHubUrl,
        Long ownerId) {
}
