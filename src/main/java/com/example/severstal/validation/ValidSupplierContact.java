package com.example.severstal.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SupplierContactValidator.class)
public @interface ValidSupplierContact {
    String message() default "if supplierName is provided, contactInfo must be provided";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
