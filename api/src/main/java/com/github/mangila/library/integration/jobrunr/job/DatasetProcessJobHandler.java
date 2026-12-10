package com.github.mangila.library.integration.jobrunr.job;

import com.github.mangila.library.integration.huggingface.SplitType;
import com.github.mangila.library.staging.StagingEntity;
import com.github.mangila.library.staging.StagingService;
import io.quarkus.hibernate.orm.panache.Panache;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.persistence.EntityManager;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.jobrunr.jobs.context.JobContext;
import org.jobrunr.jobs.lambdas.JobRequestHandler;
import org.jobrunr.server.runner.ThreadLocalJobContext;

@ApplicationScoped
public class DatasetProcessJobHandler implements JobRequestHandler<DatasetProcessJobRequest> {

  private static final String BATCH_COUNT_METADATA_KEY = "batchCount";
  private static final String SUCCESS_COUNT_METADATA_KEY = "successCount";
  private static final String ERROR_COUNT_METADATA_KEY = "errorCount";

  private final StagingService stagingService;

  public DatasetProcessJobHandler(StagingService stagingService) {
    this.stagingService = stagingService;
  }

  @Override
  @ActivateRequestContext
  public void run(DatasetProcessJobRequest jobRequest) {
    final JobContext jobContext = ThreadLocalJobContext.getJobContext();
    final int limit = jobRequest.limit();
    final SplitType split = jobRequest.split();
    jobContext.saveMetadataIfAbsent(BATCH_COUNT_METADATA_KEY, 0);
    jobContext.saveMetadataIfAbsent(SUCCESS_COUNT_METADATA_KEY, 0);
    jobContext.saveMetadataIfAbsent(ERROR_COUNT_METADATA_KEY, 0);
    final AtomicInteger batchCount =
        new AtomicInteger(jobContext.getMetadata(BATCH_COUNT_METADATA_KEY));
    final AtomicInteger successCount =
        new AtomicInteger(jobContext.getMetadata(SUCCESS_COUNT_METADATA_KEY));
    final AtomicInteger errorCount =
        new AtomicInteger(jobContext.getMetadata(ERROR_COUNT_METADATA_KEY));
    while (!Thread.currentThread().isInterrupted()) {
      final boolean finished =
          QuarkusTransaction.requiringNew()
              .timeout((int) Duration.ofMinutes(3).toSeconds())
              .call(() -> {
                final List<StagingEntity> batch = stagingService.claimStagedBatch(split, limit);
                if (batch.isEmpty()) {
                  jobContext.logger().info("No more records to process");
                  return true;
                }
                final List<Object> records = new ArrayList<>(batch.size());
                final List<String> ids = new ArrayList<>(batch.size());
                for (final StagingEntity stagingEntity : batch) {
                  try {
                    final Object domain = stagingService.createNew(stagingEntity, split);
                    records.add(domain);
                    ids.add(stagingEntity.getKey());
                    successCount.incrementAndGet();
                  } catch (Exception e) {
                    errorCount.incrementAndGet();
                    jobContext
                        .logger()
                        .error("ERR: %s - %s".formatted(stagingEntity.getKey(), e.getMessage()));
                  }
                }
                jobContext.saveMetadata(SUCCESS_COUNT_METADATA_KEY, successCount.get());
                jobContext.saveMetadata(ERROR_COUNT_METADATA_KEY, errorCount.get());
                jobContext.saveMetadata(BATCH_COUNT_METADATA_KEY, batchCount.incrementAndGet());
                final int _ = stagingService.saveAll(records, split);
                stagingService.markAsProcessed(ids);
                final EntityManager em = Panache.getEntityManager();
                em.flush();
                em.clear();
                if (batchCount.get() % 1000 == 0) {
                  jobContext
                      .logger()
                      .info(
                          """
                          Success: %s
                          Errors: %s
                          Batches: %s
                          """
                              .formatted(successCount.get(), errorCount.get(), batchCount.get()));
                }
                return false;
              });
      if (finished) {
        jobContext
            .logger()
            .info(
                """
                Dataset processing finished.
                Success: %s
                Errors: %s
                Batches: %s
                """
                    .formatted(successCount.get(), errorCount.get(), batchCount.get()));
        Thread.currentThread().interrupt();
        break;
      }
    }
  }
}
