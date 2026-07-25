package com.github.mangila.library.integration.jobrunr.rest;

import com.github.mangila.library.shared.DatasetType;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestResponse;

@Path("api/v1/jobrunr")
public class JobRunrRestResource {

  private final JobRunrRestService jobRunrRestService;

  public JobRunrRestResource(JobRunrRestService jobRunrRestService) {
    this.jobRunrRestService = jobRunrRestService;
  }

  @Path("/import/{split}")
  @Produces(MediaType.APPLICATION_JSON)
  @GET
  @RolesAllowed({"ADMIN"})
  @RunOnVirtualThread
  public RestResponse<JobScheduledDto> scheduleDatasetImport(
      @PathParam("split") DatasetType split) {
    JobScheduledDto jobScheduledDto = jobRunrRestService.scheduleDatasetImport(split);
    return RestResponse.ok(jobScheduledDto);
  }

  @Path("/process")
  @Produces(MediaType.APPLICATION_JSON)
  @GET
  @RolesAllowed({"ADMIN"})
  @RunOnVirtualThread
  public RestResponse<JobScheduledDto> scheduleDatasetProcess(
      @QueryParam("limit") @Min(1) @Max(2048) int limit) {
    JobScheduledDto jobScheduledDto = jobRunrRestService.scheduleDatasetProcess(limit);
    return RestResponse.ok(jobScheduledDto);
  }
}
