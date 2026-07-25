package com.github.mangila.library.account.rest.model;

import java.util.Map;
import java.util.UUID;

public record AccountSettingDto(UUID accountId, Map<String, Object> settings) {}
