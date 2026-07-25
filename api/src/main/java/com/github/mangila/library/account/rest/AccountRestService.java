package com.github.mangila.library.account.rest;

import com.github.mangila.library.account.application.AccountDetailHandler;
import com.github.mangila.library.account.application.AccountLoginHandler;
import com.github.mangila.library.account.application.AccountSignupHandler;
import com.github.mangila.library.account.application.RefreshTokenHandler;
import com.github.mangila.library.account.application.model.AccountDetail;
import com.github.mangila.library.account.application.model.TokenResult;
import com.github.mangila.library.account.rest.model.AccountDetailResponse;
import com.github.mangila.library.account.rest.model.AccountDto;
import com.github.mangila.library.account.rest.model.AccountSettingDto;
import com.github.mangila.library.account.rest.model.LoginRequest;
import com.github.mangila.library.account.rest.model.RefreshTokenDto;
import com.github.mangila.library.account.rest.model.SignUpResponse;
import com.github.mangila.library.account.rest.model.SignupRequest;
import com.github.mangila.library.account.shared.AccountMapper;
import com.github.mangila.library.shared.HttpProblemException;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class AccountRestService {

  private static final String LOGIN_FAIL_MESSAGE = "Failed to login";
  private static final String ME_FAIL_MESSAGE = "Failed to get account";
  private static final String REFRESH_FAIL_MESSAGE = "Failed to refresh token";
  private static final String SIGN_UP_FAIL_MESSAGE = "Failed to signup";

  private final RefreshTokenHandler refreshTokenHandler;
  private final AccountLoginHandler accountLoginHandler;
  private final AccountSignupHandler accountSignupHandler;
  private final AccountDetailHandler accountDetailHandler;
  private final AccountMapper accountMapper;

  public AccountRestService(
      RefreshTokenHandler refreshTokenHandler,
      AccountLoginHandler accountLoginHandler,
      AccountSignupHandler accountSignupHandler,
      AccountDetailHandler accountDetailHandler,
      AccountMapper accountMapper) {
    this.refreshTokenHandler = refreshTokenHandler;
    this.accountLoginHandler = accountLoginHandler;
    this.accountSignupHandler = accountSignupHandler;
    this.accountDetailHandler = accountDetailHandler;
    this.accountMapper = accountMapper;
  }

  @Transactional
  public AccountDetailResponse detail(JsonWebToken jwt) {
    try {
      final AccountDetail detail = accountDetailHandler.handle(jwt);
      final AccountDto accountDto = accountMapper.toDto(detail.account());
      final AccountSettingDto accountSettingsDto = accountMapper.toDto(detail.accountSetting());
      final List<RefreshTokenDto> refreshTokenDtos =
          detail.refreshTokens().stream().map(accountMapper::toDto).toList();
      return new AccountDetailResponse(jwt, accountDto, accountSettingsDto, refreshTokenDtos);
    } catch (IllegalStateException e) {
      Log.error("ERR", e);
      throw HttpProblemException.unauthorized(ME_FAIL_MESSAGE);
    } catch (Exception e) {
      Log.error("ERR", e);
      throw HttpProblemException.internalServerError(ME_FAIL_MESSAGE);
    }
  }

  @Transactional
  public TokenResult login(LoginRequest request, String userAgent) {
    try {
      return accountLoginHandler.handle(request, userAgent);
    } catch (IllegalStateException e) {
      Log.error("ERR", e);
      throw HttpProblemException.unauthorized(LOGIN_FAIL_MESSAGE);
    } catch (Exception e) {
      Log.error("ERR", e);
      throw HttpProblemException.internalServerError(LOGIN_FAIL_MESSAGE);
    }
  }

  @Transactional
  public TokenResult refresh(String token, String userAgent) {
    try {
      return refreshTokenHandler.handle(token, userAgent);
    } catch (IllegalStateException e) {
      Log.error("ERR", e);
      throw HttpProblemException.unauthorized(REFRESH_FAIL_MESSAGE);
    } catch (Exception e) {
      Log.error("ERR", e);
      throw HttpProblemException.internalServerError(REFRESH_FAIL_MESSAGE);
    }
  }

  @Transactional
  public SignUpResponse signup(SignupRequest request) {
    try {
      final char[] password = request.password().toCharArray();
      final AccountDetail accountDetail = accountSignupHandler.handle(request.username(), password);
      final AccountDto accountDto = accountMapper.toDto(accountDetail.account());
      return new SignUpResponse(accountDto);
    } catch (IllegalStateException e) {
      Log.error("ERR", e);
      throw HttpProblemException.unauthorized(SIGN_UP_FAIL_MESSAGE);
    } catch (Exception e) {
      Log.error("ERR", e);
      throw HttpProblemException.internalServerError(SIGN_UP_FAIL_MESSAGE);
    }
  }
}
