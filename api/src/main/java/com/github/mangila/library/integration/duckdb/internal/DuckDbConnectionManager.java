package com.github.mangila.library.integration.duckdb.internal;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.SQLException;
import java.util.Properties;
import org.duckdb.DuckDBConnection;
import org.duckdb.DuckDBDriver;

@ApplicationScoped
public class DuckDbConnectionManager {

  private static final String DATABASE_JDBC_URL = "jdbc:duckdb:memory:library";

  private DuckDBConnection anchorConnection;

  public void close() {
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

  public void open() throws Exception {
    Log.infof("Initializing DuckDB connection: %s", DATABASE_JDBC_URL);
    this.anchorConnection = DuckDBConnection.newConnection(DATABASE_JDBC_URL, false, createProps());
  }

  private Properties createProps() {
    final Properties duckDbProps = new Properties();
    // duckdb
    duckDbProps.setProperty("http_timeout", "60");
    duckDbProps.setProperty("http_retries", "5");
    duckDbProps.setProperty("http_retry_wait_ms", "5000");
    duckDbProps.setProperty("worker_threads", "4");
    duckDbProps.setProperty("async_threads", "4");
    duckDbProps.setProperty("memory_limit", "1GB");
    // jdbc
    duckDbProps.setProperty(DuckDBDriver.JDBC_STREAM_RESULTS, "true");
    return duckDbProps;
  }
}
