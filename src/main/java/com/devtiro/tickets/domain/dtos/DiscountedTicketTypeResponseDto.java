package com.devtiro.tickets.domain.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiscountedTicketTypeResponseDto {
    UUID ticketTypeId;
    String name;
    Double originalPrice;
    Double discountedPrice;
}