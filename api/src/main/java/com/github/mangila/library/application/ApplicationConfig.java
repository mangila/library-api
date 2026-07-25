package com.github.mangila.library.application;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.Secret;
import io.smallrye.config.WithName;

@ConfigMapping(prefix = "app")
public interface ApplicationConfig {

  boolean enableBloomFilter();

  Integration integration();

  interface HuggingFaceConfig {
    Secret<String> hfToken();
  }

  interface Integration {
    @WithName("huggingface")
    HuggingFaceConfig huggingFace();
  }
}
