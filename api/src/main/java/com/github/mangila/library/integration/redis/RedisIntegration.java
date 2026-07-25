package com.github.mangila.library.integration.redis;

import io.micrometer.observation.annotation.Observed;
import io.quarkus.logging.Log;
import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.xerial.snappy.Snappy;

@ApplicationScoped
public class RedisIntegration {

  private static final String KEY_PREFIX = "openlibrary:";

  private final ValueCommands<String, byte[]> openlibraryValueCommands;

  public RedisIntegration(RedisDataSource redisDataSource) {
    this.openlibraryValueCommands = redisDataSource.value(byte[].class);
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
