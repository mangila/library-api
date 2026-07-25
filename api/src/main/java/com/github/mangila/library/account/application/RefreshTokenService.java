package com.github.mangila.library.account.application;

import com.github.mangila.library.account.application.model.RefreshToken;
import com.github.mangila.library.account.application.model.RefreshTokenDescriptor;
import com.github.mangila.library.account.application.provider.RefreshTokenProvider;
import com.github.mangila.library.account.data.AccountRefreshTokenRepository;
import com.github.mangila.library.account.data.model.AccountRefreshTokenEntity;
import com.github.mangila.library.account.shared.AccountMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class RefreshTokenService {

  private final RefreshTokenProvider refreshTokenProvider;
  private final AccountRefreshTokenRepository refreshTokenRepository;
  private final AccountMapper accountMapper;

  public RefreshTokenService(
      RefreshTokenProvider refreshTokenProvider,
      AccountRefreshTokenRepository refreshTokenRepository,
      AccountMapper accountMapper) {
    this.refreshTokenProvider = refreshTokenProvider;
    this.refreshTokenRepository = refreshTokenRepository;
    this.accountMapper = accountMapper;
  }

  @Transactional
  public boolean deleteById(UUID id) {
    return refreshTokenRepository.deleteById(id);
  }

  @Transactional
  public List<RefreshToken> findAllByAccountId(UUID accountId) {
    return refreshTokenRepository.find("accountId", accountId).list().stream()
        .map(accountMapper::toDomain)
        .toList();
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public Optional<RefreshToken> findByTokenOptionalLock(String hashedToken) {
    final Duration lockTimeout = Duration.ofSeconds(5);
    return refreshTokenRepository
        .find("token", hashedToken)
        .withLock(LockModeType.PESSIMISTIC_WRITE)
        .withHint("jakarta.persistence.lock.timeout", (int) lockTimeout.toMillis())
        .firstResultOptional()
        .map(accountMapper::toDomain);
  }

  @Transactional(Transactional.TxType.MANDATORY)
  public RefreshToken issueNewToken(UUID accountId, String userAgent) {
    final RefreshTokenDescriptor descriptor = new RefreshTokenDescriptor(accountId, userAgent);
    final RefreshToken refreshToken = refreshTokenProvider.get(descriptor);
    final RefreshToken hashedToken = refreshToken.asHashedToken();
    final AccountRefreshTokenEntity entity = accountMapper.toEntity(hashedToken);
    refreshTokenRepository.persist(entity);
    return refreshToken;
  }
}
