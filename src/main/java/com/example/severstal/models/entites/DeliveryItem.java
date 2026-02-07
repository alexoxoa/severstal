package com.example.severstal.models.entites;

import com.example.severstal.models.enums.FruitType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.util.UUID;


@Entity
@Table(name = "delivery_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryItem {


    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;


    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false)
    private FruitType productType;


    @Column(name = "weight_kg", nullable = false)
    private BigDecimal weightKg;
    // Unit price captured at acceptance time (from SupplierPrice applicable for the date)
    @Column(name = "unit_price")
    private BigDecimal unitPrice;


    @Column(name = "total_cost")
    private BigDecimal totalCost;
}