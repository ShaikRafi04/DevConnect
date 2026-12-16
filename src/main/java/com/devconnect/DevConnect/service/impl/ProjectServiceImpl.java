package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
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
 public ProjectServiceImpl(ProjectRepository projects,DeveloperRepository developers){this.projectRepository=projects;this.developerRepository=developers;}
 @Override @Transactional(readOnly=true) public List<ProjectResponse> getAllProjects(){return projectRepository.findAll().stream().map(this::toResponse).toList();}
 @Override @Transactional(readOnly=true) public Optional<ProjectResponse> getProjectById(Long id){return projectRepository.findById(id).map(this::toResponse);}
 @Override @Transactional(readOnly=true) public List<ProjectResponse> getProjectBySkill(String skill){return projectRepository.findBySkill(skill).stream().map(this::toResponse).toList();}
 @Override @Transactional(readOnly=true) public List<ProjectResponse> getProjectByDeveloperId(Long id){
  if(!developerRepository.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Developer not found");
  return projectRepository.findByOwnerDeveloperId(id).stream().map(this::toResponse).toList();
 }
 @Override public ProjectResponse createProject(ProjectRequest r){Project p=new Project();apply(p,r);return toResponse(projectRepository.save(p));}
 @Override public Optional<ProjectResponse> replaceProject(Long id,ProjectRequest r){return projectRepository.findById(id).map(p->{apply(p,r);return toResponse(projectRepository.save(p));});}
 @Override public Optional<ProjectResponse> updateProject(Long id,ProjectPatchRequest request){
  return projectRepository.findById(id).map(p->{
   Map<String,Object> m=request.getChanges();
   Set<String> allowed=Set.of("projectTitle","projectDescription","skills","ownerDeveloperId","gitHubUrl");
   for(String k:m.keySet())if(!allowed.contains(k))bad("Unknown field: "+k);
   if(m.containsKey("projectTitle"))p.setProjectTitle(requiredString(m.get("projectTitle"),"projectTitle"));
   if(m.containsKey("projectDescription"))p.setProjectDescription(requiredString(m.get("projectDescription"),"projectDescription"));
   if(m.containsKey("skills"))p.setSkills(stringList(m.get("skills")));
   if(m.containsKey("ownerDeveloperId"))p.setProjectOwner(resolveOwner(m.get("ownerDeveloperId")));
   if(m.containsKey("gitHubUrl"))p.setGitHubUrl(nullableString(m.get("gitHubUrl"),"gitHubUrl"));
   return toResponse(projectRepository.save(p));
  });
 }
 private void apply(Project p,ProjectRequest r){
  if(r.projectTitle()==null||r.projectTitle().isBlank())bad("projectTitle is required");
  if(r.projectDescription()==null||r.projectDescription().isBlank())bad("projectDescription is required");
  p.setProjectTitle(r.projectTitle());p.setProjectDescription(r.projectDescription());
  p.setSkills(r.skills()==null?new ArrayList<>():new ArrayList<>(r.skills()));
  p.setProjectOwner(resolveOwner(r.ownerDeveloperId()));p.setGitHubUrl(r.gitHubUrl());
 }
 private Developer resolveOwner(Object id){
  if(!(id instanceof Number n))bad("ownerDeveloperId is required");
  return developerRepository.findById(((Number)id).longValue()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Owner developer not found"));
 }
 private ProjectResponse toResponse(Project p){
  Developer owner=p.getProjectOwner();
  return new ProjectResponse(p.getProjectId(),p.getProjectTitle(),p.getProjectDescription(),
   p.getSkills()==null?List.of():List.copyOf(p.getSkills()),owner==null?null:owner.getId(),
   owner==null?null:owner.getName(),p.getGitHubUrl(),p.getProjectCreatedAt());
 }
 private String requiredString(Object v,String f){if(!(v instanceof String s)||s.isBlank())bad(f+" cannot be null or blank");return (String)v;}
 private String nullableString(Object v,String f){if(v==null)return null;if(v instanceof String)return (String)v;bad(f+" must be a string");return null;}
 private List<String> stringList(Object v){if(v==null)return new ArrayList<>();if(!(v instanceof List<?> l)||l.stream().anyMatch(x->!(x instanceof String)))bad("skills must be an array of strings");return ((List<?>)v).stream().map(String.class::cast).toList();}
 private void bad(String m){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,m);}
}
