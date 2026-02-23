package com.ticket.app.modules.coupon.api.controller;

import com.ticket.app.config.security.CustomUserDetails;
import com.ticket.app.modules.coupon.api.request.ValidateCouponRequest;
import com.ticket.app.modules.coupon.api.response.ValidateCouponResponse;
import com.ticket.app.modules.coupon.service.ICouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponValidationController {

    private final ICouponService couponService;

    @PostMapping("/validate")
    public ResponseEntity<ValidateCouponResponse> validateCoupon(@Valid @RequestBody ValidateCouponRequest request){
            ValidateCouponResponse response = this.couponService.validateCoupon(request);
            return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/disable")
    public ResponseEntity<?> disableCoupon(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails user){

        Long organizerId = user.getOrganizerId();

        this.couponService.disableCoupon(id, organizerId);

        return ResponseEntity.ok().build();
    }

}
