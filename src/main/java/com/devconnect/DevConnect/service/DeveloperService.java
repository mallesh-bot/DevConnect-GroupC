package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    /** @throws org.springframework.web.server.ResponseStatusException 404 if the id is unknown */
    DeveloperResponse getDeveloperById(Long id);

    /** Case-insensitive exact skill match; empty list when nothing matches. */
    List<DeveloperResponse> getDevelopersBySkill(String skill);

    /** 409 if the email or phone number already belongs to a developer. */
    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request);

    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);
}
