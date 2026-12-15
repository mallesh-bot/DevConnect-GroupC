package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository, DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return toResponse(find(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill.trim()).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer " + developerId + " not found");
        }
        return projectRepository.findByDeveloperId(developerId).stream().map(this::toResponse).toList();
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest r) {
        Developer owner = findOwner(r.ownerId());
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_Id(r.projectTitle(), owner.getId())) {
            throw conflict();
        }
        Project p = new Project();
        fill(p, r.projectTitle(), r.projectDescription(), r.skills(), r.gitHubUrl(), owner);
        return toResponse(projectRepository.saveAndFlush(p));
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest r) {
        Project p = find(projectId);
        Developer owner = findOwner(r.ownerId());
        checkUnique(projectId, r.projectTitle(), owner.getId());
        fill(p, r.projectTitle(), r.projectDescription(), r.skills(), r.gitHubUrl(), owner);
        return toResponse(projectRepository.saveAndFlush(p));
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest r) {
        Project p = find(projectId);
        Developer owner = r.ownerId() != null ? findOwner(r.ownerId()) : p.getProjectOwner();
        String title = r.projectTitle() != null ? r.projectTitle() : p.getProjectTitle();
        checkUnique(projectId, title, owner.getId());
        // null (omitted or explicit) = leave unchanged
        p.setProjectTitle(title);
        p.setProjectOwner(owner);
        if (r.projectDescription() != null) p.setProjectDescription(r.projectDescription());
        if (r.gitHubUrl() != null) p.setGitHubUrl(r.gitHubUrl());
        if (r.skills() != null) p.setSkills(cleanSkills(r.skills()));
        return toResponse(projectRepository.saveAndFlush(p));
    }

    // projectId, createdAt and members are never touched here
    private void fill(Project p, String title, String description, List<String> skills, String gitHubUrl, Developer owner) {
        p.setProjectTitle(title);
        p.setProjectDescription(description);
        p.setSkills(cleanSkills(skills));
        p.setGitHubUrl(gitHubUrl);
        p.setProjectOwner(owner);
    }

    private List<String> cleanSkills(List<String> skills) {
        List<String> result = new ArrayList<>();
        if (skills == null) return result;
        Set<String> seen = new HashSet<>();
        for (String s : skills) {
            if (s != null && !s.isBlank() && seen.add(s.trim().toLowerCase())) result.add(s.trim());
        }
        return result;
    }

    private void checkUnique(Long projectId, String title, Long ownerId) {
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(title, ownerId, projectId)) {
            throw conflict();
        }
    }

    private Project find(Long id) {
        return projectRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project " + id + " not found"));
    }

    private Developer findOwner(Long ownerId) {
        return developerRepository.findById(ownerId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner developer " + ownerId + " not found"));
    }

    private ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "The owner already has a project with this title");
    }

    private ProjectResponse toResponse(Project p) {
        Developer o = p.getProjectOwner();
        return new ProjectResponse(p.getProjectId(), p.getProjectTitle(), p.getProjectDescription(),
                List.copyOf(p.getSkills()), p.getGitHubUrl(), o.getId(), o.getName(), p.getProjectCreatedAt());
    }
}
