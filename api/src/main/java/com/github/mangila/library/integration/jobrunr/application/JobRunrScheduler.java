package com.github.mangila.library.integration.jobrunr.application;

import static org.jobrunr.scheduling.JobBuilder.aJob;
import static org.jobrunr.scheduling.RecurringJobBuilder.*;

import com.github.mangila.library.integration.huggingface.SplitType;
import com.github.mangila.library.integration.jobrunr.job.DatasetImportJobRequest;
import com.github.mangila.library.integration.jobrunr.job.DatasetProcessJobRequest;
import com.github.mangila.library.integration.jobrunr.job.StagingDeleteJobRequest;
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

  public JobRunrScheduler(JobRequestScheduler jobRequestScheduler) {
    this.jobRequestScheduler = jobRequestScheduler;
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
    final String fileName = split.getFileName();
    Log.infof("Scheduling dataset import: %s", fileName);
    return jobRequestScheduler.create(
        aJob()
            .withName("Import Dataset: %s".formatted(fileName))
            .withAmountOfRetries(3)
            .withLabels(DatasetImportJobRequest.LABELS)
            .withJobRequest(new DatasetImportJobRequest(split)));
  }

  public JobId scheduleDatasetProcess(SplitType split, int limit) {
    Log.infof("Scheduling file processing: %s", split);
    return jobRequestScheduler.create(
        aJob()
            .withName("Dataset Process: %s".formatted(split))
            .withAmountOfRetries(10)
            .withLabels(DatasetProcessJobRequest.LABELS)
            .withJobRequest(new DatasetProcessJobRequest(split, limit)));
  }
}
