package com.devtiro.tickets.domain.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePromoCodeRequestDto {

    private UUID id;

    @NotBlank(message = "Promo code is required")
    private String code;

    @NotNull(message = "Discount is required")
    @Positive(message = "Discount must greater than zero")
    private Double discount;
}
