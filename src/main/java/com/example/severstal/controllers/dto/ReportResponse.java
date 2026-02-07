package com.example.severstal.controllers.dto;

import com.example.severstal.models.enums.FruitType;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportResponse {
    private List<SupplierReport> suppliers;


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SupplierReport {
        private UUID supplierId;
        private String supplierName;
        private List<ProductReport> products;
        private BigDecimal totalWeightKg;
        private BigDecimal totalCost;
    }


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProductReport {
        private FruitType productType;
        private BigDecimal totalWeightKg;
        private BigDecimal totalCost;
    }
}