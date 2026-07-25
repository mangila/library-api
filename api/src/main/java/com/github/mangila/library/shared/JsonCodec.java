package com.github.mangila.library.shared;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonReaderFactory;
import java.io.StringReader;
import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@ApplicationScoped
public class JsonCodec {

  private final JsonMapper jsonMapper;
  private final JsonReaderFactory readerFactory;

  public JsonCodec(JsonMapper jsonMapper) {
    this.jsonMapper = jsonMapper;
    this.readerFactory = Json.createReaderFactory(Map.of());
  }

  public JsonNode toJsonNode(String json) {
    return jsonMapper.readTree(json);
  }

  public JsonObject toJsonObject(String json) {
    try (final StringReader stringReader = new StringReader(json);
        final JsonReader reader = readerFactory.createReader(stringReader)) {
      return reader.readObject();
    }
  }
}
