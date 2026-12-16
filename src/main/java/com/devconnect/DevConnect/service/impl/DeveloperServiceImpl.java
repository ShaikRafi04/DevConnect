package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
 private final DeveloperRepository developerRepository;
 private final SkillRepository skillRepository;
 public DeveloperServiceImpl(DeveloperRepository developers, SkillRepository skills) {
  this.developerRepository=developers; this.skillRepository=skills;
 }
 @Override @Transactional(readOnly=true)
 public List<DeveloperResponse> getAllDevelopers(){return developerRepository.findAll().stream().map(this::toResponse).toList();}
 @Override @Transactional(readOnly=true)
 public Optional<DeveloperResponse> getDeveloperById(Long id){return developerRepository.findById(id).map(this::toResponse);}
 @Override @Transactional(readOnly=true)
 public List<DeveloperResponse> getDeveloperBySkill(String skill){return developerRepository.findBySkill(skill).stream().map(this::toResponse).toList();}

 @Override public DeveloperResponse createDeveloper(DeveloperRequest r) {
  checkRequired(r.name(),"name"); checkRequired(r.email(),"email"); checkRequired(r.phoneNumber(),"phoneNumber"); checkRequired(r.bio(),"bio");
  ensureUnique(r.email(),r.phoneNumber(),null);
  Developer d=new Developer();
  apply(d,r);
  return toResponse(developerRepository.save(d));
 }
 @Override public Optional<DeveloperResponse> replaceDeveloper(Long id, DeveloperRequest r) {
  return developerRepository.findById(id).map(d->{
   checkRequired(r.name(),"name");checkRequired(r.email(),"email");checkRequired(r.phoneNumber(),"phoneNumber");checkRequired(r.bio(),"bio");
   ensureUnique(r.email(),r.phoneNumber(),id);
   apply(d,r); return toResponse(developerRepository.save(d));
  });
 }
 @Override public Optional<DeveloperResponse> updateDeveloper(Long id, DeveloperPatchRequest request) {
  return developerRepository.findById(id).map(d->{
   Map<String,Object> m=request.getChanges();
   Set<String> allowed=Set.of("name","email","phoneNumber","bio","city","yearsOfExperience","githubUrl","linkedInUrl","skills");
   for(String k:m.keySet()) if(!allowed.contains(k)) bad("Unknown field: "+k);
   if(m.containsKey("name")) d.setName(requiredString(m.get("name"),"name"));
   if(m.containsKey("email")) {String v=requiredString(m.get("email"),"email");ensureUnique(v,d.getPhoneNumber(),id);d.setEmail(v);}
   if(m.containsKey("phoneNumber")) {String v=requiredString(m.get("phoneNumber"),"phoneNumber");ensureUnique(d.getEmail(),v,id);d.setPhoneNumber(v);}
   if(m.containsKey("bio")) d.setBio(requiredString(m.get("bio"),"bio"));
   if(m.containsKey("city")) d.setCity(nullableString(m.get("city"),"city"));
   if(m.containsKey("yearsOfExperience")) d.setYearsOfExperience(number(m.get("yearsOfExperience"),"yearsOfExperience"));
   if(m.containsKey("githubUrl")) d.setGithubInURL(nullableString(m.get("githubUrl"),"githubUrl"));
   if(m.containsKey("linkedInUrl")) d.setLinkedInURL(nullableString(m.get("linkedInUrl"),"linkedInUrl"));
   if(m.containsKey("skills")) d.setSkills(resolveSkills(stringList(m.get("skills"))));
   return toResponse(developerRepository.save(d));
  });
 }
 private void apply(Developer d,DeveloperRequest r){
  d.setName(r.name());d.setEmail(r.email());d.setPhoneNumber(r.phoneNumber());d.setBio(r.bio());
  d.setCity(r.city());d.setYearsOfExperience(r.yearsOfExperience()==null?null:r.yearsOfExperience().doubleValue());
  d.setGithubInURL(r.githubUrl());d.setLinkedInURL(r.linkedInUrl());d.setSkills(resolveSkills(r.skills()));
 }
 private List<Skill> resolveSkills(List<String> names){
  if(names==null)return new ArrayList<>();
  return names.stream().filter(Objects::nonNull).map(String::trim).filter(x->!x.isEmpty()).distinct()
   .map(n->skillRepository.findByNameIgnoreCase(n).orElseGet(()->{Skill s=new Skill();s.setName(n);return skillRepository.save(s);}))
   .collect(Collectors.toCollection(ArrayList::new));
 }
 private DeveloperResponse toResponse(Developer d){
  return new DeveloperResponse(d.getId(),d.getName(),d.getEmail(),d.getPhoneNumber(),d.getBio(),d.getCity(),
   d.getYearsOfExperience()==null?null:d.getYearsOfExperience().intValue(),d.getGithubInURL(),d.getLinkedInURL(),
   d.getSkills()==null?List.of():d.getSkills().stream().map(Skill::getName).toList(),d.getCreatedAt(),d.getUpdatedAt());
 }
 private void ensureUnique(String email,String phone,Long currentId){
  if(developerRepository.findByEmailIgnoreCase(email).filter(x->!Objects.equals(x.getId(),currentId)).isPresent()) conflict("Email already exists");
  if(developerRepository.findByPhoneNumber(phone).filter(x->!Objects.equals(x.getId(),currentId)).isPresent()) conflict("Phone number already exists");
 }
 private void checkRequired(String v,String f){if(v==null||v.isBlank())bad(f+" is required");}
 private String requiredString(Object v,String f){if(!(v instanceof String s)||s.isBlank())bad(f+" cannot be null or blank");return (String)v;}
 private String nullableString(Object v,String f){if(v==null)return null;if(v instanceof String)return (String)v;bad(f+" must be a string");return null;}
 private Double number(Object v,String f){if(v==null)return null;if(v instanceof Number n)return n.doubleValue();bad(f+" must be numeric");return null;}
 private List<String> stringList(Object v){if(v==null)return new ArrayList<>();if(!(v instanceof List<?> l)||l.stream().anyMatch(x->!(x instanceof String)))bad("skills must be an array of strings");return ((List<?>)v).stream().map(String.class::cast).toList();}
 private void bad(String m){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,m);}
 private void conflict(String m){throw new ResponseStatusException(HttpStatus.CONFLICT,m);}
}
