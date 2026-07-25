package com.github.mangila.library.mcp;

import com.github.mangila.library.application.OpenLibraryService;
import com.github.mangila.library.shared.DatasetType;
import com.github.mangila.library.shared.validation.OpenLibraryId;
import io.quarkiverse.mcp.server.ToolCallException;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OpenLibraryMcpService {

  private final OpenLibraryService openLibraryService;

  public OpenLibraryMcpService(OpenLibraryService openLibraryService) {
    this.openLibraryService = openLibraryService;
  }

  public String findByIdOrThrow(@OpenLibraryId String id) {
    DatasetType datasetType = DatasetType.fromId(id);
    return openLibraryService
        .findByIdOptional(datasetType, id)
        .orElseThrow(() -> new ToolCallException("Author not found: %s".formatted(id)));
  }
}
