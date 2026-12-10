package com.github.mangila.library.author.application;

import com.github.mangila.library.shared.StringCollection;
import io.github.mangila.ensure4j.Ensure;
import java.util.Map;

public record Author(
    String id,
    StringCollection books,
    StringCollection works,
    Map<String, Object> openLibraryJson) {

  public Author {
    Ensure.notBlank(id, "id must not be blank");
    Ensure.notEmpty(openLibraryJson, "openlibrary json must not be empty");
  }
}
