package com.github.mangila.library.application;

import com.github.mangila.library.integration.duckdb.DuckDbConnectionManager;
import com.github.mangila.library.integration.duckdb.DuckDbIntegration;
import com.github.mangila.library.integration.duckdb.DuckDbQueryProvider;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class Bootstrap {

  void onShutdown(@Observes ShutdownEvent event, DuckDbConnectionManager duckDbConnectionManager) {
    duckDbConnectionManager.close();
  }

  void onStartup(
      @Observes StartupEvent event,
      DuckDbConnectionManager duckDbConnectionManager,
      DuckDbQueryProvider duckDbQueryProvider,
      DuckDbIntegration duckDbIntegration)
      throws Exception {
    duckDbConnectionManager.open();
    duckDbQueryProvider.init();
    duckDbIntegration.init();
  }
}
