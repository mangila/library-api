package com.github.mangila.library.rest;

import com.github.mangila.library.shared.MdcManager;
import com.github.mangila.library.shared.UuidProvider;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.UUID;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;
import org.jboss.resteasy.reactive.server.ServerResponseFilter;

@ApplicationScoped
public class RestInterceptor {

  private final UuidProvider uuidProvider;

  public RestInterceptor(UuidProvider uuidProvider) {
    this.uuidProvider = uuidProvider;
  }

  @ServerRequestFilter(preMatching = true)
  public void filterRequest(ContainerRequestContext requestContext) {
    final UUID correlationId = uuidProvider.generate();
    MdcManager.setCorrelationId(correlationId);
    requestContext.setProperty("correlationId", correlationId.toString());
  }

  @ServerResponseFilter
  public void filterResponse(
      ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
    try {
      final Object correlationId = requestContext.getProperty("correlationId");
      final MultivaluedMap<String, Object> responseContextHeaders = responseContext.getHeaders();
      responseContextHeaders.add(MdcManager.CORRELATION_ID_HEADER_KEY, correlationId);
    } finally {
      MdcManager.removeCorrelationId();
    }
  }
}
