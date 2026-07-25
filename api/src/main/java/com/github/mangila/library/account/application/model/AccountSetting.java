package com.github.mangila.library.account.application.model;

import java.util.Map;
import java.util.UUID;

public record AccountSetting(UUID accountId, Map<String, Object> settings) {}
