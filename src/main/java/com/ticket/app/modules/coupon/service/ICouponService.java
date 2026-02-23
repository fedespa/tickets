package com.ticket.app.modules.coupon.service;

import com.ticket.app.modules.coupon.api.dto.CouponDto;
import com.ticket.app.modules.coupon.api.request.CreateCouponRequest;
import com.ticket.app.modules.coupon.api.request.ValidateCouponRequest;
import com.ticket.app.modules.coupon.api.response.ValidateCouponResponse;
import com.ticket.app.modules.coupon.exception.CouponException;

public interface ICouponService {

    CouponDto createCoupon(Long promotionId, CreateCouponRequest request, Long organizerId);

    ValidateCouponResponse validateCoupon(ValidateCouponRequest request) throws CouponException;

    void disableCoupon(Long couponId, Long organizerId);

}
