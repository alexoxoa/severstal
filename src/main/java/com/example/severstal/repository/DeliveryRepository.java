package com.example.severstal.repository;

import com.example.severstal.models.entites.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


public interface DeliveryRepository extends JpaRepository<Delivery, UUID> {
    List<Delivery> findByDeliveryDateBetween(LocalDate from, LocalDate to);
    List<Delivery> findBySupplierIdAndDeliveryDateBetween(UUID supplierId, LocalDate from, LocalDate to);
}