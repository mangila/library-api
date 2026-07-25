package com.github.mangila.library.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Locale;

public class OpenLibraryIdValidator implements ConstraintValidator<OpenLibraryId, String> {

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null) {
      return true;
    }

    String trimmed = value.trim();
    if (trimmed.isEmpty()) {
      return false;
    }

    if (trimmed.contains("/") || trimmed.contains("\\")) {
      return false;
    }

    char last = Character.toUpperCase(trimmed.charAt(trimmed.length() - 1));
    return last == 'A'
        || last == 'W'
        || last == 'M'
        || trimmed.toLowerCase(Locale.ROOT).startsWith("ol");
  }
}
