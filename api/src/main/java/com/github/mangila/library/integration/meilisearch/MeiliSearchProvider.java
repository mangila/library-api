package com.github.mangila.library.integration.meilisearch;

import com.github.mangila.library.application.ApplicationConfig;
import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.Config;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Produces;

@ApplicationScoped
public class MeiliSearchProvider {

  @Produces
  @ApplicationScoped
  public Client client(ApplicationConfig applicationConfig) {
    final Config config =
        new Config(applicationConfig.meilisearchUrl(), applicationConfig.meilisearchKey().get());
    return new Client(config);
  }
}
