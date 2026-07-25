package com.github.mangila.library.staging;

import com.github.mangila.library.shared.JsonMapper;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Map;

@ApplicationScoped
public class StagingProvider {

  private final JsonMapper jsonMapper;

  public StagingProvider(JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  public StagingEntity get(
      String typeValue,
      String keyValue,
      String revisionValue,
      String lastModifiedValue,
      String jsonValue) {
    final Map<String, Object> json = jsonMapper.toMap(jsonValue);
    return new StagingEntity(
        typeValue, keyValue, json, Integer.parseInt(revisionValue), lastModifiedValue);
  }
}
