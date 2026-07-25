package com.github.mangila.library.integration.duckdb;

import static com.github.mangila.library.integration.duckdb.internal.DuckDbQuery.*;

import com.github.mangila.library.integration.duckdb.internal.DuckDbQueryProvider;
import com.github.mangila.library.integration.duckdb.internal.DuckDbRepository;
import com.github.mangila.library.shared.DatasetType;
import io.micrometer.observation.annotation.Observed;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.eclipse.microprofile.faulttolerance.Bulkhead;
import org.eclipse.microprofile.faulttolerance.Timeout;

@ApplicationScoped
public class DuckDbIntegration {

  private final DuckDbRepository duckDbRepository;
  private final DuckDbQueryProvider duckDbQueryProvider;

  public DuckDbIntegration(
      DuckDbRepository duckDbRepository, DuckDbQueryProvider duckDbQueryProvider) {
    this.duckDbRepository = duckDbRepository;
    this.duckDbQueryProvider = duckDbQueryProvider;
  }

  @Observed(
      name = "duckdb_find_by_id",
      lowCardinalityKeyValues = {"service", "openlibrary", "integration", "duckdb"})
  @Bulkhead(value = 4)
  @Timeout(value = 45, unit = ChronoUnit.SECONDS)
  public Optional<String> findById(DatasetType datasetType, String id) {
    return switch (datasetType) {
      case AUTHOR -> duckDbRepository.findById(id, duckDbQueryProvider.getQuery(AUTHOR_FIND_BY_ID));
      case EDITION ->
          duckDbRepository.findById(id, duckDbQueryProvider.getQuery(EDITION_FIND_BY_ID));
      case WORK -> duckDbRepository.findById(id, duckDbQueryProvider.getQuery(WORK_FIND_BY_ID));
    };
  }

  public void init() throws Exception {
    duckDbQueryProvider.init();
    duckDbRepository.init();
  }

  public void shutdown() {
    duckDbRepository.close();
  }
}
