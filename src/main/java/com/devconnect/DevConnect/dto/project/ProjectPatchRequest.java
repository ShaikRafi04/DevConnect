package com.devconnect.DevConnect.dto.project;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.LinkedHashMap;
import java.util.Map;
/** Missing keys are unchanged. Explicit null clears gitHubUrl; required values reject null. */
public class ProjectPatchRequest {
 private final Map<String,Object> changes = new LinkedHashMap<>();
 @JsonAnySetter public void add(String key,Object value){changes.put(key,value);}
 public Map<String,Object> getChanges(){return changes;}
}
