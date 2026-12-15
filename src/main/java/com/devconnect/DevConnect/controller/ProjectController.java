package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponse> getAllProjects() {
        return projectService.getAllProjects();
    }

    @GetMapping("/{projectId}")
    public ProjectResponse getProjectById(@PathVariable Long projectId) {
        return projectService.getProjectById(projectId);
    }

    @GetMapping("/search")
    public List<ProjectResponse> getProjectsBySkill(@RequestParam String skill) {
        return projectService.getProjectsBySkill(skill);
    }

    @GetMapping("/developer/{developerId}")
    public List<ProjectResponse> getProjectsByDeveloperId(@PathVariable Long developerId) {
        return projectService.getProjectsByDeveloperId(developerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(@Valid @RequestBody CreateProjectRequest request) {
        return projectService.createProject(request);
    }

    @PutMapping("/{projectId}")
    public ProjectResponse replaceProject(@PathVariable Long projectId, @Valid @RequestBody ReplaceProjectRequest request) {
        return projectService.replaceProject(projectId, request);
    }

    @PatchMapping("/{projectId}")
    public ProjectResponse updateProject(@PathVariable Long projectId, @Valid @RequestBody PatchProjectRequest request) {
        return projectService.updateProject(projectId, request);
    }
}
