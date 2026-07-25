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
import org.eclipse.microprofile.faulttolerance.exceptions.BulkheadException;

@Provider
public class BulkHeadExceptionMapper extends ExceptionMapperBase<BulkheadException> {

  private static final URI DEFAULT_TYPE = URI.create("about:blank");

  @Inject
  public BulkHeadExceptionMapper(PostProcessorsRegistry postProcessorsRegistry) {
    super(postProcessorsRegistry);
  }

  @Override
  protected HttpProblem toProblem(BulkheadException exception) {
    final Duration retryAfter = Duration.ofSeconds(10);
    final Response.Status status = Response.Status.TOO_MANY_REQUESTS;
    return HttpProblem.builder()
        .withType(DEFAULT_TYPE)
        .withStatus(status)
        .withTitle("Too Many Requests: BULKHEAD")
        .withDetail(status.getReasonPhrase())
        .withHeader(HttpHeaderNames.RETRY_AFTER.toString(), retryAfter.toSeconds())
        .build();
  }
}
