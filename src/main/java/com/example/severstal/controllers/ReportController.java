package com.example.severstal.controllers;

import com.example.severstal.controllers.dto.ReportResponse;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.security.CurrentUserService;
import com.example.severstal.services.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;


@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {


    private final ReportService reportService;
    private final CurrentUserService currentUserService;


    @GetMapping("/deliveries")
    public ResponseEntity<ReportResponse> deliveriesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {


        Supplier supplier = null;
        if (currentUserService.isSupplier()) {
            supplier = currentUserService.getSupplier();
        }


        ReportResponse resp = reportService.generateReport(from, to, supplier);
        return ResponseEntity.ok(resp);
    }
}
