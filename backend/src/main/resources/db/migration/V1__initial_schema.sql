CREATE TABLE organizations (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(160) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6), deleted_at TIMESTAMP(6) NULL,
  PRIMARY KEY (id), UNIQUE KEY uk_organizations_name (name)
) ENGINE=InnoDB;

CREATE TABLE users (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  organization_id BIGINT UNSIGNED NULL,
  email VARCHAR(254) NOT NULL, password_hash VARCHAR(255) NOT NULL,
  full_name VARCHAR(160) NOT NULL, phone VARCHAR(32), account_status VARCHAR(20) NOT NULL DEFAULT 'PENDING_VERIFICATION',
  email_verified BOOLEAN NOT NULL DEFAULT FALSE, failed_login_attempts SMALLINT UNSIGNED NOT NULL DEFAULT 0, locked_until TIMESTAMP(6) NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6), deleted_at TIMESTAMP(6) NULL,
  PRIMARY KEY (id), UNIQUE KEY uk_users_email (email), KEY idx_users_organization (organization_id),
  CONSTRAINT fk_users_organization FOREIGN KEY (organization_id) REFERENCES organizations(id)
) ENGINE=InnoDB;

CREATE TABLE roles (id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, name VARCHAR(40) NOT NULL, description VARCHAR(255), PRIMARY KEY(id), UNIQUE KEY uk_roles_name(name)) ENGINE=InnoDB;
CREATE TABLE permissions (id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, name VARCHAR(100) NOT NULL, PRIMARY KEY(id), UNIQUE KEY uk_permissions_name(name)) ENGINE=InnoDB;
CREATE TABLE user_roles (user_id BIGINT UNSIGNED NOT NULL, role_id BIGINT UNSIGNED NOT NULL, PRIMARY KEY(user_id, role_id), CONSTRAINT fk_user_roles_user FOREIGN KEY(user_id) REFERENCES users(id), CONSTRAINT fk_user_roles_role FOREIGN KEY(role_id) REFERENCES roles(id)) ENGINE=InnoDB;
CREATE TABLE role_permissions (role_id BIGINT UNSIGNED NOT NULL, permission_id BIGINT UNSIGNED NOT NULL, PRIMARY KEY(role_id, permission_id), CONSTRAINT fk_role_permissions_role FOREIGN KEY(role_id) REFERENCES roles(id), CONSTRAINT fk_role_permissions_permission FOREIGN KEY(permission_id) REFERENCES permissions(id)) ENGINE=InnoDB;

CREATE TABLE parking_locations (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, organization_id BIGINT UNSIGNED NOT NULL, name VARCHAR(160) NOT NULL,
  address VARCHAR(255) NOT NULL, city VARCHAR(100) NOT NULL, state VARCHAR(100) NOT NULL, pin_code VARCHAR(20) NOT NULL,
  latitude DECIMAL(10,7), longitude DECIMAL(10,7), description TEXT, opening_time TIME, closing_time TIME,
  contact_phone VARCHAR(32), contact_email VARCHAR(254), parking_type VARCHAR(40) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', total_capacity INT UNSIGNED NOT NULL DEFAULT 0,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6), deleted_at TIMESTAMP(6) NULL,
  PRIMARY KEY(id), KEY idx_locations_city_status (city,status), KEY idx_locations_org (organization_id),
  CONSTRAINT fk_locations_org FOREIGN KEY(organization_id) REFERENCES organizations(id)
) ENGINE=InnoDB;

CREATE TABLE parking_floors (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, location_id BIGINT UNSIGNED NOT NULL, floor_number INT NOT NULL, name VARCHAR(80), status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id), UNIQUE KEY uk_floor_location_number(location_id,floor_number), CONSTRAINT fk_floors_location FOREIGN KEY(location_id) REFERENCES parking_locations(id)
) ENGINE=InnoDB;
CREATE TABLE parking_zones (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, floor_id BIGINT UNSIGNED NOT NULL, code VARCHAR(40) NOT NULL, name VARCHAR(80), status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id), UNIQUE KEY uk_zone_floor_code(floor_id,code), CONSTRAINT fk_zones_floor FOREIGN KEY(floor_id) REFERENCES parking_floors(id)
) ENGINE=InnoDB;
CREATE TABLE parking_slots (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, zone_id BIGINT UNSIGNED NOT NULL, slot_number VARCHAR(40) NOT NULL, slot_type VARCHAR(40) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE', pricing_category VARCHAR(40) NOT NULL DEFAULT 'STANDARD', version BIGINT UNSIGNED NOT NULL DEFAULT 0,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6), deleted_at TIMESTAMP(6) NULL,
  PRIMARY KEY(id), UNIQUE KEY uk_slot_zone_number(zone_id,slot_number), KEY idx_slots_status_type(status,slot_type), CONSTRAINT fk_slots_zone FOREIGN KEY(zone_id) REFERENCES parking_zones(id)
) ENGINE=InnoDB;

CREATE TABLE vehicles (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT, owner_id BIGINT UNSIGNED NOT NULL, registration_number VARCHAR(32) NOT NULL, vehicle_type VARCHAR(40) NOT NULL,
  model VARCHAR(100), color VARCHAR(50), status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6), deleted_at TIMESTAMP(6) NULL,
  PRIMARY KEY(id), UNIQUE KEY uk_vehicles_registration(registration_number), KEY idx_vehicles_owner(owner_id), CONSTRAINT fk_vehicles_owner FOREIGN KEY(owner_id) REFERENCES users(id)
) ENGINE=InnoDB;

INSERT INTO roles(name,description) VALUES
 ('SUPER_ADMIN','Complete platform access'),('PARKING_ADMIN','Manage assigned parking locations'),('PARKING_OPERATOR','Operate parking entry and exit'),
 ('SECURITY_GUARD','Verify entries and exits'),('CUSTOMER','Customer account'),('SUPPORT_AGENT','Customer support access');
