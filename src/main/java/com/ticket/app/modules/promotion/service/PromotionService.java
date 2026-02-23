package com.ticket.app.modules.promotion.service;

import com.ticket.app.modules.event.exceptions.UnauthorizedEventException;
import com.ticket.app.modules.promotion.api.request.CreatePromotionRequest;
import com.ticket.app.modules.promotion.api.response.PromotionDto;
import com.ticket.app.modules.promotion.exceptions.PromotionCreationException;
import com.ticket.app.modules.promotion.mapper.PromotionMapper;
import com.ticket.app.modules.promotion.model.Promotion;
import com.ticket.app.modules.promotion.repository.PromotionRepository;
import com.ticket.app.modules.ticketType.exceptions.TicketTypeException;
import com.ticket.app.modules.ticketType.model.TicketType;
import com.ticket.app.modules.ticketType.repository.TicketTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PromotionService implements IPromotionService {

    private final PromotionRepository promotionRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final PromotionMapper promotionMapper;

    public PromotionDto createPromotion(Long ticketTypeId, CreatePromotionRequest request, Long organizerId) {

        TicketType ticketType = this.ticketTypeRepository.findById(ticketTypeId)
                .orElseThrow(() -> new TicketTypeException("Ticket no encontrado."));

        Long eventOrganizerId = ticketType.getEvent().getOrganizer().getId();

        if (!organizerId.equals(eventOrganizerId)) {
            throw new UnauthorizedEventException("No eres el creador del evento");
        }

        switch (request.type()) {
            case BUX_X_PAY_Y -> {
                if (request.percentage() != null) {
                    throw new PromotionCreationException("El porcentaje no debe ser enviado.");
                }

                if (request.payQuantity() == null || request.buyQuantity() == null) {
                    throw new PromotionCreationException("La cantidad que paga y que compra es obligatoria.");
                }

                if (request.payQuantity() > request.buyQuantity()) {
                    throw new PromotionCreationException("El usuario no puede pagar mas entradas de las que compro.");
                }
            }

            case PERCENTAGE -> {
                if (request.percentage() == null) {
                    throw new PromotionCreationException("El porcentaje no puede ser null.");
                }

                if (request.percentage().compareTo(BigDecimal.ZERO) <= 0 ||
                        request.percentage().compareTo(BigDecimal.valueOf(100)) > 0
                ) {
                    throw new PromotionCreationException("El porcentaje debe estar entre 1 y 100.");
                }

                if (request.buyQuantity() != null || request.payQuantity() != null) {
                    throw new PromotionCreationException("La cantidad que el usuario compra y paga es obligatoria.");
                }
            }
        }

        Instant now = Instant.now();

        Instant validUntil = request.validUntil();
        Instant validFrom = request.validFrom();

        if (validUntil != null && validUntil.isBefore(now)) {
            throw new PromotionCreationException("Válido hasta no puede ser en el pasado.");
        }

        if (validFrom != null && validUntil != null && validFrom.isAfter(validUntil)) {
            throw new PromotionCreationException("Válido desde no puede ser despues que valido hasta.");
        }

        Promotion promotion = Promotion.builder()
                .type(request.type())
                .buyQuantity(request.buyQuantity())
                .payQuantity(request.payQuantity())
                .percentage(request.percentage())
                .requiresCoupon(request.requiresCoupon())
                .maxTickets(request.maxTickets())
                .usedTickets(0)
                .validFrom(Optional.ofNullable(request.validFrom()).orElse(now))
                .validUntil(request.validUntil())
                .ticketType(ticketType)
                .build();

        Promotion promotionSaved = this.promotionRepository.save(promotion);

        return this.promotionMapper.toDto(promotionSaved);

    }

    public List<PromotionDto> getActivePromotions(Long ticketTypeId) {

        List<Promotion> promotions = this.promotionRepository.findActivePromotions(ticketTypeId, Instant.now());

        return promotions.stream()
                .map(promotionMapper::toDto)
                .toList();
    }


}
