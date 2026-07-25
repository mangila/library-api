package com.github.mangila.library.config;

import com.github.mangila.library.account.application.AccountService;
import com.github.mangila.library.account.application.model.Account;
import com.github.mangila.library.account.application.model.AccountSetting;
import com.github.mangila.library.account.application.provider.AccountProvider;
import com.github.mangila.library.account.application.provider.AccountSettingProvider;
import io.quarkus.logging.Log;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.event.Observes;
import java.util.List;

@Dependent
public class AccountSeeder {

  public void seed(
      @Observes StartupEvent event,
      AdminConfig adminConfig,
      AccountProvider accountProvider,
      AccountSettingProvider accountSettingProvider,
      AccountService accountService) {
    QuarkusTransaction.requiringNew()
        .run(() -> {
          final boolean adminSeed = adminConfig.seed();
          Log.infof("Admin seed: %s", adminSeed);
          if (adminSeed) {
            final String username = adminConfig.username();
            final char[] password = adminConfig.password().get().toCharArray();
            final List<String> roles = adminConfig.roles();
            final Account account = accountProvider.get(username, password, roles);
            final AccountSetting accountSetting = accountSettingProvider.get(account.id());
            accountService.persist(account);
            accountService.persist(accountSetting);
            Log.infof("User: %s seeded", username);
          }
        });
  }
}
