package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        return developerRepository.findBySkillName(skill.trim()).stream().map(this::toResponse).toList();
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest r) {
        if (developerRepository.existsByEmailIgnoreCase(r.email())
                || developerRepository.existsByPhoneNumber(r.phoneNumber())) {
            throw conflict("A developer with this email or phone number already exists");
        }
        Developer d = new Developer();
        fill(d, r.name(), r.email(), r.phoneNumber(), r.bio(), r.city(),
                r.yearsOfExperience(), r.githubUrl(), r.linkedInUrl(), r.skills());
        return toResponse(developerRepository.saveAndFlush(d));
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest r) {
        Developer d = find(id);
        checkUnique(id, r.email(), r.phoneNumber());
        fill(d, r.name(), r.email(), r.phoneNumber(), r.bio(), r.city(),
                r.yearsOfExperience(), r.githubUrl(), r.linkedInUrl(), r.skills());
        return toResponse(developerRepository.saveAndFlush(d));
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest r) {
        Developer d = find(id);
        checkUnique(id, r.email(), r.phoneNumber());
        // null (omitted or explicit) = leave unchanged
        if (r.name() != null) d.setName(r.name());
        if (r.email() != null) d.setEmail(r.email());
        if (r.phoneNumber() != null) d.setPhoneNumber(r.phoneNumber());
        if (r.bio() != null) d.setBio(r.bio());
        if (r.city() != null) d.setCity(r.city());
        if (r.yearsOfExperience() != null) d.setYearsOfExperience(r.yearsOfExperience());
        if (r.githubUrl() != null) d.setGithubInURL(r.githubUrl());
        if (r.linkedInUrl() != null) d.setLinkedInURL(r.linkedInUrl());
        if (r.skills() != null) d.setSkills(resolveSkills(r.skills()));
        return toResponse(developerRepository.saveAndFlush(d));
    }

    // id, createdAt and the owned/joined project relations are never touched here
    private void fill(Developer d, String name, String email, String phone, String bio, String city,
                      Double years, String github, String linkedIn, List<String> skills) {
        d.setName(name);
        d.setEmail(email);
        d.setPhoneNumber(phone);
        d.setBio(bio);
        d.setCity(city);
        d.setYearsOfExperience(years);
        d.setGithubInURL(github);
        d.setLinkedInURL(linkedIn);
        d.setSkills(resolveSkills(skills));
    }

    /** Looks each name up by (case-insensitive) name, creating missing skills; duplicates are dropped. */
    private List<Skill> resolveSkills(List<String> names) {
        List<Skill> result = new ArrayList<>();
        if (names == null) return result;
        Set<String> seen = new HashSet<>();
        for (String raw : names) {
            if (raw == null || raw.isBlank() || !seen.add(raw.trim().toLowerCase())) continue;
            String n = raw.trim();
            result.add(skillRepository.findByNameIgnoreCase(n).orElseGet(() -> skillRepository.save(new Skill(n))));
        }
        return result;
    }

    private void checkUnique(Long id, String email, String phone) {
        if ((email != null && developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id))
                || (phone != null && developerRepository.existsByPhoneNumberAndIdNot(phone, id))) {
            throw conflict("Another developer already uses this email or phone number");
        }
    }

    private Developer find(Long id) {
        return developerRepository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer " + id + " not found"));
    }

    private ResponseStatusException conflict(String msg) {
        return new ResponseStatusException(HttpStatus.CONFLICT, msg);
    }

    private DeveloperResponse toResponse(Developer d) {
        return new DeveloperResponse(d.getId(), d.getName(), d.getEmail(), d.getPhoneNumber(), d.getBio(),
                d.getCity(), d.getYearsOfExperience(), d.getGithubInURL(), d.getLinkedInURL(),
                d.getSkills().stream().map(Skill::getName).toList(), d.getCreatedAt(), d.getUpdatedAt());
    }
}
