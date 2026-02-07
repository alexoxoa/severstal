package com.example.severstal.services;

import com.example.severstal.controllers.dto.PriceRequest;
import com.example.severstal.exceptions.OverlappingPricePeriodException;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.models.entites.SupplierPrice;
import com.example.severstal.repositories.SupplierPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PriceService {

    private final SupplierPriceRepository supplierPriceRepository;

    @Transactional
    public SupplierPrice setPrice(Supplier supplier, PriceRequest req) {
        // validate period overlap
        boolean overlap = supplierPriceRepository.existsOverlap(supplier, req.getProductType(), req.getValidFrom(), req.getValidTo());
        if (overlap) {
            throw new OverlappingPricePeriodException("Price period overlaps with existing price for this supplier/product");
        }

        SupplierPrice p = SupplierPrice.builder()
                .supplier(supplier)
                .productType(req.getProductType())
                .periodStart(req.getValidFrom())
                .periodEnd(req.getValidTo())
                .pricePerKg(req.getPricePerKg())
                .build();

        return supplierPriceRepository.save(p);
    }

    /**
     * Find price for supplier+product on given date. Returns empty if none.
     */
    public java.util.Optional<SupplierPrice> findPriceForDate(Supplier supplier, java.time.LocalDate date, com.example.severstal.models.enums.FruitType productType) {
        // pass date as both params (see repo signature)
        return supplierPriceRepository.findFirstBySupplierAndProductTypeAndPeriodStartLessThanEqualAndPeriodEndGreaterThanEqualOrderByPeriodStartDesc(
                supplier, productType, date, date);
    }
}
