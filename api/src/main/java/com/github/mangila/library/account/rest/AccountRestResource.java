package com.github.mangila.library.account.rest;

import com.github.mangila.library.account.application.model.TokenResult;
import com.github.mangila.library.account.rest.model.AccountDetailResponse;
import com.github.mangila.library.account.rest.model.LoginRequest;
import com.github.mangila.library.account.rest.model.SignUpResponse;
import com.github.mangila.library.account.rest.model.SignupRequest;
import com.github.mangila.library.account.rest.model.TokenResponse;
import com.github.mangila.library.account.rest.provider.RefreshTokenCookieProvider;
import io.quarkus.security.Authenticated;
import io.smallrye.faulttolerance.api.RateLimit;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import java.time.temporal.ChronoUnit;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.resteasy.reactive.RestResponse;

@Path("api/v1/accounts")
public class AccountRestResource {

  private final AccountRestService accountRestService;
  private final RefreshTokenCookieProvider refreshTokenCookieProvider;

  @ConfigProperty(name = "smallrye.jwt.new-token.lifespan")
  long jwtLifespan;

  public AccountRestResource(
      AccountRestService accountRestService,
      RefreshTokenCookieProvider refreshTokenCookieProvider) {
    this.accountRestService = accountRestService;
    this.refreshTokenCookieProvider = refreshTokenCookieProvider;
  }

  @Path("login")
  @POST
  @PermitAll
  @RateLimit(value = 10, window = 60, windowUnit = ChronoUnit.SECONDS)
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public RestResponse<TokenResponse> login(
      @Valid LoginRequest request, @HeaderParam("User-Agent") String userAgent) {
    final TokenResult tokenResult = accountRestService.login(request, userAgent);
    final TokenResponse response =
        new TokenResponse("Bearer", tokenResult.accessToken().value(), jwtLifespan);
    final NewCookie refreshTokenCookie = refreshTokenCookieProvider.get(tokenResult.refreshToken());
    final URI refreshUri = resourceUri("refresh");
    return RestResponse.ResponseBuilder.ok(response)
        .link(refreshUri, "refresh")
        .cookie(refreshTokenCookie)
        .build();
  }

  @Path("me")
  @GET
  @Authenticated
  @Produces(MediaType.APPLICATION_JSON)
  public RestResponse<AccountDetailResponse> me(@Context JsonWebToken jwt) {
    final AccountDetailResponse accountDetailResponse = accountRestService.detail(jwt);
    return RestResponse.ok(accountDetailResponse);
  }

  @Path("refresh")
  @POST
  @PermitAll
  @RateLimit(value = 10, window = 60, windowUnit = ChronoUnit.SECONDS)
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public RestResponse<TokenResponse> refresh(
      @CookieParam("refresh_token") String refreshToken,
      @HeaderParam("User-Agent") String userAgent) {
    final TokenResult result = accountRestService.refresh(refreshToken, userAgent);
    final TokenResponse response =
        new TokenResponse("Bearer", result.accessToken().value(), jwtLifespan);
    final NewCookie refreshTokenCookie = refreshTokenCookieProvider.get(result.refreshToken());
    return RestResponse.ResponseBuilder.ok(response).cookie(refreshTokenCookie).build();
  }

  @Path("signup")
  @POST
  @PermitAll
  @RateLimit(value = 10, window = 60, windowUnit = ChronoUnit.SECONDS)
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  public RestResponse<SignUpResponse> signup(@Valid SignupRequest request) {
    final SignUpResponse response = accountRestService.signup(request);
    final URI location = resourceUri("me");
    final URI loginUri = resourceUri("login");
    return RestResponse.ResponseBuilder.<SignUpResponse>created(location)
        .link(loginUri, "login")
        .entity(response)
        .build();
  }

  private URI resourceUri(String methodName) {
    return UriBuilder.fromResource(AccountRestResource.class)
        .path(AccountRestResource.class, methodName)
        .build();
  }
}
