package com.devtiro.tickets.domain.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreatePromoCodeRequestDto {

    @NotBlank(message = "Promo code value is required")
    private String code;

    @NotNull(message = "Discount is required")
    @Positive(message = "Discount must greater than zero")
    private Double discount;
}
