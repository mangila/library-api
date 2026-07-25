package com.github.mangila.library.account.application.model;

import java.util.List;

public record AccountMe(
    Account account, AccountSetting accountSetting, List<RefreshToken> refreshTokens) {}
