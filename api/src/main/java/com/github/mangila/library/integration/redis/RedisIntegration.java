package com.github.mangila.library.integration.redis;

import com.github.mangila.library.shared.DatasetType;
import io.micrometer.observation.annotation.Observed;
import io.quarkus.logging.Log;
import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.bloom.BloomCommands;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.xerial.snappy.Snappy;

@ApplicationScoped
public class RedisIntegration {

  private static final String KEY_PREFIX = "openlibrary:";
  private static final String AUTHORS_BLOOM_FILTER_KEY = KEY_PREFIX + "bloom:authors";
  private static final String EDITIONS_BLOOM_FILTER_KEY = KEY_PREFIX + "bloom:editions";
  private static final String WORKS_BLOOM_FILTER_KEY = KEY_PREFIX + "bloom:works";

  private final ValueCommands<String, byte[]> openlibraryValueCommands;
  private final BloomCommands<String, String> bloomCommands;

  public RedisIntegration(RedisDataSource redisDataSource) {
    this.openlibraryValueCommands = redisDataSource.value(byte[].class);
    this.bloomCommands = redisDataSource.bloom(String.class, String.class);
  }

  @Observed(
      name = "redis_bloom_exists",
      lowCardinalityKeyValues = {"service", "openlibrary", "integration", "redis"})
  public boolean bloomExists(String id, DatasetType datasetType) {
    final String key =
        switch (datasetType) {
          case AUTHOR -> AUTHORS_BLOOM_FILTER_KEY;
          case EDITION -> EDITIONS_BLOOM_FILTER_KEY;
          case WORK -> WORKS_BLOOM_FILTER_KEY;
        };
    return bloomCommands.bfexists(key, id);
  }

  @Observed(
      name = "redis_get",
      lowCardinalityKeyValues = {"service", "openlibrary", "integration", "redis"})
  public Optional<String> get(String id) {
    try {
      id = KEY_PREFIX + id;
      final byte[] compressed = openlibraryValueCommands.get(id);
      if (compressed == null) {
        return Optional.empty();
      }
      final byte[] uncompressed = Snappy.uncompress(compressed);
      return new String(uncompressed, StandardCharsets.UTF_8).describeConstable();
    } catch (IOException e) {
      Log.error("ERR", e);
      return Optional.empty();
    }
  }

  @Observed(
      name = "redis_put",
      lowCardinalityKeyValues = {"service", "openlibrary", "integration", "redis"})
  public boolean put(String id, String json) {
    try {
      id = KEY_PREFIX + id;
      final byte[] compressed = Snappy.compress(json, StandardCharsets.UTF_8);
      openlibraryValueCommands.set(id, compressed);
      return true;
    } catch (IOException e) {
      Log.error("ERR", e);
    }
    return false;
  }
}
