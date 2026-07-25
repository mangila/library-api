package com.github.mangila.library.integration.meilisearch;

import com.meilisearch.sdk.Client;
import com.meilisearch.sdk.IndexSearchRequest;
import com.meilisearch.sdk.MultiSearchRequest;
import com.meilisearch.sdk.model.MultiSearchResult;
import com.meilisearch.sdk.model.Results;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MeiliSearchIntegration {

  private final Client client;

  public MeiliSearchIntegration(Client client) {
    this.client = client;
  }

  public Results<MultiSearchResult> search(String query) {
    final IndexSearchRequest authors = new IndexSearchRequest("authors").setQuery(query);
    final IndexSearchRequest editions = new IndexSearchRequest("editions").setQuery(query);
    final IndexSearchRequest works = new IndexSearchRequest("works").setQuery(query);
    final MultiSearchRequest multiSearchRequest =
        new MultiSearchRequest().addQuery(authors).addQuery(works).addQuery(editions);
    return client.multiSearch(multiSearchRequest);
  }
}
