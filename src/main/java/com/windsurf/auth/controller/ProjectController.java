package com.windsurf.auth.controller;

import com.windsurf.auth.dto.ProjectRequest;
import com.windsurf.auth.dto.ProjectResponse;
import com.windsurf.auth.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
@Tag(name = "Project Management", description = "Multi-tenant project management APIs")
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @Operation(summary = "Create new project")
//  @PreAuthorize("hasPermission('SYSTEM', 'CREATE_PROJECT')")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        ProjectResponse response = projectService.createProject(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "List user projects")
//  @PreAuthorize("hasPermission('PROJECT', 'READ')")
    public ResponseEntity<List<ProjectResponse>> getUserProjects() {
        List<ProjectResponse> projects = projectService.getUserProjects();
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{projectId}")
    @Operation(summary = "Get project details")
//  @PreAuthorize("hasPermission('PROJECT', 'READ')")
    public ResponseEntity<ProjectResponse> getProject(@PathVariable String projectId) {
        ProjectResponse project = projectService.getProject(projectId);
        return ResponseEntity.ok(project);
    }

    @PutMapping("/{projectId}")
    @Operation(summary = "Update project")
//  @PreAuthorize("hasPermission('PROJECT', 'EDIT')")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable String projectId,
            @Valid @RequestBody ProjectRequest request) {
        ProjectResponse response = projectService.updateProject(projectId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{projectId}")
    @Operation(summary = "Delete project")
//  @PreAuthorize("hasPermission('PROJECT', 'DELETE')")
    public ResponseEntity<Void> deleteProject(@PathVariable String projectId) {
        projectService.deleteProject(projectId);
        return ResponseEntity.ok().build();
    }
}
