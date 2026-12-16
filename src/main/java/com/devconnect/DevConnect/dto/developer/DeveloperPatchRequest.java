package com.devconnect.DevConnect.dto.developer;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.LinkedHashMap;
import java.util.Map;
/** Missing keys are unchanged. Explicit null clears nullable fields; required fields reject null. */
public class DeveloperPatchRequest {
 private final Map<String,Object> changes = new LinkedHashMap<>();
 @JsonAnySetter public void add(String key,Object value){changes.put(key,value);}
 public Map<String,Object> getChanges(){return changes;}
}
