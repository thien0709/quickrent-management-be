-- V1: Baseline schema for QuickRent Management BE (MySQL 8 / TiDB Cloud compatible)

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    phone_number VARCHAR(20),
    avatar_url VARCHAR(255),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    role ENUM('ADMIN', 'USER') DEFAULT 'USER',
    is_active BIT DEFAULT 1,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT username UNIQUE (username),
    CONSTRAINT email UNIQUE (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TINYTEXT,
    image_url TINYTEXT,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TINYTEXT,
    image_primary TINYTEXT,
    deposit_amount DECIMAL(10, 2) DEFAULT 0.00,
    rental_price_per_hour DECIMAL(10, 2) NOT NULL,
    condition_status ENUM('GOOD', 'NEW', 'POOR') DEFAULT 'GOOD',
    availability_status ENUM('AVAILABLE', 'RENTED', 'UNAVAILABLE') DEFAULT 'AVAILABLE',
    lat DECIMAL(10, 8),
    lng DECIMAL(11, 8),
    is_active BIT DEFAULT 1,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX owner_id (owner_id),
    INDEX category_id (category_id),
    INDEX index_item_title (title),
    CONSTRAINT fk_items_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT fk_items_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS item_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    INDEX item_id (item_id),
    CONSTRAINT fk_item_images_item FOREIGN KEY (item_id) REFERENCES items (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rental_requests (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_id BIGINT NOT NULL,
    renter_id BIGINT NOT NULL,
    rental_start_time DATETIME(6) NOT NULL,
    rental_end_time DATETIME(6) NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    status ENUM('CANCELLED', 'COMPLETED', 'CONFIRMED', 'PENDING', 'READY_FOR_PICKUP', 'REJECTED', 'RENTING', 'RETURNED') DEFAULT 'PENDING',
    payment_method ENUM('BANKING', 'CASH') DEFAULT 'CASH',
    lat_from DECIMAL(10, 8),
    lng_from DECIMAL(11, 8),
    lat_to DECIMAL(10, 8),
    lng_to DECIMAL(11, 8),
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX item_id (item_id),
    INDEX renter_id (renter_id),
    CONSTRAINT fk_rental_requests_item FOREIGN KEY (item_id) REFERENCES items (id),
    CONSTRAINT fk_rental_requests_renter FOREIGN KEY (renter_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rental_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    rental_request_id BIGINT NOT NULL,
    transaction_code VARCHAR(50),
    payment_method ENUM('BANKING', 'CASH') DEFAULT 'CASH',
    payment_status ENUM('FAILED', 'PAID', 'PENDING', 'REFUNDED') DEFAULT 'PENDING',
    amount DECIMAL(10, 2) NOT NULL,
    deposit_amount DECIMAL(10, 2) DEFAULT 0.00,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT rental_request_id UNIQUE (rental_request_id),
    CONSTRAINT transaction_code UNIQUE (transaction_code),
    CONSTRAINT fk_rental_transactions_request FOREIGN KEY (rental_request_id) REFERENCES rental_requests (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    transaction_id BIGINT NOT NULL,
    image_type ENUM('PICKUP', 'RETURN') NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    INDEX transaction_id (transaction_id),
    CONSTRAINT fk_transactions_images_tx FOREIGN KEY (transaction_id) REFERENCES rental_transactions (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transport_services (
    id BIGINT NOT NULL AUTO_INCREMENT,
    driver_id BIGINT NOT NULL,
    from_latitude DECIMAL(10, 8) NOT NULL,
    from_longitude DECIMAL(11, 8) NOT NULL,
    to_latitude DECIMAL(10, 8) NOT NULL,
    to_longitude DECIMAL(11, 8) NOT NULL,
    depart_time DATETIME(6) NOT NULL,
    available_seat BIGINT NOT NULL,
    description TINYTEXT,
    delivery_fee DECIMAL(10, 2),
    status ENUM('CANCELLED', 'COMPLETED', 'CONFIRMED', 'IN_PROGRESS', 'PENDING') DEFAULT 'PENDING',
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX driver_id (driver_id),
    CONSTRAINT fk_transport_services_driver FOREIGN KEY (driver_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transport_packages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    transport_service_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    receipt_id BIGINT NOT NULL,
    from_latitude DECIMAL(10, 8) NOT NULL,
    from_longitude DECIMAL(11, 8) NOT NULL,
    to_latitude DECIMAL(10, 8) NOT NULL,
    to_longitude DECIMAL(11, 8) NOT NULL,
    package_weight DECIMAL(5, 2),
    package_description TINYTEXT,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX transport_service_id (transport_service_id),
    INDEX sender_id (sender_id),
    INDEX receipt_id (receipt_id),
    CONSTRAINT fk_transport_packages_service FOREIGN KEY (transport_service_id) REFERENCES transport_services (id),
    CONSTRAINT fk_transport_packages_sender FOREIGN KEY (sender_id) REFERENCES users (id),
    CONSTRAINT fk_transport_packages_receipt FOREIGN KEY (receipt_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transport_passengers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    transport_service_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    pickup_latitude DECIMAL(10, 8) NOT NULL,
    pickup_longitude DECIMAL(11, 8) NOT NULL,
    dropoff_latitude DECIMAL(10, 8) NOT NULL,
    dropoff_longitude DECIMAL(11, 8) NOT NULL,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX transport_service_id (transport_service_id),
    INDEX user_id (user_id),
    CONSTRAINT fk_transport_passengers_service FOREIGN KEY (transport_service_id) REFERENCES transport_services (id),
    CONSTRAINT fk_transport_passengers_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ratings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    transaction_type ENUM('RENTAL', 'TRANSPORT') NOT NULL,
    transaction_id BIGINT NOT NULL,
    rater_id BIGINT NOT NULL,
    rated_user_id BIGINT NOT NULL,
    rating_score INT,
    review_comment TINYTEXT,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX rater_id (rater_id),
    INDEX rated_user_id (rated_user_id),
    CONSTRAINT fk_ratings_rater FOREIGN KEY (rater_id) REFERENCES users (id),
    CONSTRAINT fk_ratings_rated_user FOREIGN KEY (rated_user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    notification_type ENUM('CHAT', 'PAYMENT', 'RENTAL_REQUEST', 'RENTAL_UPDATE', 'SYSTEM', 'TRANSPORT_REQUEST', 'TRANSPORT_UPDATE') NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TINYTEXT,
    reference_type ENUM('ITEM', 'RENTAL', 'TRANSACTION', 'TRANSPORT', 'USER'),
    reference_id BIGINT,
    is_read BIT DEFAULT 0,
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX user_id (user_id),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_fcm_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    fcm_token VARCHAR(255) NOT NULL,
    device_info VARCHAR(255),
    created_at DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX user_id (user_id),
    CONSTRAINT fk_user_fcm_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB;
