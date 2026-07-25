package com.github.mangila.library.author.application;

import com.github.mangila.library.shared.StringCollection;
import io.github.mangila.ensure4j.Ensure;
import java.util.Map;
import java.util.UUID;

public record Author(
    UUID id,
    String openLibraryKey,
    StringCollection books,
    StringCollection works,
    Map<String, Object> openLibraryJson) {

  public Author {
    Ensure.notNull(id, "author id must not be null");
    Ensure.notBlank(openLibraryKey, "openlibrary key must not be blank");
    Ensure.notEmpty(openLibraryJson, "openlibrary json must not be empty");
  }
}
