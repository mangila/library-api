package com.github.mangila.library.application;

import com.github.mangila.library.shared.validation.OpenLibraryId;
import io.quarkus.cache.Cache;
import io.quarkus.cache.CacheName;
import io.quarkus.cache.CaffeineCache;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.constraints.NotBlank;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@ApplicationScoped
public class OpenLibraryCache {

  private final CaffeineCache cache;

  public OpenLibraryCache(@CacheName("openlibrary") Cache openLibraryCache) {
    this.cache = openLibraryCache.as(CaffeineCache.class);
  }

  public Optional<String> get(@OpenLibraryId String key) {
    CompletableFuture<Object> future = cache.getIfPresent(key);
    if (future == null) {
      return Optional.empty();
    }
    return Optional.ofNullable((String) future.join());
  }

  public void put(@OpenLibraryId String key, @NotBlank String value) {
    cache.put(key, CompletableFuture.completedFuture(value));
  }
}
