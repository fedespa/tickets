CREATE TABLE IF NOT EXISTS promotions (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(100) NOT NULL,
    buy_quantity INTEGER,
    pay_quantity INTEGER,
    percentage NUMERIC(5,2),
    requires_coupon BOOLEAN NOT NULL,
    max_tickets INTEGER,
    used_tickets INTEGER NOT NULL DEFAULT 0,
    valid_from TIMESTAMPTZ NOT NULL,
    valid_until TIMESTAMPTZ,
    ticket_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_promotions_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES ticket_types(id),

    CHECK (
        (buy_quantity IS NULL AND pay_quantity IS NULL)
        OR
        (
            buy_quantity IS NOT NULL
            AND pay_quantity IS NOT NULL
            AND pay_quantity <= buy_quantity
        )
    )

);

ALTER TABLE order_items
    ADD COLUMN applied_promotion_id BIGINT;

ALTER TABLE order_items
    ADD CONSTRAINT fk_order_items_promotion
        FOREIGN KEY (applied_promotion_id)
        REFERENCES promotions(id);

ALTER TABLE coupons
    ADD COLUMN promotion_id BIGINT;

ALTER TABLE coupons
    ALTER COLUMN promotion_id SET NOT NULL;

ALTER TABLE coupons
    ADD CONSTRAINT fK_coupons_promotion
        FOREIGN KEY (promotion_id)
        REFERENCES promotions(id);

