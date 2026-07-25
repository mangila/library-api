package com.github.mangila.library.config;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "app.integration.dataset")
public interface DatasetConfig {

  boolean importEnabled();

  boolean processEnabled();
}
