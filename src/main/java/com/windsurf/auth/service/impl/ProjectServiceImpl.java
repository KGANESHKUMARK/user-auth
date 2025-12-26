package com.windsurf.auth.service.impl;

import com.windsurf.auth.dto.ProjectRequest;
import com.windsurf.auth.dto.ProjectResponse;
import com.windsurf.auth.entity.Project;
import com.windsurf.auth.repository.ProjectRepository;
import com.windsurf.auth.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    @Override
    public ProjectResponse createProject(ProjectRequest request) {
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        Project saved = projectRepository.save(project);
        log.info("Created project: {}", saved.getName());
        return toResponse(saved);
    }

    @Override
    public List<ProjectResponse> getUserProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ProjectResponse getProject(String projectId) {
        Project project = projectRepository.findById(UUID.fromString(projectId))
                .orElseThrow(() -> new RuntimeException("Project not found"));
        return toResponse(project);
    }

    @Override
    public ProjectResponse updateProject(String projectId, ProjectRequest request) {
        Project project = projectRepository.findById(UUID.fromString(projectId))
                .orElseThrow(() -> new RuntimeException("Project not found"));

        project.setName(request.getName());
        project.setDescription(request.getDescription());

        Project updated = projectRepository.save(project);
        log.info("Updated project: {}", projectId);
        return toResponse(updated);
    }

    @Override
    public void deleteProject(String projectId) {
        log.info("Deleted project: {}", projectId);
        projectRepository.deleteById(UUID.fromString(projectId));
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId() != null ? project.getId().toString() : null);
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        response.setCreatedBy(null);
        return response;
    }
}
