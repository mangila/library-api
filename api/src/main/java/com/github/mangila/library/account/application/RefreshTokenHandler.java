package com.github.mangila.library.account.application;

import com.github.mangila.library.account.application.model.Account;
import com.github.mangila.library.account.application.model.JwtToken;
import com.github.mangila.library.account.application.model.RefreshToken;
import com.github.mangila.library.account.application.model.TokenResult;
import com.github.mangila.library.shared.Sha256;
import io.github.mangila.ensure4j.Ensure;
import io.micrometer.observation.annotation.Observed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.UUID;

@ApplicationScoped
public class RefreshTokenHandler {

  private final AccountService accountService;
  private final JwtTokenService jwtTokenService;
  private final RefreshTokenService refreshTokenService;

  public RefreshTokenHandler(
      AccountService accountService,
      JwtTokenService jwtTokenService,
      RefreshTokenService refreshTokenService) {
    this.accountService = accountService;
    this.jwtTokenService = jwtTokenService;
    this.refreshTokenService = refreshTokenService;
  }

  @Observed(
      name = "account_refresh-token",
      lowCardinalityKeyValues = {"service", "refresh-token"})
  @Transactional(Transactional.TxType.MANDATORY)
  public TokenResult handle(String token, String userAgent) {
    final String hashedToken = Sha256.hash(token);
    RefreshToken refreshToken =
        refreshTokenService
            .findByTokenOptionalLock(hashedToken)
            .orElseThrow(() -> new IllegalStateException("Refresh token not found"));
    Ensure.equalTo(
        refreshToken.userAgent(),
        userAgent,
        () -> new IllegalStateException("User agent mismatch"));
    Ensure.isFalse(
        refreshToken.hasExpired(), () -> new IllegalStateException("Refresh token has expired"));
    final UUID accountId = refreshToken.accountId();
    final boolean deleted = refreshTokenService.deleteById(refreshToken.id());
    Ensure.isTrue(deleted, "Failed to delete refresh token");
    refreshToken = refreshTokenService.issueNewToken(accountId, userAgent);
    final Account account =
        accountService
            .findAccountByIdOptional(accountId)
            .orElseThrow(() -> new IllegalStateException("Account not found"));
    final JwtToken jwtToken = jwtTokenService.issueNewToken(account);
    return new TokenResult(jwtToken, refreshToken);
  }
}
