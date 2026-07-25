package com.github.mangila.library.account.data.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity(name = "accountSetting")
@Table(name = "account_setting")
public class AccountSettingEntity {

  @Id
  @Column(name = "account_id")
  private UUID accountId;

  @Column(name = "settings")
  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> settings = new HashMap<>();

  public AccountSettingEntity() {
    // do nothing for JPA
  }

  public UUID getAccountId() {
    return accountId;
  }

  public Map<String, Object> getSettings() {
    return settings;
  }

  public void setAccountId(UUID accountId) {
    this.accountId = accountId;
  }

  public void setSettings(Map<String, Object> settings) {
    this.settings = settings;
  }
}
