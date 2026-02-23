CREATE TABLE IF NOT EXISTS users (

    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(100) NOT NULL UNIQUE,
    first_name VARCHAR(40) NOT NULL,
    last_name VARCHAR(40) NOT NULL,
    password TEXT NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    document_number VARCHAR(30) UNIQUE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()

);

CREATE TABLE IF NOT EXISTS organizer_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    bio VARCHAR(255),
    phone_contact VARCHAR(50),
    logo_url VARCHAR(50),
    cover_image_url VARCHAR(50),
    instagram_url VARCHAR(50),
    facebook_url VARCHAR(50),
    twitter_url VARCHAR(50),
    linkedin_url VARCHAR(50),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_organizer_profiles_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS events (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(50) NOT NULL,
    description VARCHAR(500) NOT NULL,
    start_at TIMESTAMPTZ NOT NULL,
    end_at TIMESTAMPTZ NOT NULL,
    address VARCHAR(50),
    city VARCHAR(50),
    country VARCHAR(50),
    status VARCHAR(100) NOT NULL,
    cover_image_url VARCHAR(255),
    organizer_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_events_organizer_profile
        FOREIGN KEY (organizer_id)
        REFERENCES organizer_profiles(id)

);

CREATE TABLE IF NOT EXISTS coupons (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) NOT NULL,
    percentage_discount NUMERIC(4,2) DEFAULT 0.00,
    expires_at TIMESTAMPTZ NOT NULL,
    max_uses INTEGER,
    used_count INTEGER,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGSERIAL PRIMARY KEY,
    status VARCHAR(100) NOT NULL,
    expires_at TIMESTAMPTZ,
    buyer_email VARCHAR(50),
    buyer_name VARCHAR(50),
    buyer_document_number VARCHAR(50),
    total NUMERIC(10,2) NOT NULL,
    external_reference VARCHAR(100),
    preference_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS payment_transactions (
    id BIGSERIAL PRIMARY KEY,
    external_payment_id VARCHAR(100) UNIQUE NOT NULL,
    preference_id VARCHAR(50) NOT NULL,
    paid_at TIMESTAMPTZ,
    order_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    status_detail VARCHAR(255),
    payment_method VARCHAR(50) NOT NULL,
    amount NUMERIC(10,2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_payment_transactions_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id)
);

CREATE TABLE IF NOT EXISTS ticket_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    price NUMERIC(8,2) NOT NULL,
    available_stock INTEGER NOT NULL,
    event_id BIGINT NOT NULL,
    version BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_ticket_types_event
        FOREIGN KEY (event_id)
        REFERENCES events(id)
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    ticket_type_id BIGINT NOT NULL,
    amount INTEGER NOT NULL,
    unit_price NUMERIC(10,2),
    discounted_unit_price NUMERIC(10,2),
    sub_total NUMERIC(10,2) NOT NULL,
    final_price NUMERIC(10,2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id)
        REFERENCES orders(id),
    CONSTRAINT fk_order_items_ticket_type
        FOREIGN KEY (ticket_type_id)
        REFERENCES ticket_types(id)
);

CREATE TABLE IF NOT EXISTS tickets (
    id BIGSERIAL PRIMARY KEY,
    ticket_type_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    status VARCHAR(100) NOT NULL,
    qr_token UUID UNIQUE NOT NULL,
    used_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_tickets_ticket_type
            FOREIGN KEY (ticket_type_id)
            REFERENCES ticket_types(id),
    CONSTRAINT fk_tickets_order
            FOREIGN KEY (order_id)
            REFERENCES orders(id)
);