package com.github.mangila.library.shared.validation;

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
@Constraint(validatedBy = {OpenLibraryIdValidator.class})
@NotBlank(message = "Id must not be blank") @Size(min = 3, max = 15, message = "Id must be between 3 and 15 characters") @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Id contains invalid characters") @Target({
  ElementType.FIELD,
  ElementType.PARAMETER,
  ElementType.RECORD_COMPONENT,
  ElementType.METHOD
})
@Retention(RetentionPolicy.RUNTIME)
public @interface OpenLibraryId {

  Class<?>[] groups() default {};

  String message() default "Invalid Id";

  Class<? extends Payload>[] payload() default {};
}
