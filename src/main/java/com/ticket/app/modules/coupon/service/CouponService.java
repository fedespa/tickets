package com.ticket.app.modules.coupon.service;

import com.ticket.app.modules.coupon.api.request.ValidateCouponRequest;
import com.ticket.app.modules.coupon.api.response.ValidateCouponResponse;
import com.ticket.app.modules.coupon.exception.CouponException;
import com.ticket.app.modules.coupon.api.dto.CouponDto;
import com.ticket.app.modules.coupon.api.request.CreateCouponRequest;
import com.ticket.app.modules.coupon.exception.CouponNotValidException;
import com.ticket.app.modules.coupon.model.Coupon;
import com.ticket.app.modules.coupon.repository.CouponRepository;
import com.ticket.app.modules.event.exceptions.UnauthorizedEventException;
import com.ticket.app.modules.promotion.exceptions.PromotionNotFoundException;
import com.ticket.app.modules.promotion.mapper.PromotionMapper;
import com.ticket.app.modules.promotion.model.Promotion;
import com.ticket.app.modules.promotion.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CouponService implements ICouponService {

    private final CouponRepository couponRepository;
    private final PromotionRepository promotionRepository;
    private final PromotionMapper promotionMapper;

    private static final String CHAR_POOL = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom random = new SecureRandom();

    @Override
    @Transactional
    public CouponDto createCoupon(Long promotionId, CreateCouponRequest request, Long organizerId) {

        Promotion promotion = this.promotionRepository.findByIdWithOrganizer(promotionId)
                .orElseThrow(PromotionNotFoundException::new);

        Long promotionOrganizerId = promotion.getTicketType().getEvent().getOrganizer().getId();

        if (!promotionOrganizerId.equals(organizerId)) {
            throw new UnauthorizedEventException("No eres el creador de la promoción ni del evento.");
        }

        if (!promotion.isRequiresCoupon()) {
            throw new CouponException("La promoción no acepta cupones.");
        }

        Instant now = Instant.now();

        if (request.expiresAt().isBefore(now)) {
            throw new CouponException("El cupón no puede expirar en una fecha pasada.");
        }

        String code = resolveCouponCode(request);

        Coupon coupon = Coupon.builder()
                .expiresAt(request.expiresAt())
                .maxUses(request.maxUses())
                .promotion(promotion)
                .code(code)
                .build();

        Coupon savedCoupon = this.couponRepository.save(coupon);

        return new CouponDto(
                savedCoupon.getId(),
                savedCoupon.getCode(),
                savedCoupon.getExpiresAt(),
                savedCoupon.getMaxUses(),
                savedCoupon.getUsedCount()
        );
    }

    @Override
    public ValidateCouponResponse validateCoupon(ValidateCouponRequest request) throws CouponException {
        Instant now = Instant.now();

        Coupon coupon = this.couponRepository.findValidCouponForTicket(request.code(), request.ticketTypeId(), now)
                .orElseThrow(() -> new CouponNotValidException("Cupón inválido o expirado"));

        return new ValidateCouponResponse(this.promotionMapper.toDto(coupon.getPromotion()));
    }

    @Override
    public void disableCoupon(Long couponId, Long organizerId) {
        Coupon coupon = this.couponRepository.findCouponByIdWithOrganizer(couponId, organizerId)
                .orElseThrow(() -> new UnauthorizedEventException("No eres dueño del evento."));

        coupon.expireCoupon();

        this.couponRepository.save(coupon);
    }

    private String resolveCouponCode(CreateCouponRequest request) {
        if (request.code() != null && !request.code().isBlank()) {

            String code = request.code().trim().toUpperCase();

            if (this.couponRepository.existsByCodeIgnoreCase(code)) {
                throw new CouponException("El cupón ya existe.");
            }

            return code;
        }

        return generateUniqueCouponCode();
    }

    private String generateCouponCode() {
        int length = 8;
        StringBuilder code = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            code.append(CHAR_POOL.charAt(random.nextInt(CHAR_POOL.length())));
        }

        return "PROMO-" + code;
    }

    private String generateUniqueCouponCode() {
        String code;
        do {
            code = generateCouponCode();
        } while (this.couponRepository.existsByCodeIgnoreCase(code));

        return code;
    }

}
