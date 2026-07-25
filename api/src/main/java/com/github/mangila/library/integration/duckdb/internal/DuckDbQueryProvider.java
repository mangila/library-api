package com.github.mangila.library.integration.duckdb.internal;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ResourceList;
import io.github.classgraph.ScanResult;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class DuckDbQueryProvider {

  private final Map<DuckDbQuery, String> queries;

  public DuckDbQueryProvider() {
    this.queries = new HashMap<>();
  }

  public String getQuery(DuckDbQuery query) {
    return queries.get(query);
  }

  public void init() {
    try (ScanResult scanResult = new ClassGraph().enableClasspath().acceptPaths("sql").scan()) {
      ResourceList sqlResources = scanResult.getResourcesWithExtension("sql");
      sqlResources.forEachByteArrayIgnoringIOException((resource, byteArray) -> {
        final String sql = new String(byteArray, StandardCharsets.UTF_8);
        DuckDbQuery duckDbQuery = DuckDbQuery.fromPath(resource.getPath());
        Log.infof("Loaded query: %s", duckDbQuery);
        queries.put(duckDbQuery, sql);
      });
    }
  }
}
