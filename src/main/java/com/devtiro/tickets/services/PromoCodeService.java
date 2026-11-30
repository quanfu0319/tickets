package com.devtiro.tickets.services;

import com.devtiro.tickets.domain.dtos.DiscountedTicketTypeResponseDto;
import com.devtiro.tickets.domain.entities.PromoCode;
import com.devtiro.tickets.domain.entities.TicketType;

import java.util.List;
import java.util.UUID;

public interface PromoCodeService {
    List<DiscountedTicketTypeResponseDto> validatePromoCode(UUID eventId, String code);
    Double calculateDiscountedPrice(TicketType ticketType, PromoCode promoCode);
}