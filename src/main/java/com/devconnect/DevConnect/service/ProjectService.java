package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.*;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    /** 404 if the id is unknown. */
    ProjectResponse getProjectById(Long projectId);

    /** Case-insensitive exact skill match; empty list when nothing matches. */
    List<ProjectResponse> getProjectsBySkill(String skill);

    /** Projects the developer owns or is a member of; 404 if the developer is unknown. */
    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    /** 404 if the owner is unknown; 409 if the owner already has a project with this title. */
    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}
