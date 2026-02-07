package com.example.severstal.repository;

import com.example.severstal.models.entites.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;


public interface SupplierRepository extends JpaRepository<Supplier, UUID> {
}