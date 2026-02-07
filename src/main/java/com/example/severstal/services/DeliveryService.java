package com.example.severstal.services;

import com.example.severstal.controllers.dto.DeliveryItemRequest;
import com.example.severstal.controllers.dto.DeliveryRequest;
import com.example.severstal.exceptions.PriceNotFoundException;
import com.example.severstal.models.entites.Delivery;
import com.example.severstal.models.entites.DeliveryItem;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.models.entites.SupplierPrice;
import com.example.severstal.repository.DeliveryRepository;
import com.example.severstal.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final SupplierRepository supplierRepository;
    private final PriceService priceService;

    public Supplier findSupplierById(UUID id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Supplier not found: " + id));
    }

    @Transactional
    public Delivery acceptDelivery(DeliveryRequest req, Supplier supplier) {
        Delivery d = new Delivery();
        d.setSupplier(supplier);
        d.setDeliveryDate(req.getDeliveryDate());

        // map items
        var items = new ArrayList<DeliveryItem>();
        BigDecimal totalWeight = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (DeliveryItemRequest itemReq : req.getItems()) {
            // find applicable price
            java.util.Optional<SupplierPrice> maybePrice = priceService.findPriceForDate(supplier, req.getDeliveryDate(), itemReq.getProductType());
            if (maybePrice.isEmpty()) {
                throw new PriceNotFoundException("No price found for " + itemReq.getProductType() + " on " + req.getDeliveryDate() + " for supplier " + supplier.getName());
            }
            SupplierPrice sp = maybePrice.get();

            BigDecimal unitPrice = sp.getPricePerKg();
            BigDecimal weight = itemReq.getWeightKg();
            BigDecimal itemTotal = unitPrice.multiply(weight);

            DeliveryItem di = DeliveryItem.builder()
                    .productType(itemReq.getProductType())
                    .weightKg(weight)
                    .unitPrice(unitPrice)
                    .totalCost(itemTotal)
                    .build();

            items.add(di);
            totalWeight = totalWeight.add(weight);
            totalCost = totalCost.add(itemTotal);
        }

        d.setItems(items);
        d.setTotalWeightKg(totalWeight);
        d.setTotalCost(totalCost);

        // save cascade will persist items
        return deliveryRepository.save(d);
    }
}
