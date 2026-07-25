package com.github.mangila.library.application;

import com.github.mangila.library.integration.duckdb.DuckDbIntegration;
import com.github.mangila.library.integration.redis.RedisIntegration;
import com.github.mangila.library.shared.DatasetType;
import com.github.mangila.library.shared.validation.OpenLibraryId;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
public class OpenLibraryService {

  private final ApplicationConfig applicationConfig;
  private final OpenLibraryCache openLibraryCache;
  private final RedisIntegration redisIntegration;
  private final DuckDbIntegration duckDbIntegration;

  public OpenLibraryService(
      ApplicationConfig applicationConfig,
      OpenLibraryCache openLibraryCache,
      RedisIntegration redisIntegration,
      DuckDbIntegration duckDbIntegration) {
    this.applicationConfig = applicationConfig;
    this.openLibraryCache = openLibraryCache;
    this.redisIntegration = redisIntegration;
    this.duckDbIntegration = duckDbIntegration;
  }

  public Optional<String> findByIdOptional(DatasetType type, @OpenLibraryId String id) {
    return openLibraryCache
        .get(id)
        .or(() -> {
          Log.info("L1 CACHE MISS");
          return redisIntegration
              .get(id)
              .map(json -> {
                openLibraryCache.put(id, json);
                return json;
              });
        })
        .or(() -> {
          Log.info("L2 CACHE MISS");
          return duckDbIntegration
              .findById(type, type.appendPrefix(id))
              .map(json -> {
                openLibraryCache.put(id, json);
                redisIntegration.put(id, json);
                return json;
              });
        });
  }
}
