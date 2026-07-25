package com.github.mangila.library.integration.jobrunr.job;

import com.github.mangila.library.staging.StagingEntity;
import com.github.mangila.library.staging.StagingService;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.jobrunr.jobs.context.JobContext;
import org.jobrunr.jobs.lambdas.JobRequestHandler;
import org.jobrunr.server.runner.ThreadLocalJobContext;

@ApplicationScoped
public class DatasetProcessJobHandler implements JobRequestHandler<DatasetProcessJobRequest> {

  private static final int BATCH_THRESHOLD = 128;
  private static final String BATCH_COUNT_METADATA_KEY = "batchCount";
  private static final String SUCCESS_COUNT_METADATA_KEY = "successCount";
  private static final String ERROR_COUNT_METADATA_KEY = "errorCount";

  private final StagingService stagingService;

  public DatasetProcessJobHandler(StagingService stagingService) {
    this.stagingService = stagingService;
  }

  @Override
  public void run(DatasetProcessJobRequest jobRequest) {
    final JobContext jobContext = ThreadLocalJobContext.getJobContext();
    final int limit = jobRequest.limit();
    jobContext.saveMetadataIfAbsent(BATCH_COUNT_METADATA_KEY, 0);
    jobContext.saveMetadataIfAbsent(SUCCESS_COUNT_METADATA_KEY, 0);
    jobContext.saveMetadataIfAbsent(ERROR_COUNT_METADATA_KEY, 0);
    final AtomicInteger batchCount =
        new AtomicInteger(jobContext.getMetadata(BATCH_COUNT_METADATA_KEY));
    final AtomicInteger successCount =
        new AtomicInteger(jobContext.getMetadata(SUCCESS_COUNT_METADATA_KEY));
    final AtomicInteger errorCount =
        new AtomicInteger(jobContext.getMetadata(ERROR_COUNT_METADATA_KEY));
    final List<DatasetProcessType> dataSetProcessBuffer = new ArrayList<>(limit);
    for (int i = 0; i < Integer.MAX_VALUE; i++) {
      final boolean isEmpty =
          QuarkusTransaction.requiringNew()
              .timeout((int) Duration.ofMinutes(3).toSeconds())
              .call(() -> {
                final List<StagingEntity> batch = stagingService.claimBatch(limit);
                if (batch.isEmpty()) {
                  return true;
                }
                for (final StagingEntity stagingEntity : batch) {
                  try {
                    final String type = stagingEntity.getType();
                    final Object domain = stagingService.routeCreateNew(stagingEntity, type);
                    dataSetProcessBuffer.add(new DatasetProcessType(domain, type));
                    successCount.incrementAndGet();
                  } catch (Exception e) {
                    errorCount.incrementAndGet();
                    jobContext
                        .logger()
                        .error("ERR: %s - %s".formatted(stagingEntity.getKey(), e.getMessage()));
                  }
                }
                final int _ = stagingService.routeSaveAll(dataSetProcessBuffer);
                stagingService.deleteAll(batch);
                dataSetProcessBuffer.clear();
                batchCount.incrementAndGet();
                if (shouldLogProgress(batchCount.get())) {
                  jobContext.saveMetadata(SUCCESS_COUNT_METADATA_KEY, successCount.get());
                  jobContext.saveMetadata(ERROR_COUNT_METADATA_KEY, errorCount.get());
                  jobContext.saveMetadata(BATCH_COUNT_METADATA_KEY, batchCount.get());
                  jobContext
                      .logger()
                      .info(
                          """
                          ---
                          Success: %s
                          Errors: %s
                          Batches: %s
                          """
                              .formatted(successCount.get(), errorCount.get(), batchCount.get()));
                }
                return false;
              });
      if (isEmpty) {
        jobContext
            .logger()
            .info(
                """
                ---
                Success: %s
                Errors: %s
                Batches: %s
                """
                    .formatted(successCount.get(), errorCount.get(), batchCount.get()));
        break;
      }
    }
  }

  private boolean shouldLogProgress(int batchCount) {
    return batchCount % BATCH_THRESHOLD == 0;
  }

  public record DatasetProcessType(Object domain, String type) {}
}
