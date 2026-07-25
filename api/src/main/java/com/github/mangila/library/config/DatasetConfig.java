package com.github.mangila.library.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.Secret;

@ConfigMapping(prefix = "app.integration.dataset")
public interface DatasetConfig {

  Secret<String> hfToken();

  boolean importEnabled();

  boolean processEnabled();
}
