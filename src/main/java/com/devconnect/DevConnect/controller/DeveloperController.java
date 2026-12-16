package com.devconnect.DevConnect.controller;
import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
 private final DeveloperService service;
 public DeveloperController(DeveloperService service){this.service=service;}
 @PostMapping public ResponseEntity<DeveloperResponse> create(@RequestBody DeveloperRequest request){
  return ResponseEntity.status(HttpStatus.CREATED).body(service.createDeveloper(request));
 }
 @GetMapping public List<DeveloperResponse> all(){return service.getAllDevelopers();}
 @GetMapping("/search") public List<DeveloperResponse> search(@RequestParam String skill){return service.getDeveloperBySkill(skill);}
 @GetMapping("/{id}") public ResponseEntity<DeveloperResponse> byId(@PathVariable Long id){
  return service.getDeveloperById(id).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());
 }
 @PutMapping("/{id}") public ResponseEntity<DeveloperResponse> replace(@PathVariable Long id,@RequestBody DeveloperRequest request){
  return service.replaceDeveloper(id,request).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());
 }
 @PatchMapping("/{id}") public ResponseEntity<DeveloperResponse> patch(@PathVariable Long id,@RequestBody DeveloperPatchRequest request){
  return service.updateDeveloper(id,request).map(ResponseEntity::ok).orElseGet(()->ResponseEntity.notFound().build());
 }
}
