package com.github.mangila.library.graphql;

import com.github.mangila.library.shared.validation.OpenLibraryId;
import io.smallrye.common.annotation.RunOnVirtualThread;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Query;

@GraphQLApi
public class OpenLibraryGraphqlResource {

  private final OpenLibraryGraphqlService service;

  public OpenLibraryGraphqlResource(OpenLibraryGraphqlService service) {
    this.service = service;
  }

  @Query
  @RunOnVirtualThread
  public OpenLibraryGraphqlDto findById(@OpenLibraryId String id) {
    return service.findByIdOrThrow(id);
  }
}
