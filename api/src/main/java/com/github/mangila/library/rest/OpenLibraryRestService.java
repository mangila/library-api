package com.github.mangila.library.rest;

import com.github.mangila.library.application.OpenLibraryService;
import com.github.mangila.library.shared.DatasetType;
import com.github.mangila.library.shared.JsonCodec;
import com.github.mangila.library.shared.exception.HttpProblemException;
import com.meilisearch.sdk.model.MultiSearchResult;
import com.meilisearch.sdk.model.Results;
import jakarta.enterprise.context.ApplicationScoped;
import tools.jackson.databind.JsonNode;

@ApplicationScoped
public class OpenLibraryRestService {

  private final OpenLibraryService openLibraryService;
  private final JsonCodec jsonCodec;

  public OpenLibraryRestService(OpenLibraryService openLibraryService, JsonCodec jsonCodec) {
    this.openLibraryService = openLibraryService;
    this.jsonCodec = jsonCodec;
  }

  public JsonNode findByIdOrThrow(String id) {
    DatasetType type = DatasetType.fromId(id);
    return openLibraryService
        .findByIdOptional(type, id)
        .map(jsonCodec::toJsonNode)
        .orElseThrow(() -> HttpProblemException.notFound(id));
  }

  public Results<MultiSearchResult> search(String query) {
    return openLibraryService.search(query);
  }
}
