package com.github.mangila.library.application;

import com.github.mangila.library.integration.duckdb.DuckDbIntegration;
import com.github.mangila.library.integration.meilisearch.MeiliSearchIntegration;
import com.github.mangila.library.integration.redis.RedisIntegration;
import com.github.mangila.library.shared.DatasetType;
import com.github.mangila.library.shared.validation.OpenLibraryId;
import com.meilisearch.sdk.model.MultiSearchResult;
import com.meilisearch.sdk.model.Results;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
public class OpenLibraryService {

  private final OpenLibraryCache openLibraryCache;
  private final RedisIntegration redisIntegration;
  private final DuckDbIntegration duckDbIntegration;
  private final MeiliSearchIntegration meiliSearchIntegration;
  private final boolean bloomFilterEnabled;

  public OpenLibraryService(
      ApplicationConfig applicationConfig,
      OpenLibraryCache openLibraryCache,
      RedisIntegration redisIntegration,
      DuckDbIntegration duckDbIntegration,
      MeiliSearchIntegration meiliSearchIntegration) {
    this.openLibraryCache = openLibraryCache;
    this.redisIntegration = redisIntegration;
    this.duckDbIntegration = duckDbIntegration;
    this.bloomFilterEnabled = applicationConfig.enableBloomFilter();
    this.meiliSearchIntegration = meiliSearchIntegration;
  }

  public Optional<String> findByIdOptional(DatasetType type, @OpenLibraryId String id) {
    Optional<String> l1 = openLibraryCache.get(id);
    if (l1.isPresent()) {
      return l1;
    }
    Log.infof("L1 CACHE MISS: %s", id);
    if (bloomFilterEnabled) {
      final boolean exists = redisIntegration.bloomExists(type.appendPrefix(id), type);
      if (!exists) {
        Log.infof("BLOOM_FILTER_MISS: %s", id);
        return Optional.empty();
      }
    }
    return redisIntegration
        .get(id)
        .map(json -> {
          openLibraryCache.put(id, json);
          return json;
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

  public Results<MultiSearchResult> search(String query) {
    return meiliSearchIntegration.search(query);
  }
}
