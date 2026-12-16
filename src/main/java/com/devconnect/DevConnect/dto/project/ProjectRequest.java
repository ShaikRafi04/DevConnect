package com.devconnect.DevConnect.dto.project;
import java.util.List;
public record ProjectRequest(String projectTitle, String projectDescription, List<String> skills,
 Long ownerDeveloperId, String gitHubUrl) {}
