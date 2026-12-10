package com.github.mangila.library.integration.jobrunr.rest;

import com.github.mangila.library.config.DatasetConfig;
import com.github.mangila.library.integration.huggingface.SplitType;
import com.github.mangila.library.integration.jobrunr.application.JobRunrScheduler;
import com.github.mangila.library.shared.HttpProblemException;
import io.github.mangila.ensure4j.Ensure;
import jakarta.enterprise.context.ApplicationScoped;
import org.jobrunr.jobs.JobId;

@ApplicationScoped
public class JobRunrRestService {

  private final DatasetConfig datasetConfig;
  private final JobRunrScheduler jobRunrScheduler;

  public JobRunrRestService(DatasetConfig datasetConfig, JobRunrScheduler jobRunrScheduler) {
    this.datasetConfig = datasetConfig;
    this.jobRunrScheduler = jobRunrScheduler;
  }

  public JobScheduledDto scheduleDatasetImport(SplitType split) {
    Ensure.isTrue(
        datasetConfig.importEnabled(),
        () -> HttpProblemException.badRequest("File download is disabled"));
    final JobId jobId = jobRunrScheduler.scheduleDatasetImport(split);
    return JobScheduledDto.from(jobId);
  }

  public JobScheduledDto scheduleDatasetProcess(SplitType split, int limit) {
    Ensure.isTrue(
        datasetConfig.processEnabled(),
        () -> HttpProblemException.badRequest("Processing is disabled"));
    final JobId jobId = jobRunrScheduler.scheduleDatasetProcess(split, limit);
    return JobScheduledDto.from(jobId);
  }
}
