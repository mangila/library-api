package com.github.mangila.library.account.application;

import com.github.mangila.library.account.application.model.Account;
import com.github.mangila.library.account.application.model.AccountDetail;
import com.github.mangila.library.account.application.model.AccountSetting;
import com.github.mangila.library.account.application.provider.AccountProvider;
import com.github.mangila.library.account.application.provider.AccountSettingProvider;
import io.github.mangila.ensure4j.Ensure;
import io.micrometer.observation.annotation.Observed;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class AccountSignupHandler {

  private final AccountService accountService;
  private final AccountProvider accountProvider;
  private final AccountSettingProvider accountSettingProvider;

  public AccountSignupHandler(
      AccountService accountService,
      AccountProvider accountProvider,
      AccountSettingProvider accountSettingProvider) {
    this.accountService = accountService;
    this.accountProvider = accountProvider;
    this.accountSettingProvider = accountSettingProvider;
  }

  @Observed(
      name = "account_signup",
      lowCardinalityKeyValues = {"service", "signup"})
  public AccountDetail handle(String username, char[] password) {
    final Optional<Account> optionalAccount = accountService.findByUsernameOptional(username);
    Ensure.isTrue(
        optionalAccount.isEmpty(), () -> new IllegalStateException("Username already exists"));
    final Account account = accountProvider.get(username, password);
    accountService.persist(account);
    final AccountSetting accountSetting = accountSettingProvider.get(account.id());
    accountService.persist(accountSetting);
    return new AccountDetail(account, accountSetting, List.of());
  }
}
