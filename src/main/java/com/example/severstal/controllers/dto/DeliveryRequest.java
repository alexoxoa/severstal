package com.example.severstal.controllers.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryRequest {

    @NotNull(message = "deliveryDate is required")
    private LocalDate deliveryDate;

    @NotNull(message = "items is required")
    @Size(min = 1, message = "items must contain at least one item")
    private List<@Valid DeliveryItemRequest> items;
}
