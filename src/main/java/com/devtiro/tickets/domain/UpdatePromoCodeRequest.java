package com.devtiro.tickets.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePromoCodeRequest {
    private UUID id;
    private String code;
    private Double discount;
}
