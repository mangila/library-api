package com.github.mangila.library.integration.jobrunr.job;

import com.github.mangila.library.integration.huggingface.HuggingFaceClient;
import com.github.mangila.library.integration.huggingface.SplitType;
import com.github.mangila.library.shared.ProgressInputStream;
import com.github.mangila.library.staging.StagingService;
import io.github.mangila.ensure4j.Ensure;
import io.netty.handler.codec.http.HttpHeaderNames;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;
import org.apache.commons.io.FileUtils;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.RestResponse;
import org.jobrunr.jobs.context.JobContext;
import org.jobrunr.jobs.context.JobDashboardProgressBar;
import org.jobrunr.jobs.lambdas.JobRequestHandler;
import org.jobrunr.server.runner.ThreadLocalJobContext;

@ApplicationScoped
public class DatasetImportJobHandler implements JobRequestHandler<DatasetImportJobRequest> {

  private final HuggingFaceClient huggingFaceClient;
  private final StagingService stagingService;

  public DatasetImportJobHandler(
      @RestClient HuggingFaceClient huggingFaceClient, StagingService stagingService) {
    this.huggingFaceClient = huggingFaceClient;
    this.stagingService = stagingService;
  }

  @Override
  public void run(DatasetImportJobRequest jobRequest) throws IOException {
    final JobContext jobContext = ThreadLocalJobContext.getJobContext();
    final SplitType split = jobRequest.split();
    final String fileName = split.getFileName();
    final long contentLength =
        jobContext.runStepOnce(
            "Get file metadata: %s".formatted(fileName),
            () -> {
              try (Response response = huggingFaceClient.head(fileName)) {
                Ensure.isTrue(
                    response.getStatus() == 200,
                    "response must be 200 but was %s".formatted(response.getStatus()));
                final MultivaluedMap<String, String> headers = response.getStringHeaders();
                headers.forEach(
                    (key, value) -> jobContext.logger().info("%s: %s".formatted(key, value)));
                final String acceptRanges =
                    headers.getFirst(HttpHeaderNames.ACCEPT_RANGES.toString());
                Ensure.equalTo(
                    acceptRanges,
                    "bytes",
                    HttpHeaderNames.ACCEPT_RANGES + " header must equal to 'bytes'");
                return parseContentLength(headers);
              }
            });
    final long currentRange = getCurrentRange(jobContext);
    final String rangeHeaderValue = getRangeHeaderValue(currentRange, contentLength - 1);
    final JobDashboardProgressBar jobDashboardProgressBar = jobContext.progressBar(contentLength);
    jobDashboardProgressBar.setProgress(currentRange);
    final Instant startExecution = Instant.now();
    Consumer<Long> progressCallback =
        transferred -> {
          final long newRange = currentRange + transferred;
          jobDashboardProgressBar.setProgress(newRange);
          setCurrentRange(jobContext, newRange);
          final Instant progressExecution = Instant.now();
          final Duration duration = Duration.between(startExecution, progressExecution);
          final long elapsedSeconds = Math.max(1, duration.toSeconds());
          final long bytesPerSecond = transferred / elapsedSeconds;
          final String etaString = getEta(newRange, contentLength, bytesPerSecond);
          jobContext
              .logger()
              .info(
                  """
                  %s / %s (%s) - %s
                  %s
                  %s
                  """
                      .formatted(
                          FileUtils.byteCountToDisplaySize(newRange),
                          FileUtils.byteCountToDisplaySize(contentLength),
                          FileUtils.byteCountToDisplaySize(bytesPerSecond) + "/s",
                          jobDashboardProgressBar.getProgressAsPercentage() + "%",
                          newRange < contentLength
                              ? getRangeHeaderValue(newRange, contentLength - 1)
                              : "No remaining bytes",
                          etaString));
        };
    jobContext
        .logger()
        .info(
            """
            Content length: %s
            Range header: %s
            """
                .formatted(FileUtils.byteCountToDisplaySize(contentLength), rangeHeaderValue));
    try (final RestResponse<InputStream> response = huggingFaceClient.download(fileName)) {
      Ensure.isTrue(response.hasEntity());
      try (ProgressInputStream progressInputStream =
              new ProgressInputStream(response.getEntity(), contentLength, progressCallback);
          GZIPInputStream gzip =
              new GZIPInputStream(progressInputStream, (int) (FileUtils.ONE_KB * 32)); ) {
        final long estimatedDecompressedSize = contentLength * 8;
        long rows =
            stagingService.copyToPostgres(gzip, estimatedDecompressedSize, progressCallback);
        jobContext.logger().info("Imported: %s rows".formatted(rows));
      }
    }
    jobContext.logger().info("File download complete: %s".formatted(fileName));
  }

  private long getCurrentRange(JobContext jobContext) {
    return Objects.requireNonNullElse(jobContext.getMetadata("currentRange"), 0L);
  }

  private String getEta(long transferred, long total, long bytesPerSecond) {
    if (bytesPerSecond <= 0) {
      return "ETA unknown";
    }
    final long remainingBytes = total - transferred;
    final long remainingSeconds = remainingBytes / bytesPerSecond;
    final Duration eta = Duration.ofSeconds(remainingSeconds);
    final long hours = eta.toHours();
    final long minutes = eta.toMinutesPart();
    final long seconds = eta.toSecondsPart();
    if (hours > 0) {
      return String.format("%dh %02dm %02ds", hours, minutes, seconds);
    } else if (minutes > 0) {
      return String.format("%dm %02ds", minutes, seconds);
    } else {
      return String.format("%ds", seconds);
    }
  }

  private String getRangeHeaderValue(long currentRange, long lastByteIndex) {
    Ensure.inRange(currentRange, 0, lastByteIndex);
    return "bytes=%s-%s".formatted(currentRange, lastByteIndex);
  }

  private long parseContentLength(MultivaluedMap<String, String> headers) {
    final String length = headers.getFirst(HttpHeaderNames.CONTENT_LENGTH.toString());
    Ensure.notBlank(length, HttpHeaderNames.CONTENT_LENGTH + " must be present");
    final long contentLength = Long.parseLong(length);
    Ensure.positive(contentLength, HttpHeaderNames.CONTENT_LENGTH + " value must be positive");
    return contentLength;
  }

  private void setCurrentRange(JobContext jobContext, long currentRange) {
    jobContext.saveMetadata("currentRange", currentRange);
  }
}
