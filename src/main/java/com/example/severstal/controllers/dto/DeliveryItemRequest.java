package com.example.severstal.controllers.dto;

import com.example.severstal.models.enums.FruitType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryItemRequest {

    @NotNull(message = "productType is required")
    private FruitType productType;

    @NotNull(message = "weightKg is required")
    @DecimalMin(value = "0.001", message = "weightKg must be greater than 0")
    @Digits(integer = 10, fraction = 3, message = "weightKg has invalid format")
    private BigDecimal weightKg;
}
