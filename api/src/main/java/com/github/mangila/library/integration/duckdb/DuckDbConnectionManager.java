package com.github.mangila.library.integration.duckdb;

import com.github.mangila.library.config.DatasetConfig;
import io.quarkus.logging.Log;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import org.duckdb.DuckDBConnection;
import org.intellij.lang.annotations.Language;

@ApplicationScoped
public class DuckDbConnectionManager {

  private static final String DATABASE_JDBC_URL = "jdbc:duckdb:memory:openlibrary";

  private final DatasetConfig datasetConfig;
  private DuckDBConnection anchorConnection;

  public DuckDbConnectionManager(DatasetConfig datasetConfig) {
    this.datasetConfig = datasetConfig;
  }

  public void destroy(@Observes ShutdownEvent event) {
    Log.info("Destroying DuckDB connection");
    DuckDBConnection current = this.anchorConnection;
    this.anchorConnection = null;
    if (current != null) {
      try {
        current.close();
      } catch (SQLException _) {
        // do nothing
      }
    }
  }

  public DuckDBConnection getConnection() throws SQLException {
    return this.anchorConnection.duplicate();
  }

  public void init(@Observes StartupEvent event) throws Exception {
    Log.infof("Initializing DuckDB connection: %s", DATABASE_JDBC_URL);
    this.anchorConnection = DuckDBConnection.newConnection(DATABASE_JDBC_URL, false, createProps());
    try (Statement statement = anchorConnection.createStatement()) {
      @Language("DuckDB")
      final String sql =
          """
                      CREATE SECRET http_auth (
                          TYPE http,
                          BEARER_TOKEN '%s'
                      );
          """;
      statement.execute(sql.formatted(datasetConfig.hfToken().get()));
    }
  }

  private Properties createProps() {
    final Properties duckDbProps = new Properties();
    duckDbProps.setProperty("http_timeout", "60");
    duckDbProps.setProperty("http_retries", "5");
    duckDbProps.setProperty("http_retry_wait_ms", "5000");
    duckDbProps.setProperty("worker_threads", "4");
    duckDbProps.setProperty("async_threads", "4");
    return duckDbProps;
  }
}
