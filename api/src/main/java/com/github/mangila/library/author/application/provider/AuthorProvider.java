package com.github.mangila.library.author.application.provider;

import com.github.mangila.library.author.application.Author;
import com.github.mangila.library.shared.StringCollection;
import com.github.mangila.library.shared.UuidProvider;
import com.github.mangila.library.staging.StagingEntity;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Map;
import java.util.UUID;

@ApplicationScoped
public class AuthorProvider {

  private final UuidProvider uuidProvider;

  public AuthorProvider(UuidProvider uuidProvider) {
    this.uuidProvider = uuidProvider;
  }

  public Author get(StagingEntity stagingEntity) {
    final UUID id = uuidProvider.generate();
    final String openLibraryKey = stagingEntity.getKey();
    final Map<String, Object> json = stagingEntity.getJson();
    return new Author(id, openLibraryKey, StringCollection.EMPTY, StringCollection.EMPTY, json);
  }
}
