package com.github.mangila.library.integration.jobrunr.application;

import static org.jobrunr.scheduling.JobBuilder.aJob;
import static org.jobrunr.scheduling.RecurringJobBuilder.*;

import com.github.mangila.library.config.DatasetConfig;
import com.github.mangila.library.integration.huggingface.SplitType;
import com.github.mangila.library.integration.jobrunr.job.DatasetImportJobRequest;
import com.github.mangila.library.integration.jobrunr.job.StagingDeleteJobRequest;
import com.github.mangila.library.integration.jobrunr.job.DatasetProcessJobRequest;
import com.github.mangila.library.integration.openlibrary.OpenLibraryType;
import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.jobrunr.jobs.JobId;
import org.jobrunr.scheduling.JobRequestScheduler;
import org.jobrunr.scheduling.cron.Cron;

@ApplicationScoped
public class JobRunrScheduler {

  private final JobRequestScheduler jobRequestScheduler;
  private final DatasetConfig datasetConfig;

  public JobRunrScheduler(
      JobRequestScheduler jobRequestScheduler, DatasetConfig datasetConfig) {
    this.jobRequestScheduler = jobRequestScheduler;
    this.datasetConfig = datasetConfig;
  }

  public void onApplicationStart(@Observes StartupEvent event) {
    jobRequestScheduler.createRecurrently(
        aRecurringJob()
            .withName("Staging delete")
            .withCron(Cron.every5minutes())
            .withLabels(StagingDeleteJobRequest.LABELS)
            .withJobRequest(new StagingDeleteJobRequest()));
    Log.infof("Scheduled staging delete");
  }

  public JobId scheduleDatasetImport(SplitType split) {
    final FilePath filePath = getFilePath(openLibraryType);
    Log.infof("Scheduling file import: %s", filePath);
    return jobRequestScheduler.create(
        aJob()
            .withName("Import: %s".formatted(openLibraryType.getFileName()))
            .withAmountOfRetries(3)
            .withLabels(DatasetImportJobRequest.LABELS)
            .withJobRequest(new DatasetImportJobRequest(filePath)));
  }

  public JobId scheduleStagingProcessing(OpenLibraryType openLibraryType, int limit) {
    Log.infof("Scheduling file processing: %s", openLibraryType);
    return jobRequestScheduler.create(
        aJob()
            .withName("Staging Process: %s".formatted(openLibraryType))
            .withAmountOfRetries(10)
            .withLabels(DatasetProcessJobRequest.LABELS)
            .withJobRequest(new DatasetProcessJobRequest(openLibraryType, limit)));
  }
}
