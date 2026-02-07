package com.example.severstal.repository;

import com.example.severstal.models.entites.Supplier;
import com.example.severstal.models.entites.SupplierPrice;
import com.example.severstal.models.enums.FruitType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface SupplierPriceRepository extends JpaRepository<SupplierPrice, UUID> {

    /**
     * Find price applicable for a given supplier, product and date.
     * If multiple match due to data issue, returns the one with latest periodStart.
     */
    Optional<SupplierPrice> findFirstBySupplierAndProductTypeAndPeriodStartLessThanEqualAndPeriodEndGreaterThanEqualOrderByPeriodStartDesc(
            Supplier supplier, FruitType productType, LocalDate date1, LocalDate date2);

    /**
     * Check if there exists any price for the same supplier/product that overlaps the provided period.
     */
    @Query("""
        select case when count(p) > 0 then true else false end
        from SupplierPrice p
        where p.supplier = :supplier
          and p.productType = :productType
          and not (p.periodEnd < :start or p.periodStart > :end)
        """)
    boolean existsOverlap(@Param("supplier") Supplier supplier,
                          @Param("productType") FruitType productType,
                          @Param("start") LocalDate start,
                          @Param("end") LocalDate end);
}
