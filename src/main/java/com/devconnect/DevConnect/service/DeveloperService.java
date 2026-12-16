package com.devconnect.DevConnect.service;
import com.devconnect.DevConnect.dto.developer.*;
import java.util.List;
import java.util.Optional;
public interface DeveloperService {
 List<DeveloperResponse> getAllDevelopers();
 Optional<DeveloperResponse> getDeveloperById(Long id);
 List<DeveloperResponse> getDeveloperBySkill(String skill);
 DeveloperResponse createDeveloper(DeveloperRequest request);
 Optional<DeveloperResponse> replaceDeveloper(Long id, DeveloperRequest request);
 Optional<DeveloperResponse> updateDeveloper(Long id, DeveloperPatchRequest request);
}
