package com.example.severstal.controllers;

import com.example.severstal.controllers.dto.DeliveryRequest;
import com.example.severstal.models.entites.Delivery;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.security.CurrentUserService;
import com.example.severstal.services.DeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;


@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
public class DeliveryController {


    private final DeliveryService deliveryService;
    private final CurrentUserService currentUserService;


    /**
     * Accept a delivery.
     * - If caller is ROLE_SUPPLIER, delivery will be recorded for the supplier linked to the authenticated user.
     * - If caller is ROLE_ADMIN, they may optionally pass supplierId as a request parameter to create delivery for any supplier.
     */
    @PostMapping
    @PreAuthorize("hasRole('SUPPLIER') or hasRole('ADMIN')")
    public ResponseEntity<Delivery> acceptDelivery(@RequestBody DeliveryRequest req,
                                                   @RequestParam(required = false) UUID supplierId) {
        Supplier supplier;
        if (currentUserService.isSupplier()) {
// ignore supplierId if provided by supplier
            supplier = currentUserService.getSupplier();
        } else {
// admin path: supplierId is required for admin when creating deliveries
            if (supplierId == null) throw new IllegalArgumentException("supplierId is required for admin users");
            supplier = deliveryService.findSupplierById(supplierId);
        }


        Delivery saved = deliveryService.acceptDelivery(req, supplier);
        return ResponseEntity.created(URI.create("/api/deliveries/" + saved.getId())).body(saved);
    }
}