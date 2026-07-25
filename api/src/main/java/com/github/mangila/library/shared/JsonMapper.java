package com.github.mangila.library.shared;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonReaderFactory;
import java.io.StringReader;
import java.util.Map;
import tools.jackson.core.type.TypeReference;

@ApplicationScoped
public class JsonMapper {

  private final JsonReaderFactory readerFactory = Json.createReaderFactory(Map.of());
  private final tools.jackson.databind.json.JsonMapper jsonMapper;

  public JsonMapper(tools.jackson.databind.json.JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
  }

  public JsonObject toJsonObject(Map<String, Object> json) {
    final String payload = writeValueAsString(json);
    try (final StringReader stringReader = new StringReader(payload);
        final JsonReader reader = readerFactory.createReader(stringReader)) {
      return reader.readObject();
    }
  }

  public Map<String, Object> toMap(String json) {
    return jsonMapper.readValue(json, new TypeReference<>() {});
  }

  public String writeValueAsString(Map<String, Object> json) {
    if (json == null || json.isEmpty()) {
      return "{}";
    }
    return jsonMapper.writeValueAsString(json);
  }
}
