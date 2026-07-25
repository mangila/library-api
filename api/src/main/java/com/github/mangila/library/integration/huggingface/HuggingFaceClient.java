package com.github.mangila.library.integration.huggingface;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HEAD;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.InputStream;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.jboss.resteasy.reactive.RestResponse;

@RegisterRestClient(configKey = "huggingface")
public interface HuggingFaceClient {

  @GET
  @Path("/resolve/main/dumps/{split}")
  @Produces(MediaType.APPLICATION_OCTET_STREAM)
  RestResponse<InputStream> download(@PathParam("split") String split);

  @HEAD
  @Path("/resolve/main/dumps/{split}")
  Response head(@PathParam("split") String split);
}
