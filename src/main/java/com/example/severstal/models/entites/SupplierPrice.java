package com.example.severstal.models.entites;

import com.example.severstal.models.enums.FruitType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;


@Entity
@Table(name = "supplier_prices",
        uniqueConstraints = @UniqueConstraint(columnNames = {"supplier_id", "product_type", "period_start", "period_end"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierPrice {


    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    private UUID id;


    @ManyToOne(optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;


    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false)
    private FruitType productType;


    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;


    @Column(name = "period_end", nullable = false)
    private LocalDate periodEnd;


    @Column(name = "price_per_kg", nullable = false)
    private BigDecimal pricePerKg;
}