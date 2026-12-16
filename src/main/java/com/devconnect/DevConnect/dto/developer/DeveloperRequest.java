package com.devconnect.DevConnect.dto.developer;
import java.util.List;
public record DeveloperRequest(String name, String email, String phoneNumber, String bio,
 Integer yearsOfExperience, String githubUrl, String linkedInUrl, String city, List<String> skills) {}
