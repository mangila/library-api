package com.github.mangila.library.author.graphql;

import jakarta.json.JsonObject;
import java.util.List;

public record AuthorGraphqlDto(
    String id, JsonObject openLibraryJson, List<String> books, List<String> works) {}
