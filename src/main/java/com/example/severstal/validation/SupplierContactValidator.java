package com.example.severstal.validation;

import com.example.severstal.controllers.dto.RegisterRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.util.StringUtils;

public class SupplierContactValidator implements ConstraintValidator<ValidSupplierContact, RegisterRequest> {

    @Override
    public boolean isValid(RegisterRequest value, ConstraintValidatorContext context) {
        if (value == null) return true;

        String supplierName = value.getSupplierName();
        String contactInfo = value.getContactInfo();

        if (StringUtils.hasText(supplierName)) {
            boolean ok = StringUtils.hasText(contactInfo);
            if (!ok) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate("contactInfo is required when supplierName is provided")
                        .addPropertyNode("contactInfo")
                        .addConstraintViolation();
            }
            return ok;
        }

        return true;
    }
}
