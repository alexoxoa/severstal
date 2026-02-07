package com.example.severstal.config;

import com.example.severstal.models.entites.Delivery;
import com.example.severstal.models.entites.DeliveryItem;
import com.example.severstal.models.entites.Supplier;
import com.example.severstal.models.entites.SupplierPrice;
import com.example.severstal.models.enums.FruitType;
import com.example.severstal.repository.DeliveryRepository;
import com.example.severstal.repository.SupplierPriceRepository;
import com.example.severstal.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataLoader implements CommandLineRunner {

    private final SupplierRepository supplierRepository;
    private final SupplierPriceRepository supplierPriceRepository;
    private final DeliveryRepository deliveryRepository;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Если таблицы уже содержат данные — не будем сиды дублировать
        if (!supplierRepository.findAll().isEmpty() && !deliveryRepository.findAll().isEmpty()) {
            return;
        }

        // Для простоты: читаем всех поставщиков (созданные миграцией V1)
        List<Supplier> suppliers = supplierRepository.findAll();
        if (suppliers.isEmpty()) return;

        LocalDate deliveryDate1 = LocalDate.now().minusDays(10);
        LocalDate deliveryDate2 = LocalDate.now().minusDays(3);

        for (Supplier s : suppliers) {
            // создаём одну или две поставки на тест
            createDeliveryForSupplier(s, deliveryDate1);
            createDeliveryForSupplier(s, deliveryDate2);
        }
    }

    private void createDeliveryForSupplier(Supplier s, LocalDate date) {
        // Пробуем найти применимую цену для каждого продукта (если нет — поставим 0)
        BigDecimal priceApple = findPrice(s.getId(), FruitType.APPLE_GALA, date);
        BigDecimal pricePear  = findPrice(s.getId(), FruitType.PEAR_BARTLETT, date);

        DeliveryItem item1 = DeliveryItem.builder()
                .id(UUID.randomUUID())
                .productType(FruitType.APPLE_GALA)
                .weightKg(new BigDecimal("120.5"))
                .unitPrice(priceApple)
                .totalCost(priceApple.multiply(new BigDecimal("120.5")))
                .build();

        DeliveryItem item2 = DeliveryItem.builder()
                .id(UUID.randomUUID())
                .productType(FruitType.PEAR_BARTLETT)
                .weightKg(new BigDecimal("55.75"))
                .unitPrice(pricePear)
                .totalCost(pricePear.multiply(new BigDecimal("55.75")))
                .build();

        Delivery d = Delivery.builder()
                .id(UUID.randomUUID())
                .supplier(s)
                .deliveryDate(date)
                .items(List.of(item1, item2))
                .totalWeightKg(item1.getWeightKg().add(item2.getWeightKg()))
                .totalCost(item1.getTotalCost().add(item2.getTotalCost()))
                .build();

        deliveryRepository.save(d);
    }

    private BigDecimal findPrice(UUID supplierId, FruitType type, LocalDate date) {
        List<SupplierPrice> prices = supplierPriceRepository
                .findBySupplierAndProductAndDate(
                        Supplier.builder().id(supplierId).build(),
                        type,
                        date
                );
        if (prices.isEmpty()) return BigDecimal.ZERO;
        // взять последний по period_start
        return prices.stream()
                .sorted((a,b) -> b.getPeriodStart().compareTo(a.getPeriodStart()))
                .findFirst()
                .get()
                .getPricePerKg();
    }
}
