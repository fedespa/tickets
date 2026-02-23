package com.ticket.app.modules.promotion.api.controller;

import com.ticket.app.config.security.CustomUserDetails;
import com.ticket.app.modules.promotion.api.request.CreatePromotionRequest;
import com.ticket.app.modules.promotion.api.response.PromotionDto;
import com.ticket.app.modules.promotion.api.response.PromotionListResponse;
import com.ticket.app.modules.promotion.service.IPromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ticket-types/{ticketTypeId}/promotions")
@RequiredArgsConstructor
public class PromotionController {

    private final IPromotionService promotionService;

    @PreAuthorize("hasRole('ORGANIZER')")
    @PostMapping
    public ResponseEntity<PromotionDto> createPromotion(
            @PathVariable Long ticketTypeId,
            @Valid @RequestBody CreatePromotionRequest request,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ){

        Long organizerId = userDetails.getOrganizerId();

        PromotionDto response = this.promotionService.createPromotion(ticketTypeId, request, organizerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<PromotionListResponse> getActivePromotions(
            @PathVariable Long ticketTypeId,
            @RequestParam(name = "active", required = false, defaultValue = "false") boolean active
    ) {
        if (active) {
            List<PromotionDto> promotions = this.promotionService.getActivePromotions(ticketTypeId);
            return ResponseEntity.ok().body(new PromotionListResponse(promotions));
        }

        return ResponseEntity.ok().body(new PromotionListResponse(List.of()));
    }


}
