package com.devconnect.DevConnect.service;
import com.devconnect.DevConnect.dto.project.*;
import java.util.List;
import java.util.Optional;
public interface ProjectService {
 List<ProjectResponse> getAllProjects();
 Optional<ProjectResponse> getProjectById(Long id);
 List<ProjectResponse> getProjectBySkill(String skill);
 List<ProjectResponse> getProjectByDeveloperId(Long developerId);
 ProjectResponse createProject(ProjectRequest request);
 Optional<ProjectResponse> replaceProject(Long id, ProjectRequest request);
 Optional<ProjectResponse> updateProject(Long id, ProjectPatchRequest request);
}
