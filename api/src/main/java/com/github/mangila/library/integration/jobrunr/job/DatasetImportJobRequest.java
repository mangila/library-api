package com.github.mangila.library.integration.jobrunr.job;

import com.github.mangila.library.shared.DatasetType;
import io.github.mangila.ensure4j.Ensure;
import java.util.List;
import org.jobrunr.jobs.lambdas.JobRequest;

public record DatasetImportJobRequest(DatasetType datasetType) implements JobRequest {

  public static final List<String> LABELS = List.of("dataset", "import");

  public DatasetImportJobRequest {
    Ensure.notNull(datasetType);
  }

  @Override
  public Class<DatasetImportJobHandler> getJobRequestHandler() {
    return DatasetImportJobHandler.class;
  }
}
