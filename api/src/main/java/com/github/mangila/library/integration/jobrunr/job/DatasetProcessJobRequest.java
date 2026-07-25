package com.github.mangila.library.integration.jobrunr.job;

import com.github.mangila.library.integration.huggingface.SplitType;
import com.github.mangila.library.integration.openlibrary.OpenLibraryType;
import java.util.List;
import org.jobrunr.jobs.lambdas.JobRequest;

public record DatasetProcessJobRequest(SplitType split, int limit)
    implements JobRequest {

  public static final List<String> LABELS = List.of("dataset", "process");

  @Override
  public Class<DatasetProcessJobHandler> getJobRequestHandler() {
    return DatasetProcessJobHandler.class;
  }
}
