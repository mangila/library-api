package com.github.mangila.library.account.application;

import com.github.mangila.library.account.application.model.Account;
import com.github.mangila.library.account.application.model.AccountDetail;
import com.github.mangila.library.account.application.model.AccountSetting;
import com.github.mangila.library.account.application.model.RefreshToken;
import com.github.mangila.library.shared.UuidProvider;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class AccountDetailHandler {

  private final UuidProvider uuidProvider;
  private final AccountService accountService;
  private final RefreshTokenService refreshTokenService;

  public AccountDetailHandler(
      UuidProvider uuidProvider,
      AccountService accountService,
      RefreshTokenService refreshTokenService) {
    this.uuidProvider = uuidProvider;
    this.accountService = accountService;
    this.refreshTokenService = refreshTokenService;
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public AccountDetail handle(JsonWebToken jwt) {
    final String subject = jwt.getSubject();
    final UUID accountId = uuidProvider.parse(subject);
    final Account account =
        accountService
            .findAccountByIdOptional(accountId)
            .orElseThrow(() -> new IllegalStateException("Account not found"));
    final AccountSetting accountSetting =
        accountService
            .findAccountSettingByIdOptional(accountId)
            .orElseThrow(() -> new IllegalStateException("Account setting not found"));
    final List<RefreshToken> refreshTokens =
        refreshTokenService.findAllByAccountId(accountId).stream().toList();
    return new AccountDetail(account, accountSetting, refreshTokens);
  }
}
