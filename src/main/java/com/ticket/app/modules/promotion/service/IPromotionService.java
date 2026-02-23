package com.ticket.app.modules.promotion.service;

import com.ticket.app.modules.promotion.api.request.CreatePromotionRequest;
import com.ticket.app.modules.promotion.api.response.PromotionDto;
import com.ticket.app.modules.ticketType.model.TicketType;

import java.math.BigDecimal;
import java.util.List;

public interface IPromotionService {

    PromotionDto createPromotion(Long ticketTypeId, CreatePromotionRequest request, Long organizerId);
    List<PromotionDto> getActivePromotions(Long ticketTypeId);


}
