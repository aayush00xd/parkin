CREATE TABLE membership_plans (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(160) NOT NULL,
  description VARCHAR(1000),
  plan_type VARCHAR(40) NOT NULL,
  duration_days INT UNSIGNED NOT NULL,
  price DECIMAL(12,2) NOT NULL,
  discount_percent DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  UNIQUE KEY uk_membership_plan_name(name)
) ENGINE=InnoDB;

CREATE TABLE subscriptions (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  customer_id BIGINT UNSIGNED NOT NULL,
  plan_id BIGINT UNSIGNED NOT NULL,
  location_id BIGINT UNSIGNED NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  starts_at TIMESTAMP(6) NOT NULL,
  expires_at TIMESTAMP(6) NOT NULL,
  cancelled_at TIMESTAMP(6) NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  KEY idx_subscription_customer_status(customer_id,status),
  KEY idx_subscription_expiry(status,expires_at),
  CONSTRAINT fk_subscription_customer FOREIGN KEY(customer_id) REFERENCES users(id),
  CONSTRAINT fk_subscription_plan FOREIGN KEY(plan_id) REFERENCES membership_plans(id),
  CONSTRAINT fk_subscription_location FOREIGN KEY(location_id) REFERENCES parking_locations(id)
) ENGINE=InnoDB;

CREATE TABLE support_tickets (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  ticket_number VARCHAR(32) NOT NULL,
  customer_id BIGINT UNSIGNED NOT NULL,
  assigned_agent_id BIGINT UNSIGNED NULL,
  category VARCHAR(40) NOT NULL,
  priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
  subject VARCHAR(160) NOT NULL,
  description TEXT NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
  resolution TEXT NULL,
  rating TINYINT UNSIGNED NULL,
  feedback VARCHAR(1000) NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  UNIQUE KEY uk_support_ticket_number(ticket_number),
  KEY idx_support_status_priority(status,priority),
  KEY idx_support_customer_created(customer_id,created_at),
  CONSTRAINT fk_ticket_customer FOREIGN KEY(customer_id) REFERENCES users(id),
  CONSTRAINT fk_ticket_agent FOREIGN KEY(assigned_agent_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE parking_reviews (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  location_id BIGINT UNSIGNED NOT NULL,
  customer_id BIGINT UNSIGNED NOT NULL,
  rating TINYINT UNSIGNED NOT NULL,
  title VARCHAR(160),
  comment TEXT,
  status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  UNIQUE KEY uk_review_location_customer(location_id,customer_id),
  KEY idx_review_location_status(location_id,status),
  CONSTRAINT fk_review_location FOREIGN KEY(location_id) REFERENCES parking_locations(id),
  CONSTRAINT fk_review_customer FOREIGN KEY(customer_id) REFERENCES users(id)
) ENGINE=InnoDB;
