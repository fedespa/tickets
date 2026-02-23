package com.ticket.app.modules.promotion.service;

import com.ticket.app.modules.coupon.exception.CouponNotValidException;
import com.ticket.app.modules.coupon.model.Coupon;
import com.ticket.app.modules.coupon.repository.CouponRepository;
import com.ticket.app.modules.promotion.api.request.PriceResult;
import com.ticket.app.modules.promotion.model.Promotion;
import com.ticket.app.modules.promotion.repository.PromotionRepository;
import com.ticket.app.modules.ticketType.model.TicketType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PricingService implements IPricingService {

    private final PromotionRepository promotionRepository;
    private final CouponRepository couponRepository;
    private final List<IPromotionCalculator> calculators;

    @Override
    public PriceResult calculatePrice(TicketType ticketType, int quantity, String couponCode) {

        BigDecimal baseUnitPrice = ticketType.getPrice();

        BigDecimal subTotal = baseUnitPrice
                .multiply(BigDecimal.valueOf(quantity));


        BigDecimal finalPrice;

        Promotion promo = resolvePromotion(ticketType, couponCode, quantity);

        if (promo == null) {
            finalPrice = subTotal;
        } else {
            IPromotionCalculator calc = this.calculators.stream()
                    .filter(c -> c.supports(promo))
                    .reduce((a, b) -> {
                        throw new IllegalStateException( "Multiple calculators found for promo type " + promo.getType() );
                    })
                    .orElseThrow(() -> new IllegalStateException( "No calculator found for promo type " + promo.getType() ) );

            finalPrice = calc.calculatePrice(baseUnitPrice, quantity, promo);
        }

        BigDecimal discountedUnitPrice = finalPrice.divide
                (
                        BigDecimal.valueOf(quantity),
                        2,
                        BigDecimal.ROUND_HALF_UP
                );

        BigDecimal check = discountedUnitPrice.multiply(BigDecimal.valueOf(quantity));

        if (check.compareTo(finalPrice) != 0) {
            throw new IllegalStateException(
                    "Financial inconsistency detected"
            );
        }

        BigDecimal discountedAmount = subTotal.subtract(finalPrice);

        return new PriceResult(
                baseUnitPrice,
                discountedUnitPrice,
                subTotal,
                discountedAmount,
                finalPrice,
                promo
        );

    }

    private Promotion resolvePromotion(TicketType ticketType, String couponCode, int quantity) {

        Instant now = Instant.now();

        if (couponCode != null) {

            Coupon coupon = this.couponRepository
                    .findValidCoupon(couponCode, now)
                    .orElseThrow(
                            () -> new CouponNotValidException("Cupón inválido o expirado")
                    );

            return coupon.getPromotion();
        }

        return this.promotionRepository
                .findValidAutomaticPromotions (
                    ticketType.getId(),
                    now,
                    quantity,
                    PageRequest.of(0,1)
                )
                .stream()
                .findFirst()
                .orElse(null);

    }

}
