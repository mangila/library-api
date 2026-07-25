package com.github.mangila.library.shared;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonReaderFactory;
import java.io.StringReader;
import java.util.Map;

@ApplicationScoped
public class JsonMapper {

  private final JsonReaderFactory readerFactory = Json.createReaderFactory(Map.of());
  private final ObjectMapper objectMapper;

  public JsonMapper(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public JsonObject toJsonObject(Map<String, Object> json) {
    final String payload = writeValueAsString(json);
    try (final StringReader stringReader = new StringReader(payload);
        final JsonReader reader = readerFactory.createReader(stringReader)) {
      return reader.readObject();
    }
  }

  public String writeValueAsString(Map<String, Object> json) {
    if (json == null || json.isEmpty()) {
      return "{}";
    }
    try {
      return objectMapper.writeValueAsString(json);
    } catch (JsonProcessingException e) {
      throw new IllegalArgumentException("Failed to serialize map to JSON", e);
    }
  }
}
