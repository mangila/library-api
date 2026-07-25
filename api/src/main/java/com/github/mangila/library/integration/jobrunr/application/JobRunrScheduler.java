package com.github.mangila.library.integration.jobrunr.application;

import static org.jobrunr.scheduling.JobBuilder.aJob;
import static org.jobrunr.scheduling.RecurringJobBuilder.aRecurringJob;

import com.github.mangila.library.integration.jobrunr.job.DatasetImportJobRequest;
import com.github.mangila.library.integration.jobrunr.job.DatasetProcessJobRequest;
import com.github.mangila.library.shared.DatasetType;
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

  public JobId scheduleDatasetImport(DatasetType split) {
    return jobRequestScheduler.create(
        aJob()
            .withName("Dataset Import: %s".formatted(split))
            .withAmountOfRetries(3)
            .withLabels(DatasetImportJobRequest.LABELS)
            .withJobRequest(new DatasetImportJobRequest(split)));
  }

  public JobId scheduleDatasetProcess(int limit) {
    return jobRequestScheduler.create(
        aJob()
            .withName("Dataset Process")
            .withAmountOfRetries(10)
            .withLabels(DatasetProcessJobRequest.LABELS)
            .withJobRequest(new DatasetProcessJobRequest(limit)));
  }

  public void scheduleRecurrently(@Observes StartupEvent event) {
    jobRequestScheduler.createRecurrently(
        aRecurringJob()
            .withName("Dataset Process")
            .withCron(Cron.every5minutes())
            .withAmountOfRetries(3)
            .withLabels(DatasetProcessJobRequest.LABELS)
            .withJobRequest(new DatasetProcessJobRequest(2048)));
  }
}
