package com.devtiro.tickets.repositories;

import com.devtiro.tickets.domain.entities.PromoCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PromoCodeRepository extends JpaRepository<PromoCode, UUID> {

    Optional<PromoCode> findByEventIdAndCode(UUID eventId, String Code);
}