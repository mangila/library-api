package com.github.mangila.library.author.graphql;

import com.github.mangila.library.author.shared.AuthorId;
import io.quarkus.security.Authenticated;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import org.eclipse.microprofile.graphql.GraphQLApi;
import org.eclipse.microprofile.graphql.Query;

@GraphQLApi
public class AuthorGraphqlResource {

  private final AuthorGraphqlService authorGraphQlService;

  @Inject
  public AuthorGraphqlResource(AuthorGraphqlService authorGraphQlService) {
    this.authorGraphQlService = authorGraphQlService;
  }

  @Query
  @Authenticated
  @RunOnVirtualThread
  public AuthorGraphqlDto findAuthorById(@AuthorId String id) {
    return authorGraphQlService.findByIdOrThrow(id);
  }
}
