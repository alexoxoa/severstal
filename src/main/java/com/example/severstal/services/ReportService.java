package com.example.severstal.services;

import com.example.severstal.controllers.dto.ReportResponse;
import com.example.severstal.models.entites.Delivery;
import com.example.severstal.models.entites.DeliveryItem;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class ReportService {


    private final DeliveryRepository deliveryRepository;


    /**
     * If supplier != null — produce report only for that supplier. If supplier == null — produce for all suppliers.
     */
    public ReportResponse generateReport(LocalDate from, LocalDate to, Supplier supplier) {
        List<Delivery> deliveries;
        if (supplier != null) {
            deliveries = deliveryRepository.findBySupplierIdAndDeliveryDateBetween(supplier.getId(), from, to);
        } else {
            deliveries = deliveryRepository.findByDeliveryDateBetween(from, to);
        }


// Group by supplier
        Map<UUID, ReportResponse.SupplierReport> supplierMap = new HashMap<>();


        for (Delivery d : deliveries) {
            UUID supplierId = d.getSupplier().getId();
            ReportResponse.SupplierReport sReport = supplierMap.computeIfAbsent(supplierId, k -> ReportResponse.SupplierReport.builder()
                    .supplierId(supplierId)
                    .supplierName(d.getSupplier().getName())
                    .products(new ArrayList<>())
                    .totalCost(BigDecimal.ZERO)
                    .totalWeightKg(BigDecimal.ZERO)
                    .build());


// accumulate per product type inside supplier
            Map<String, ReportResponse.ProductReport> prodMap = sReport.getProducts().stream()
                    .collect(Collectors.toMap(pr -> pr.getProductType().name(), pr -> pr));


            for (DeliveryItem item : d.getItems()) {
                String key = item.getProductType().name();
                ReportResponse.ProductReport p = prodMap.get(key);
                if (p == null) {
                    p = ReportResponse.ProductReport.builder()
                            .productType(item.getProductType())
                            .totalWeightKg(item.getWeightKg())
                            .totalCost(item.getTotalCost())
                            .build();
                    sReport.getProducts().add(p);
                    prodMap.put(key, p);
                } else {
                    p.setTotalWeightKg(p.getTotalWeightKg().add(item.getWeightKg()));
                    p.setTotalCost(p.getTotalCost().add(item.getTotalCost()));
                }
                sReport.setTotalWeightKg(sReport.getTotalWeightKg().add(item.getWeightKg()));
                sReport.setTotalCost(sReport.getTotalCost().add(item.getTotalCost()));
            }
        }


        ReportResponse resp = new ReportResponse(new ArrayList<>(supplierMap.values()));
        return resp;
    }
}