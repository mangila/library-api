package com.github.mangila.library.account.shared;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = {})
@NotBlank(message = "username must not be blank") @Size(
    min = 3,
    max = 128,
    message = "username must be at least 3 characters long but not more than 128 characters")
@Pattern(
    regexp = "^[\\p{Alnum}\\p{Punct}]+$",
    message = "username may only contain ASCII letters, numbers, and punctuation")
@Target({
  ElementType.METHOD,
  ElementType.FIELD,
  ElementType.ANNOTATION_TYPE,
  ElementType.CONSTRUCTOR,
  ElementType.PARAMETER,
  ElementType.TYPE_USE,
  ElementType.RECORD_COMPONENT
})
@Retention(RetentionPolicy.RUNTIME)
public @interface Username {

  Class<?>[] groups() default {};

  String message() default "Invalid username";

  Class<? extends Payload>[] payload() default {};
}
