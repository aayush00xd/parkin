ALTER TABLE vehicles
  ADD COLUMN registration_country VARCHAR(32) NULL AFTER registration_number,
  ADD COLUMN nickname VARCHAR(80) NULL AFTER registration_country,
  ADD COLUMN is_primary BOOLEAN NOT NULL DEFAULT FALSE AFTER nickname,
  ADD COLUMN version BIGINT UNSIGNED NOT NULL DEFAULT 0 AFTER status;

CREATE INDEX idx_vehicles_owner_status ON vehicles(owner_id, status);
CREATE INDEX idx_vehicles_registration_status ON vehicles(registration_number, status);
