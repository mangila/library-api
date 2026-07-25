package com.github.mangila.library.author.application.provider;

import com.github.mangila.library.author.application.Author;
import com.github.mangila.library.shared.StringCollection;
import com.github.mangila.library.staging.StagingEntity;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Map;

@ApplicationScoped
public class AuthorProvider {

  public Author get(StagingEntity stagingEntity) {
    String id = stagingEntity.getKey();
    id = id.replace("/authors/", "");
    final Map<String, Object> json = stagingEntity.getJson();
    return new Author(id, StringCollection.EMPTY, StringCollection.EMPTY, json);
  }
}
