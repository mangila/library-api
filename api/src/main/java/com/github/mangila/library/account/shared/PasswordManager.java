package com.github.mangila.library.account.shared;

import io.quarkus.elytron.security.common.BcryptUtil;

public final class PasswordManager {

  public static String encrypt(char[] password) {
    return BcryptUtil.bcryptHash(password);
  }

  public static boolean matches(char[] plain, String hashed) {
    return BcryptUtil.matches(plain, hashed);
  }
}
