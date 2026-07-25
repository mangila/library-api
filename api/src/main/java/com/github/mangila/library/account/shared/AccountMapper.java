package com.github.mangila.library.account.shared;

import com.github.mangila.library.account.application.model.Account;
import com.github.mangila.library.account.application.model.AccountSetting;
import com.github.mangila.library.account.application.model.RefreshToken;
import com.github.mangila.library.account.data.model.AccountEntity;
import com.github.mangila.library.account.data.model.AccountRefreshTokenEntity;
import com.github.mangila.library.account.data.model.AccountSettingEntity;
import com.github.mangila.library.account.rest.model.AccountDto;
import com.github.mangila.library.account.rest.model.AccountSettingDto;
import com.github.mangila.library.account.rest.model.RefreshTokenDto;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AccountMapper {

  public Account toDomain(AccountEntity accountEntity) {
    return new Account(
        accountEntity.getId(),
        accountEntity.getUsername(),
        accountEntity.getPassword(),
        accountEntity.getRoles(),
        accountEntity.isActive(),
        accountEntity.getCreatedAt(),
        accountEntity.getUpdatedAt(),
        accountEntity.getVersion());
  }

  public RefreshToken toDomain(AccountRefreshTokenEntity accountRefreshTokenEntity) {
    return new RefreshToken(
        accountRefreshTokenEntity.getId(),
        accountRefreshTokenEntity.getAccountId(),
        accountRefreshTokenEntity.getToken(),
        accountRefreshTokenEntity.getExpiresAt(),
        accountRefreshTokenEntity.getUserAgent());
  }

  public AccountSetting toDomain(AccountSettingEntity accountSettingEntity) {
    return new AccountSetting(
        accountSettingEntity.getAccountId(), accountSettingEntity.getSettings());
  }

  public AccountDto toDto(Account account) {
    return new AccountDto(
        account.id(),
        account.username(),
        account.roles(),
        account.active(),
        account.createdAt(),
        account.updatedAt());
  }

  public AccountSettingDto toDto(AccountSetting accountSetting) {
    return new AccountSettingDto(accountSetting.accountId(), accountSetting.settings());
  }

  public RefreshTokenDto toDto(RefreshToken refreshToken) {
    return new RefreshTokenDto(
        refreshToken.id(),
        refreshToken.accountId(),
        refreshToken.expiresAt(),
        refreshToken.userAgent());
  }

  public AccountEntity toEntity(Account account) {
    final AccountEntity accountEntity = new AccountEntity();
    accountEntity.setId(account.id());
    accountEntity.setUsername(account.username());
    accountEntity.setPassword(account.password());
    accountEntity.setRoles(account.roles());
    accountEntity.setActive(account.active());
    accountEntity.setCreatedAt(account.createdAt());
    accountEntity.setUpdatedAt(account.updatedAt());
    accountEntity.setVersion(account.version());
    return accountEntity;
  }

  public AccountSettingEntity toEntity(AccountSetting accountSetting) {
    final AccountSettingEntity accountSettingEntity = new AccountSettingEntity();
    accountSettingEntity.setAccountId(accountSetting.accountId());
    return accountSettingEntity;
  }

  public AccountRefreshTokenEntity toEntity(RefreshToken refreshToken) {
    final AccountRefreshTokenEntity entity = new AccountRefreshTokenEntity();
    entity.setId(refreshToken.id());
    entity.setAccountId(refreshToken.accountId());
    entity.setToken(refreshToken.value());
    entity.setUserAgent(refreshToken.userAgent());
    entity.setExpiresAt(refreshToken.expiresAt());
    return entity;
  }
}
