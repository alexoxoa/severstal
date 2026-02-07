package com.example.severstal.controllers;

import com.example.severstal.controllers.dto.PriceRequest;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.security.CurrentUserService;
import com.example.severstal.services.PriceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prices")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;
    private final CurrentUserService currentUserService;

    /**
     * Supplier sets a price for a product type for a period.
     */
    @PostMapping
    @PreAuthorize("hasRole('SUPPLIER')")
    public ResponseEntity<?> setPrice(@RequestBody @Valid PriceRequest req) {
        Supplier supplier = currentUserService.getSupplier();
        priceService.setPrice(supplier, req);
        return ResponseEntity.ok().build();
    }
}
