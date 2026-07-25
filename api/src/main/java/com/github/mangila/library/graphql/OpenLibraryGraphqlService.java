package com.github.mangila.library.graphql;

import com.github.mangila.library.application.OpenLibraryService;
import com.github.mangila.library.shared.DatasetType;
import com.github.mangila.library.shared.JsonCodec;
import com.github.mangila.library.shared.exception.HttpProblemException;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OpenLibraryGraphqlService {

  private final OpenLibraryService openLibraryService;
  private final JsonCodec jsonCodec;

  public OpenLibraryGraphqlService(OpenLibraryService openLibraryService, JsonCodec jsonCodec) {
    this.openLibraryService = openLibraryService;
    this.jsonCodec = jsonCodec;
  }

  public OpenLibraryGraphqlDto findByIdOrThrow(String id) {
    final DatasetType type = DatasetType.fromId(id);
    return openLibraryService
        .findByIdOptional(type, id)
        .map(jsonCodec::toJsonObject)
        .map(OpenLibraryGraphqlDto::new)
        .orElseThrow(() -> HttpProblemException.notFound(id));
  }
}
