package com.github.mangila.library.integration.duckdb;

import io.smallrye.config.Secret;
import jakarta.enterprise.context.ApplicationScoped;
import java.sql.PreparedStatement;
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

  public void setHfToken(Secret<String> hfToken, String sql) {
    try (DuckDBConnection connection = connectionManager.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setString(1, hfToken.get());
      statement.execute();
    } catch (SQLException e) {
      throw new IllegalStateException("Failed to set HF_TOKEN", e);
    }
  }
}
