package com.github.mangila.library.integration.meilisearch;

import com.meilisearch.sdk.Client;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

@Readiness
@ApplicationScoped
public class MeiliSearchReadiness implements HealthCheck {

  private final Client client;

  public MeiliSearchReadiness(Client client) {
    this.client = client;
  }

  @Override
  public HealthCheckResponse call() {
    return Boolean.TRUE.equals(client.isHealthy())
        ? HealthCheckResponse.up("MeiliSearch is healthy")
        : HealthCheckResponse.down("MeiliSearch is not healthy");
  }
}
