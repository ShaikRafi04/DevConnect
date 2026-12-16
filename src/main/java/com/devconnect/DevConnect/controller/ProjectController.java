package com.devconnect.DevConnect.controller;
import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
 private final ProjectService service;
 public ProjectController(ProjectService service){this.service=service;}
 @PostMapping public ResponseEntity<ProjectResponse> create(@RequestBody ProjectRequest request){
  return ResponseEntity.status(HttpStatus.CREATED).body(service.createProject(request));
 }
 @GetMapping public List<ProjectResponse> all(){return service.getAllProjects();}
 @GetMapping("/search") public List<ProjectResponse> search(@RequestParam String skill){return service.getProjectBySkill(skill);}
 @GetMapping("/developer/{developerId}") public ResponseEntity<List<ProjectResponse>> byDeveloper(@PathVariable Long developerId){
  return ResponseEntity.ok(service.getProjectByDeveloperId(developerId));
 }
 @GetMapping("/{projectId}") public ResponseEntity<ProjectResponse> byId(@PathVariable Long projectId){
  return service.getProjectById(projectId).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());
 }
 @PutMapping("/{projectId}") public ResponseEntity<ProjectResponse> replace(@PathVariable Long projectId,@RequestBody ProjectRequest request){
  return service.replaceProject(projectId,request).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());
 }
 @PatchMapping("/{projectId}") public ResponseEntity<ProjectResponse> patch(@PathVariable Long projectId,@RequestBody ProjectPatchRequest request){
  return service.updateProject(projectId,request).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());
 }
}
