package com.github.mangila.library.shared.exception;

import io.netty.handler.codec.http.HttpHeaderNames;
import io.quarkiverse.httpproblem.ExceptionMapperBase;
import io.quarkiverse.httpproblem.HttpProblem;
import io.quarkiverse.httpproblem.postprocessing.PostProcessorsRegistry;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import java.net.URI;
import java.time.Duration;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;

@Provider
public class TimeoutExceptionMapper extends ExceptionMapperBase<TimeoutException> {

  private static final URI DEFAULT_TYPE = URI.create("about:blank");

  @Inject
  public TimeoutExceptionMapper(PostProcessorsRegistry postProcessorsRegistry) {
    super(postProcessorsRegistry);
  }

  @Override
  protected HttpProblem toProblem(TimeoutException exception) {
    final Duration retryAfter = Duration.ofSeconds(10);
    final Response.Status status = Response.Status.REQUEST_TIMEOUT;
    return HttpProblem.builder()
        .withType(DEFAULT_TYPE)
        .withStatus(status)
        .withTitle("Timeout")
        .withDetail(status.getReasonPhrase())
        .withHeader(HttpHeaderNames.RETRY_AFTER.toString(), retryAfter.toSeconds())
        .build();
  }
}
