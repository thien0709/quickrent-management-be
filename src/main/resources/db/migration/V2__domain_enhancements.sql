-- V2: Phase 2 domain schema enhancements (Soft Delete, Relationships, Deposit Status, Anti-Spam Rating, Indexes)

-- 1. Soft delete columns for historical entities
ALTER TABLE users ADD COLUMN deleted_at DATETIME(6) NULL;
ALTER TABLE items ADD COLUMN deleted_at DATETIME(6) NULL;

-- 2. Link transport_packages optionally to rental_requests
ALTER TABLE transport_packages ADD COLUMN rental_request_id BIGINT NULL;
CREATE INDEX rental_request_id ON transport_packages (rental_request_id);
ALTER TABLE transport_packages
    ADD CONSTRAINT fk_transport_packages_rental_request
    FOREIGN KEY (rental_request_id) REFERENCES rental_requests (id);

-- 3. Deposit status, penalty amount, and updated_at on rental_transactions
ALTER TABLE rental_transactions
    ADD COLUMN deposit_status ENUM('NOT_REQUIRED', 'HELD', 'REFUNDED', 'PARTIALLY_REFUNDED', 'FORFEITED') DEFAULT 'NOT_REQUIRED';
ALTER TABLE rental_transactions
    ADD COLUMN penalty_amount DECIMAL(10, 2) DEFAULT 0.00;
ALTER TABLE rental_transactions
    ADD COLUMN updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6);

-- 4. Optional item rating link + anti-spam unique constraint on ratings
ALTER TABLE ratings ADD COLUMN item_id BIGINT NULL;
CREATE INDEX item_id ON ratings (item_id);
ALTER TABLE ratings
    ADD CONSTRAINT fk_ratings_item
    FOREIGN KEY (item_id) REFERENCES items (id);
ALTER TABLE ratings
    ADD CONSTRAINT uk_rating_tx_rater UNIQUE (transaction_type, transaction_id, rater_id);

-- 5. Composite indexes for hot queries
CREATE INDEX idx_rental_item_status_time
    ON rental_requests (item_id, status, rental_start_time, rental_end_time);
CREATE INDEX idx_notification_user_read_created
    ON notifications (user_id, is_read, created_at);
CREATE INDEX idx_transport_status_depart
    ON transport_services (status, depart_time);
