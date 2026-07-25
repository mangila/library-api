package com.github.mangila.library.account.shared;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UsernameValidationTest {

  private static Validator validator;

  @BeforeAll
  static void setUp() {
    try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
      validator = factory.getValidator();
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"ab", "a", "invalid username"})
  void should_fail_validation_for_invalid_usernames(String username) {
    UserDto dto = new UserDto(username);
    Set<ConstraintViolation<UserDto>> violations = validator.validate(dto);
    assertThat(violations).isNotEmpty();
  }

  @Test
  void should_fail_validation_for_invalid_usernames_is_empty() {
    UserDto dto = new UserDto(" ");
    Set<ConstraintViolation<UserDto>> violations = validator.validate(dto);
    assertThat(violations)
        .hasSize(3)
        .extracting(ConstraintViolation::getMessage)
        .containsOnly(
            "username must be at least 3 characters long but not more than 128 characters",
            "username may only contain ASCII letters, numbers, and punctuation",
            "username must not be blank");
  }

  @Test
  void should_fail_validation_for_invalid_usernames_is_null() {
    UserDto dto = new UserDto(null);
    Set<ConstraintViolation<UserDto>> violations = validator.validate(dto);
    assertThat(violations)
        .hasSize(1)
        .extracting(ConstraintViolation::getMessage)
        .containsOnly("username must not be blank");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "user1",
        "john_doe",
        "jane-doe",
        "user.name",
        "a123",
        "mangila@email.com",
        "abc#abc1"
      })
  void should_pass_validation_for_valid_usernames(String username) {
    UserDto dto = new UserDto(username);
    Set<ConstraintViolation<UserDto>> violations = validator.validate(dto);
    assertThat(violations).isEmpty();
  }

  private record UserDto(@Username String username) {}
}
