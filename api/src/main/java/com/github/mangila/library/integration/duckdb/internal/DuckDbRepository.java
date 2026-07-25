package com.github.mangila.library.integration.duckdb.internal;

import jakarta.enterprise.context.ApplicationScoped;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import org.duckdb.DuckDBConnection;
import org.duckdb.DuckDBPreparedStatement;

@ApplicationScoped
public class DuckDbRepository {

  private final DuckDbConnectionManager connectionManager;

  public DuckDbRepository(DuckDbConnectionManager connectionManager) {
    this.connectionManager = connectionManager;
  }

  public void close() {
    connectionManager.close();
  }

  public Optional<String> findById(String id, String sql) {
    try (DuckDBConnection connection = connectionManager.getConnection();
        DuckDBPreparedStatement statement = connection.prepare(sql)) {
      statement.setString(1, id);
      statement.setString(2, id);
      try (ResultSet rs = statement.executeQuery()) {
        if (rs.next()) {
          final String json = rs.getString("json");
          return Optional.ofNullable(json);
        }
        return Optional.empty();
      }
    } catch (SQLException e) {
      throw new IllegalStateException("DuckDB query failed for id=" + id, e);
    }
  }

  public void init() throws Exception {
    connectionManager.open();
  }
}
