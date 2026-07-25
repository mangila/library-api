package com.github.mangila.library.integration.jobrunr.rest;

import com.github.mangila.library.config.DatasetConfig;
import com.github.mangila.library.integration.jobrunr.application.JobRunrScheduler;
import com.github.mangila.library.integration.openlibrary.OpenLibraryType;
import com.github.mangila.library.shared.HttpProblemException;
import io.github.mangila.ensure4j.Ensure;
import jakarta.enterprise.context.ApplicationScoped;
import org.jobrunr.jobs.JobId;

@ApplicationScoped
public class JobRunrRestService {

  private final DatasetConfig datasetConfig;
  private final JobRunrScheduler jobRunrScheduler;

  public JobRunrRestService(
          DatasetConfig datasetConfig, JobRunrScheduler jobRunrScheduler) {
    this.datasetConfig = datasetConfig;
    this.jobRunrScheduler = jobRunrScheduler;
  }

  public JobScheduledDto scheduleFileDownload(OpenLibraryType openLibraryType) {
    Ensure.isTrue(
        datasetConfig.downloadEnabled(),
        () -> HttpProblemException.badRequest("File download is disabled"));
    final JobId jobId = jobRunrScheduler.scheduleFileDownload(openLibraryType);
    return JobScheduledDto.from(jobId);
  }

  public JobScheduledDto scheduleFileImport(OpenLibraryType openLibraryType) {
    Ensure.isTrue(
        datasetConfig.importEnabled(),
        () -> HttpProblemException.badRequest("Import is disabled"));
    final JobId jobId = jobRunrScheduler.scheduleDatasetImport(openLibraryType);
    return JobScheduledDto.from(jobId);
  }

  public JobScheduledDto scheduleStagingProcessing(OpenLibraryType openLibraryType, int limit) {
    Ensure.isTrue(
        datasetConfig.processEnabled(),
        () -> HttpProblemException.badRequest("Processing is disabled"));
    final JobId jobId = jobRunrScheduler.scheduleStagingProcessing(openLibraryType, limit);
    return JobScheduledDto.from(jobId);
  }
}
