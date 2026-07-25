package com.github.mangila.library.application;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.Secret;

@ConfigMapping(prefix = "app")
public interface ApplicationConfig {

  boolean enableBloomFilter();

  Secret<String> meilisearchKey();

  String meilisearchUrl();
}
