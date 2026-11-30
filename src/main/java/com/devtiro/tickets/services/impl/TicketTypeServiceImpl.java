package com.devtiro.tickets.services.impl;

import com.devtiro.tickets.domain.entities.PromoCode;
import com.devtiro.tickets.domain.entities.Ticket;
import com.devtiro.tickets.domain.enums.PromoCodeStatusEnum;
import com.devtiro.tickets.domain.enums.TicketStatusEnm;
import com.devtiro.tickets.domain.entities.TicketType;
import com.devtiro.tickets.domain.entities.User;
import com.devtiro.tickets.exceptions.TicketTypeNotFoundException;
import com.devtiro.tickets.exceptions.TicketsSoldOutException;
import com.devtiro.tickets.exceptions.UserNotFoundException;
import com.devtiro.tickets.repositories.PromoCodeRepository;
import com.devtiro.tickets.repositories.TicketRepository;
import com.devtiro.tickets.repositories.TicketTypeRepository;
import com.devtiro.tickets.repositories.UserRepository;
import com.devtiro.tickets.services.PromoCodeService;
import com.devtiro.tickets.services.QrCodeService;
import com.devtiro.tickets.services.TicketTypeService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketTypeServiceImpl implements TicketTypeService {

    private final UserRepository userRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final TicketRepository ticketRepository;
    private final QrCodeService qrCodeService;
    private final PromoCodeService promoCodeService;
    private final PromoCodeRepository promoCodeRepository;

    @Override
    @Transactional
    public Ticket purchaseTicket(UUID userId, UUID ticketTypeId, UUID eventId, String code) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(
                String.format("User with ID %s was not found", userId)
        ));

        TicketType ticketType = ticketTypeRepository.findById(ticketTypeId)
                .orElseThrow(() -> new TicketTypeNotFoundException(
                        String.format("Ticket type with ID %s was not found", ticketTypeId)
                ));



        int purchasedTickets = ticketRepository.countByTicketTypeId(ticketType.getId());
        Integer totalAvailable = ticketType.getTotalAvailable();

        if(purchasedTickets + 1 > totalAvailable) {
            throw new TicketsSoldOutException();
        }

        Ticket ticket = new Ticket();
        ticket.setStatus(TicketStatusEnm.PURCHASED);
        ticket.setTicketType(ticketType);
        ticket.setPurchaser(user);
        // 使用者沒輸入折扣碼
        if(code == null || code.isBlank()) {
            ticket.setPromoCodeStatus(PromoCodeStatusEnum.INVALID);
            ticket.setFinalPrice(ticketType.getPrice());
        }
        // 使用者有輸入折扣碼
        else {
            Optional<PromoCode> promoCodeOpt = promoCodeRepository.findByEventIdAndCode(eventId, code);
            if(promoCodeOpt.isPresent()) {
                PromoCode promoCode = promoCodeOpt.get();
                ticket.setPromoCodeStatus(PromoCodeStatusEnum.VALID);
                Double discountedPrice = promoCodeService.calculateDiscountedPrice(ticketType, promoCode);
                ticket.setFinalPrice(discountedPrice);
            }
            // 輸入了折扣碼但查不到：維持原價，避免 finalPrice 為 null
            else {
                ticket.setPromoCodeStatus(PromoCodeStatusEnum.INVALID);
                ticket.setFinalPrice(ticketType.getPrice());
            }
        }

        Ticket saveTicket = ticketRepository.save(ticket);
        qrCodeService.generateQrCode(saveTicket);

        return ticketRepository.save(saveTicket);
    }
}