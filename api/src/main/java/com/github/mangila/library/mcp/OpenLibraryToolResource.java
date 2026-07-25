package com.github.mangila.library.mcp;

import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OpenLibraryToolResource {

  private final OpenLibraryMcpService mcpService;

  public OpenLibraryToolResource(OpenLibraryMcpService mcpService) {
    this.mcpService = mcpService;
  }

  @Tool(description = "Find author by ID")
  @RunOnVirtualThread
  public String findById(
      @ToolArg(description = "The Open library id for the resource e.g. OL16278610A") String id) {
    return mcpService.findByIdOrThrow(id);
  }
}
