package com.bedan.Inventory.and.Order.management.API.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

//Custom constraint annotation to ensure that an order does not contain duplicate products.

@Documented
@Constraint(validatedBy = NoDuplicateProductsValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface NoDuplicateProducts {

    String message() default "Duplicate products are not allowed within the same order";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
