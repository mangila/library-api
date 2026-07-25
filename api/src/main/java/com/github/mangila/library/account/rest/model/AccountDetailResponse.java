package com.github.mangila.library.account.rest.model;

import java.util.List;
import org.eclipse.microprofile.jwt.JsonWebToken;

public record AccountDetailResponse(
    JsonWebToken jwt,
    AccountDto account,
    AccountSettingDto accountSettings,
    List<RefreshTokenDto> refreshTokens) {}
