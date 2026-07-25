package com.github.mangila.library.rest;

import com.github.mangila.library.shared.validation.OpenLibraryId;
import com.meilisearch.sdk.model.MultiSearchResult;
import com.meilisearch.sdk.model.Results;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestResponse;
import tools.jackson.databind.JsonNode;

@Path("api/v1/openlibrary")
public class OpenLibraryRestResource {

  private final OpenLibraryRestService openLibraryRestService;

  public OpenLibraryRestResource(OpenLibraryRestService openLibraryRestService) {
    this.openLibraryRestService = openLibraryRestService;
  }

  @Path("/{id}")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @RunOnVirtualThread
  public RestResponse<JsonNode> findById(@PathParam("id") @OpenLibraryId String id) {
    final JsonNode dto = openLibraryRestService.findByIdOrThrow(id);
    return RestResponse.ok(dto);
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @RunOnVirtualThread
  public RestResponse<Results<MultiSearchResult>> search(@QueryParam("query") String query) {
    final Results<MultiSearchResult> result = openLibraryRestService.search(query);
    return RestResponse.ok(result);
  }
}
