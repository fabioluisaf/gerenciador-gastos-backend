package com.fabioluisaf.gerenciadorgastos.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = AnoMinimoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface AnoMinimo {
  int value();

  String message() default "ABAIXO_DO_MINIMO";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
