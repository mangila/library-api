package com.github.mangila.library.staging;

import com.github.mangila.library.author.application.Author;
import com.github.mangila.library.author.application.AuthorService;
import com.github.mangila.library.author.application.provider.AuthorProvider;
import com.github.mangila.library.integration.huggingface.SplitType;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class StagingRouter {

  private final AuthorProvider authorProvider;
  private final AuthorService authorService;

  public StagingRouter(AuthorProvider authorProvider, AuthorService authorService) {
    this.authorProvider = authorProvider;
    this.authorService = authorService;
  }

  public Object createNew(StagingEntity stagingEntity, SplitType split) {
    return switch (split) {
      case AUTHOR -> authorProvider.get(stagingEntity);
      case EDITION -> throw new UnsupportedOperationException("Edition not supported");
      case WORK -> throw new UnsupportedOperationException("Work not supported");
    };
  }

  @SuppressWarnings("unchecked")
  public int saveAll(List<?> batch, SplitType split) {
    switch (split) {
      case AUTHOR -> authorService.saveAll((List<Author>) batch);
      case EDITION -> throw new UnsupportedOperationException("Edition not supported");
      case WORK -> throw new UnsupportedOperationException("Work not supported");
    }
    return batch.size();
  }
}
