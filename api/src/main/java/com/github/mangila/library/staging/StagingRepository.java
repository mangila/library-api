package com.github.mangila.library.staging;

import io.agroal.api.AgroalDataSource;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import org.apache.commons.io.FileUtils;
import org.postgresql.PGConnection;
import org.postgresql.copy.CopyManager;

@ApplicationScoped
public class StagingRepository implements PanacheRepositoryBase<StagingEntity, String> {

  private final AgroalDataSource agroalDataSource;

  public StagingRepository(AgroalDataSource agroalDataSource) {
    this.agroalDataSource = agroalDataSource;
  }

  public long copyToPostgres(InputStream stream) {
    try (Connection connection = agroalDataSource.getConnection();
        InputStream resourceAsStream =
            Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("db/scripts/copy.sql"); ) {
      final PGConnection pgConnection = connection.unwrap(PGConnection.class);
      final CopyManager copyManager = pgConnection.getCopyAPI();
      final String sql = new String(resourceAsStream.readAllBytes(), StandardCharsets.UTF_8);
      return copyManager.copyIn(sql, stream, (int) FileUtils.ONE_KB * 256);
    } catch (IOException | SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
