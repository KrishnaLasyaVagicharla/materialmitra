
CREATE DATABASE IF NOT EXISTS defaultdb;
USE defaultdb;

-- 1. Users
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) DEFAULT NULL,
    email VARCHAR(150) NOT NULL,
    name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('BUYER','SUPPLIER','VERIFIER') NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY UK6dotkott2kjsp8vw4d0m25fb7 (email)
);

-- 2. Material Listings
CREATE TABLE material_listings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    available_quantity DECIMAL(12,2) NOT NULL,
    category ENUM('CONSTRUCTION','ELECTRONICS','GLASS','METAL','OTHER','PACKAGING','PLASTIC','TEXTILE','WOOD') NOT NULL,
    composition VARCHAR(255) DEFAULT NULL,
    condition_grade ENUM('FAIR','GOOD','NEW','POOR') NOT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    description VARCHAR(1000) DEFAULT NULL,
    dimensions VARCHAR(100) DEFAULT NULL,
    image_url VARCHAR(255) DEFAULT NULL,
    location VARCHAR(200) NOT NULL,
    pickup_terms VARCHAR(255) DEFAULT NULL,
    status ENUM('ACTIVE','COMPLETED','FULLY_RESERVED','REMOVED','UNDER_REVIEW') NOT NULL,
    title VARCHAR(150) NOT NULL,
    total_quantity DECIMAL(12,2) NOT NULL,
    unit ENUM('KG','LITRES','METRES','PIECES','SQUARE_METRES') NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    version BIGINT DEFAULT NULL,
    supplier_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY FK51pno8y3tt6ykf3mwqgf516b4 (supplier_id),
    CONSTRAINT FK51pno8y3tt6ykf3mwqgf516b4
        FOREIGN KEY (supplier_id) REFERENCES users(id)
);

-- 3. Buyer Requirements
CREATE TABLE buyer_requirements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    category ENUM('CONSTRUCTION','ELECTRONICS','GLASS','METAL','OTHER','PACKAGING','PLASTIC','TEXTILE','WOOD') NOT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    location VARCHAR(200) NOT NULL,
    max_budget DECIMAL(12,2) DEFAULT NULL,
    notes VARCHAR(500) DEFAULT NULL,
    quantity DECIMAL(12,2) NOT NULL,
    send_to_all BIT(1) NOT NULL,
    status ENUM('CLOSED','OPEN') NOT NULL,
    target_supplier_ids VARCHAR(500) DEFAULT NULL,
    title VARCHAR(150) NOT NULL,
    unit ENUM('KG','LITRES','METRES','PIECES','SQUARE_METRES') NOT NULL,
    buyer_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY FKd7iw3346cugyp5ivejfpuuabc (buyer_id),
    CONSTRAINT FKd7iw3346cugyp5ivejfpuuabc
        FOREIGN KEY (buyer_id) REFERENCES users(id)
);

-- 4. Exchange Requests
CREATE TABLE exchange_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) DEFAULT NULL,
    current_qty DECIMAL(12,2) NOT NULL,
    proposed_terms VARCHAR(255) DEFAULT NULL,
    requested_qty DECIMAL(12,2) NOT NULL,
    status ENUM('ACCEPTED','CANCELLED','COUNTERED','PENDING','REJECTED') NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    buyer_id BIGINT NOT NULL,
    listing_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY FKks6niy55pv52cnbmov0000b7o (buyer_id),
    KEY FKfbwxnpt0h7tcxeb22c6wwjx1x (listing_id),
    CONSTRAINT FKks6niy55pv52cnbmov0000b7o
        FOREIGN KEY (buyer_id) REFERENCES users(id),
    CONSTRAINT FKfbwxnpt0h7tcxeb22c6wwjx1x
        FOREIGN KEY (listing_id) REFERENCES material_listings(id)
);

-- 5. Exchanges
CREATE TABLE exchanges (
    id BIGINT NOT NULL AUTO_INCREMENT,
    agreed_qty DECIMAL(12,2) NOT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    pickup_slot DATETIME(6) DEFAULT NULL,
    status ENUM('CANCELLED','DISPUTED','PENDING_SCHEDULE','SCHEDULED','VERIFIED') NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    request_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY UKnrshhjadriavbt8eoawf4n6fd (request_id),
    CONSTRAINT FKdln5l15uwe1w4qnir7rrqa9bf
        FOREIGN KEY (request_id) REFERENCES exchange_requests(id)
);

-- 6. Request Negotiations
CREATE TABLE request_negotiations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    action ENUM('ACCEPTED','CANCELLED','COUNTERED','REJECTED','REQUESTED') NOT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    qty DECIMAL(12,2) DEFAULT NULL,
    terms VARCHAR(255) DEFAULT NULL,
    actor_id BIGINT NOT NULL,
    request_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY FKobbncqnsr3bugq28yiwsml0fr (actor_id),
    KEY FKnht2vho1cn5l7gb2pyp20tdim (request_id),
    CONSTRAINT FKnht2vho1cn5l7gb2pyp20tdim
        FOREIGN KEY (request_id) REFERENCES exchange_requests(id),
    CONSTRAINT FKobbncqnsr3bugq28yiwsml0fr
        FOREIGN KEY (actor_id) REFERENCES users(id)
);

-- 7. Handover Proofs
CREATE TABLE handover_proofs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    buyer_confirmed_at DATETIME(6) DEFAULT NULL,
    buyer_qty DECIMAL(12,2) DEFAULT NULL,
    confirmed_at DATETIME(6) DEFAULT NULL,
    created_at DATETIME(6) DEFAULT NULL,
    proof_url VARCHAR(255) DEFAULT NULL,
    supplier_confirmed_at DATETIME(6) DEFAULT NULL,
    supplier_qty DECIMAL(12,2) DEFAULT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    verified_qty DECIMAL(12,2) DEFAULT NULL,
    verifier_note VARCHAR(255) DEFAULT NULL,
    exchange_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY UKt4t6ldakaqwo8mgm31hi8nd9k (exchange_id),
    CONSTRAINT FKo5h4qk5uhj5tdqxfu8kjpbrna
        FOREIGN KEY (exchange_id) REFERENCES exchanges(id)
);

-- 8. Listing Flags
CREATE TABLE listing_flags (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) DEFAULT NULL,
    reason VARCHAR(500) NOT NULL,
    reviewed_at DATETIME(6) DEFAULT NULL,
    status ENUM('DISMISSED','OPEN','UPHELD') NOT NULL,
    updated_at DATETIME(6) DEFAULT NULL,
    verifier_note VARCHAR(255) DEFAULT NULL,
    listing_id BIGINT NOT NULL,
    reporter_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY UKodto9qvf4ch2ah4wurgk607si (listing_id, reporter_id),
    KEY FK4o3fvs7pa3mme7c929itdsqh7 (reporter_id),
    CONSTRAINT FK4o3fvs7pa3mme7c929itdsqh7
        FOREIGN KEY (reporter_id) REFERENCES users(id),
    CONSTRAINT FK5x2g14f63hs7f9tikybu0u9ue
        FOREIGN KEY (listing_id) REFERENCES material_listings(id)
);

-- 9. Notifications
CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    created_at DATETIME(6) DEFAULT NULL,
    message VARCHAR(255) NOT NULL,
    is_read BIT(1) NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY FK9y21adhxn0ayjhfocscqox7bh (user_id),
    CONSTRAINT FK9y21adhxn0ayjhfocscqox7bh
        FOREIGN KEY (user_id) REFERENCES users(id)
);
