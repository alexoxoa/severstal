package com.example.severstal.controllers.dto;

import com.example.severstal.models.enums.FruitType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceRequest {

    @NotNull(message = "productType is required")
    private FruitType productType;

    @NotNull(message = "pricePerKg is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "pricePerKg must be > 0")
    private BigDecimal pricePerKg;

    @NotNull(message = "validFrom is required")
    private LocalDate validFrom;

    @NotNull(message = "validTo is required")
    private LocalDate validTo;
}
