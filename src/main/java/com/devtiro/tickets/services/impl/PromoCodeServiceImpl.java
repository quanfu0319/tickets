package com.devtiro.tickets.services.impl;

import com.devtiro.tickets.domain.dtos.DiscountedTicketTypeResponseDto;
import com.devtiro.tickets.domain.entities.Event;
import com.devtiro.tickets.domain.entities.PromoCode;
import com.devtiro.tickets.domain.entities.TicketType;
import com.devtiro.tickets.domain.enums.EventStatusEnum;
import com.devtiro.tickets.exceptions.PromoCodeNotFoundException;
import com.devtiro.tickets.repositories.EventRepository;
import com.devtiro.tickets.repositories.PromoCodeRepository;
import com.devtiro.tickets.repositories.TicketTypeRepository;
import com.devtiro.tickets.services.PromoCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PromoCodeServiceImpl implements PromoCodeService {

    private final PromoCodeRepository promoCodeRepository;
    private final TicketTypeRepository ticketTypeRepository;

    @Override
    public List<DiscountedTicketTypeResponseDto> validatePromoCode(UUID eventId, String code) {
        PromoCode promoCode = promoCodeRepository.findByEventIdAndCode(eventId, code)
                .orElseThrow(() -> new PromoCodeNotFoundException(
                        String.format("Promo code with code value %s was not found", code)
                ));
        // 折扣碼有效
        List<TicketType> ticketTypes = ticketTypeRepository.findByEventId(eventId);
        List<DiscountedTicketTypeResponseDto> result = ticketTypes.stream().map(
                ticketType -> {
                    DiscountedTicketTypeResponseDto discountedTicketTypeResponseDto = new DiscountedTicketTypeResponseDto();
                    discountedTicketTypeResponseDto.setTicketTypeId(ticketType.getId());
                    discountedTicketTypeResponseDto.setName(ticketType.getName());
                    discountedTicketTypeResponseDto.setOriginalPrice(ticketType.getPrice());
                    discountedTicketTypeResponseDto.setDiscountedPrice(calculateDiscountedPrice(ticketType, promoCode));
                    return discountedTicketTypeResponseDto;
                }).toList();
        return result;
    }

    @Override
    public Double calculateDiscountedPrice(TicketType ticketType, PromoCode promoCode) {
        double originalPrice = ticketType.getPrice();
        double discountedPrice = originalPrice * (1 - promoCode.getDiscount());
        return Math.max(0.0, discountedPrice);
    }
}