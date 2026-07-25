package com.github.mangila.library.author.rest;

import com.github.mangila.library.author.shared.AuthorId;
import io.quarkus.security.Authenticated;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestResponse;

@Path("api/v1/authors")
public class AuthorRestResource {

  private final AuthorRestService authorRestService;

  public AuthorRestResource(AuthorRestService authorRestService) {
    this.authorRestService = authorRestService;
  }

  @Path("/{id}")
  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Authenticated
  @RunOnVirtualThread
  public RestResponse<AuthorRestDto> findById(@PathParam("id") @AuthorId String id) {
    final AuthorRestDto dto = authorRestService.findByIdOrThrow(id);
    return RestResponse.ok(dto);
  }
}
