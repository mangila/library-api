package com.github.mangila.library.integration.jobrunr.job;

import java.util.List;
import org.jobrunr.jobs.lambdas.JobRequest;

public record DatasetProcessJobRequest(int limit) implements JobRequest {

  public static final List<String> LABELS = List.of("dataset", "process");

  @Override
  public Class<DatasetProcessJobHandler> getJobRequestHandler() {
    return DatasetProcessJobHandler.class;
  }
}
