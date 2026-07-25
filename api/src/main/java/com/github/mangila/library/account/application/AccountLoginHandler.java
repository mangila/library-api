package com.github.mangila.library.account.application;

import com.github.mangila.library.account.application.model.Account;
import com.github.mangila.library.account.application.model.JwtToken;
import com.github.mangila.library.account.application.model.RefreshToken;
import com.github.mangila.library.account.application.model.TokenResult;
import com.github.mangila.library.account.rest.model.LoginRequest;
import io.github.mangila.ensure4j.Ensure;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AccountLoginHandler {

  private final AccountService accountService;
  private final RefreshTokenService refreshTokenService;
  private final JwtTokenService jwtTokenService;

  public AccountLoginHandler(
      AccountService accountService,
      RefreshTokenService refreshTokenService,
      JwtTokenService jwtTokenService) {
    this.accountService = accountService;
    this.refreshTokenService = refreshTokenService;
    this.jwtTokenService = jwtTokenService;
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public TokenResult handle(LoginRequest request, String userAgent) {
    final Account account =
        accountService
            .findByUsernameOptionalLock(request.username())
            .orElseThrow(() ->
                new IllegalStateException("Account not found: %s".formatted(request.username())));
    Ensure.isTrue(
        BcryptUtil.matches(request.password(), account.password()),
        () -> new IllegalStateException("Password was not correct"));
    Ensure.isTrue(
        account.active(),
        () -> new IllegalStateException("Account is not active: %s".formatted(account.username())));
    final RefreshToken refreshToken = refreshTokenService.issueNewToken(account.id(), userAgent);
    final JwtToken jwtToken = jwtTokenService.issueNewToken(account);
    return new TokenResult(jwtToken, refreshToken);
  }
}
