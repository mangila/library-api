package com.github.mangila.library.application;

import com.github.mangila.library.integration.duckdb.DuckDbIntegration;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class Bootstrap {

  public Bootstrap() {
    // do nothing
  }

  void onShutdown(@Observes ShutdownEvent event, DuckDbIntegration duckDbIntegration) {
    duckDbIntegration.shutdown();
  }

  void onStartup(@Observes StartupEvent event, DuckDbIntegration duckDbIntegration)
      throws Exception {
    duckDbIntegration.init();
  }
}
