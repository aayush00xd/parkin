CREATE TABLE pricing_rules (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  location_id BIGINT UNSIGNED NULL,
  vehicle_type VARCHAR(40) NOT NULL,
  billing_mode VARCHAR(20) NOT NULL DEFAULT 'HOURLY',
  hourly_rate DECIMAL(12,2) NOT NULL,
  daily_rate DECIMAL(12,2) NULL,
  grace_minutes INT UNSIGNED NOT NULL DEFAULT 15,
  max_daily_rate DECIMAL(12,2) NULL,
  tax_percent DECIMAL(5,2) NOT NULL DEFAULT 18.00,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  KEY idx_pricing_location_vehicle(location_id,vehicle_type,active),
  CONSTRAINT fk_pricing_location FOREIGN KEY(location_id) REFERENCES parking_locations(id)
) ENGINE=InnoDB;

CREATE TABLE payments (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  booking_id BIGINT UNSIGNED NULL,
  parking_session_id BIGINT UNSIGNED NULL,
  customer_id BIGINT UNSIGNED NOT NULL,
  gateway VARCHAR(40) NOT NULL,
  gateway_reference VARCHAR(100) NULL,
  idempotency_key VARCHAR(100) NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  currency VARCHAR(10) NOT NULL DEFAULT 'INR',
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  provider_payload JSON NULL,
  paid_at TIMESTAMP(6) NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  UNIQUE KEY uk_payment_idempotency(idempotency_key),
  KEY idx_payment_customer_created(customer_id,created_at),
  KEY idx_payment_session(parking_session_id),
  CONSTRAINT fk_payment_booking FOREIGN KEY(booking_id) REFERENCES bookings(id),
  CONSTRAINT fk_payment_session FOREIGN KEY(parking_session_id) REFERENCES parking_sessions(id),
  CONSTRAINT fk_payment_customer FOREIGN KEY(customer_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE refunds (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  payment_id BIGINT UNSIGNED NOT NULL,
  idempotency_key VARCHAR(100) NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  reason VARCHAR(500) NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  gateway_reference VARCHAR(100) NULL,
  processed_at TIMESTAMP(6) NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  UNIQUE KEY uk_refund_idempotency(idempotency_key),
  KEY idx_refund_payment(payment_id),
  CONSTRAINT fk_refund_payment FOREIGN KEY(payment_id) REFERENCES payments(id)
) ENGINE=InnoDB;

CREATE TABLE invoices (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  invoice_number VARCHAR(40) NOT NULL,
  payment_id BIGINT UNSIGNED NOT NULL,
  customer_id BIGINT UNSIGNED NOT NULL,
  subtotal DECIMAL(12,2) NOT NULL,
  tax_amount DECIMAL(12,2) NOT NULL,
  total_amount DECIMAL(12,2) NOT NULL,
  pdf_path VARCHAR(500) NULL,
  issued_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  UNIQUE KEY uk_invoice_number(invoice_number),
  UNIQUE KEY uk_invoice_payment(payment_id),
  CONSTRAINT fk_invoice_payment FOREIGN KEY(payment_id) REFERENCES payments(id),
  CONSTRAINT fk_invoice_customer FOREIGN KEY(customer_id) REFERENCES users(id)
) ENGINE=InnoDB;
