package com.github.mangila.library.integration.jobrunr.job;

import com.github.mangila.library.integration.duckdb.DuckDbConnectionManager;
import com.github.mangila.library.shared.DatasetType;
import com.github.mangila.library.staging.StagingEntity;
import com.github.mangila.library.staging.StagingProvider;
import com.github.mangila.library.staging.StagingService;
import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.duckdb.DuckDBChunkedResult;
import org.duckdb.DuckDBConnection;
import org.duckdb.DuckDBDataChunkReader;
import org.duckdb.DuckDBPreparedStatement;
import org.duckdb.DuckDBReadableVector;
import org.intellij.lang.annotations.Language;
import org.jobrunr.jobs.context.JobContext;
import org.jobrunr.jobs.lambdas.JobRequestHandler;
import org.jobrunr.server.runner.ThreadLocalJobContext;

@ApplicationScoped
public class DatasetImportJobHandler implements JobRequestHandler<DatasetImportJobRequest> {

  private static final int CHUNK_THRESHOLD = 128;
  private static final String CHUNK_COUNT_METADATA_KEY = "chunkCount";
  private static final String ROW_COUNT_METADATA_KEY = "rowCount";

  private final DuckDbConnectionManager duckDbConnectionManager;
  private final StagingService stagingService;
  private final StagingProvider stagingProvider;

  public DatasetImportJobHandler(
      DuckDbConnectionManager duckDbConnectionManager,
      StagingService stagingService,
      StagingProvider stagingProvider) {
    this.duckDbConnectionManager = duckDbConnectionManager;
    this.stagingService = stagingService;
    this.stagingProvider = stagingProvider;
  }

  @Override
  public void run(DatasetImportJobRequest jobRequest) throws IOException, SQLException {
    final JobContext jobContext = ThreadLocalJobContext.getJobContext();
    jobContext.saveMetadataIfAbsent(CHUNK_COUNT_METADATA_KEY, 0);
    jobContext.saveMetadataIfAbsent(ROW_COUNT_METADATA_KEY, 0);
    final DatasetType datasetType = jobRequest.datasetType();
    int chunkCounter = jobContext.getMetadata(CHUNK_COUNT_METADATA_KEY);
    int rowCounter = jobContext.getMetadata(ROW_COUNT_METADATA_KEY);
    final List<StagingEntity> stagingBuffer = new ArrayList<>(2048);
    try (DuckDBConnection duckDbConnection = duckDbConnectionManager.getConnection();
        DuckDBPreparedStatement ps = duckDbConnection.prepare(getDuckDbQuery(datasetType));
        DuckDBChunkedResult result = ps.query()) {
      while (result.nextChunk()) {
        DuckDBDataChunkReader chunk = result.chunk();
        DuckDBReadableVector type = chunk.vector(0);
        DuckDBReadableVector key = chunk.vector(1);
        DuckDBReadableVector revision = chunk.vector(2);
        DuckDBReadableVector lastModified = chunk.vector(3);
        DuckDBReadableVector json = chunk.vector(4);
        chunkCounter++;
        for (long row = 0; row < chunk.rowCount(); row++) {
          String typeValue = type.getString(row);
          String keyValue = key.getString(row);
          String revisionValue = revision.getString(row);
          String lastModifiedValue = lastModified.getString(row);
          String jsonValue = json.getString(row);
          StagingEntity stagingEntity =
              stagingProvider.get(typeValue, keyValue, revisionValue, lastModifiedValue, jsonValue);
          stagingBuffer.add(stagingEntity);
          rowCounter++;
        }
        stagingService.saveAll(stagingBuffer);
        stagingBuffer.clear();
        if (shouldLogProgress(chunkCounter)) {
          jobContext.saveMetadata(CHUNK_COUNT_METADATA_KEY, chunkCounter);
          jobContext.saveMetadata(ROW_COUNT_METADATA_KEY, rowCounter);
          jobContext
              .logger()
              .info(
                  """
                  ---
                  Imported chunks: %s
                  Imported rows: %s
                  """
                      .formatted(chunkCounter, rowCounter));
        }
      }
    } finally {
      jobContext.saveMetadata(CHUNK_COUNT_METADATA_KEY, chunkCounter);
      jobContext.saveMetadata(ROW_COUNT_METADATA_KEY, rowCounter);
    }
  }

  private String getDuckDbQuery(DatasetType datasetType) {
    @Language("DuckDB")
    final String sql =
        """
         SELECT *
                FROM read_csv(
                  'https://huggingface.co/datasets/mangila/openlibrary-dumps/resolve/main/dumps/%s',
                  delim = '\\t',
                  header = true,
                  all_varchar = true
                );
        """
            .formatted(datasetType.getFilename());
    return sql;
  }

  private boolean shouldLogProgress(long chunkCounter) {
    return chunkCounter % CHUNK_THRESHOLD == 0;
  }
}
