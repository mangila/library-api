package com.github.mangila.library.author.graphql;

import jakarta.json.JsonObject;
import java.util.List;
import java.util.UUID;

public record AuthorGraphqlDto(
    UUID id,
    String openLibraryKey,
    JsonObject openLibraryJson,
    List<String> books,
    List<String> works) {}
