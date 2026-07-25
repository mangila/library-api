package com.github.mangila.library.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.Secret;

@ConfigMapping(prefix = "app.integration.huggingface")
public interface HuggingFaceConfig {

  Secret<String> hfToken();
}
