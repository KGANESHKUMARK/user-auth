package com.windsurf.auth.service;

import com.windsurf.auth.dto.ProjectRequest;
import com.windsurf.auth.dto.ProjectResponse;
import java.util.List;

public interface ProjectService {
    
    ProjectResponse createProject(ProjectRequest request);
    
    List<ProjectResponse> getUserProjects();
    
    ProjectResponse getProject(String projectId);
    
    ProjectResponse updateProject(String projectId, ProjectRequest request);
    
    void deleteProject(String projectId);
}
