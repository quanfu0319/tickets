package com.devtiro.tickets.controllers;

import com.devtiro.tickets.domain.dtos.DiscountedTicketTypeResponseDto;
import com.devtiro.tickets.domain.entities.PromoCode;
import com.devtiro.tickets.services.PromoCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/events/{eventId}/promo-codes")
public class PromoCodeController {

    private final PromoCodeService promoCodeService;

    @PostMapping(path = "/validate")
    public ResponseEntity<List<DiscountedTicketTypeResponseDto>> validatePromoCode(
            @PathVariable UUID eventId,
            @RequestParam String code) {
        List<DiscountedTicketTypeResponseDto> discountedTicketTypes =
                promoCodeService.validatePromoCode(eventId, code);
        return new ResponseEntity<>(discountedTicketTypes, HttpStatus.OK);
    }
}