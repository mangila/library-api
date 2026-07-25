package com.github.mangila.library.account.application.provider;

import com.github.mangila.library.account.application.model.Account;
import com.github.mangila.library.account.shared.PasswordManager;
import com.github.mangila.library.config.AccountConfig;
import com.github.mangila.library.shared.UuidProvider;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class AccountProvider {

  private final AccountConfig accountConfig;
  private final UuidProvider uuidProvider;

  public AccountProvider(AccountConfig accountConfig, UuidProvider uuidProvider) {
    this.accountConfig = accountConfig;
    this.uuidProvider = uuidProvider;
  }

  public Account get(String username, char[] password) {
    final List<String> roles = accountConfig.defaultRoles();
    return get(username, password, roles);
  }

  public Account get(String username, char[] password, List<String> roles) {
    final UUID id = uuidProvider.generate();
    final String hashedPassword = PasswordManager.encrypt(password);
    final boolean active = true;
    return new Account(id, username, hashedPassword, roles, active, null, null, null);
  }
}
