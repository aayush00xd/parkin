ALTER TABLE organizations ADD COLUMN code VARCHAR(40) NULL AFTER name;
UPDATE organizations SET code = CONCAT('ORG-', LPAD(id, 6, '0')) WHERE code IS NULL;
ALTER TABLE organizations MODIFY code VARCHAR(40) NOT NULL;
ALTER TABLE organizations ADD UNIQUE KEY uk_organizations_code (code);

ALTER TABLE parking_locations
  ADD COLUMN supported_vehicle_types JSON NULL AFTER parking_type,
  ADD COLUMN facilities JSON NULL AFTER supported_vehicle_types,
  ADD COLUMN timezone VARCHAR(64) NOT NULL DEFAULT 'Asia/Kolkata' AFTER facilities,
  ADD COLUMN version BIGINT UNSIGNED NOT NULL DEFAULT 0 AFTER timezone,
  ADD COLUMN available_capacity INT UNSIGNED NOT NULL DEFAULT 0 AFTER total_capacity;

ALTER TABLE parking_floors ADD COLUMN version BIGINT UNSIGNED NOT NULL DEFAULT 0 AFTER status;
ALTER TABLE parking_zones ADD COLUMN version BIGINT UNSIGNED NOT NULL DEFAULT 0 AFTER status;

CREATE TABLE location_assignments (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  location_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  assignment_role VARCHAR(40) NOT NULL,
  assigned_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  revoked_at TIMESTAMP(6) NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_location_user_role (location_id, user_id, assignment_role),
  KEY idx_assignment_user (user_id),
  CONSTRAINT fk_assignment_location FOREIGN KEY (location_id) REFERENCES parking_locations(id),
  CONSTRAINT fk_assignment_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE INDEX idx_locations_available_capacity ON parking_locations(status, available_capacity)
  USING BTREE;
