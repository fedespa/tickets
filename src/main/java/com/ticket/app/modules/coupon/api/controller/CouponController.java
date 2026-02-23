package com.ticket.app.modules.coupon.api.controller;

import com.ticket.app.config.security.CustomUserDetails;
import com.ticket.app.modules.coupon.api.dto.CouponDto;
import com.ticket.app.modules.coupon.api.request.CreateCouponRequest;
import com.ticket.app.modules.coupon.service.ICouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotions/{promotionId}/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final ICouponService couponService;

    @PostMapping
    @PreAuthorize("hasRole('ORGANIZER')")
    public ResponseEntity<CouponDto> createCoupon(
            @PathVariable Long promotionId,
            @Valid @RequestBody CreateCouponRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {

        Long organizerId = user.getOrganizerId();

        CouponDto couponDto = this.couponService.createCoupon(promotionId, request, organizerId);

        return ResponseEntity.status(HttpStatus.CREATED).body(couponDto);
    }

}
