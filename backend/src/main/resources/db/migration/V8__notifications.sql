CREATE TABLE notifications (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id BIGINT UNSIGNED NULL,
  channel VARCHAR(20) NOT NULL,
  notification_type VARCHAR(60) NOT NULL,
  title VARCHAR(160) NOT NULL,
  message VARCHAR(1000) NOT NULL,
  payload JSON NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  read_at TIMESTAMP(6) NULL,
  sent_at TIMESTAMP(6) NULL,
  created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY(id),
  KEY idx_notification_user_created(user_id,created_at),
  KEY idx_notification_status(status),
  CONSTRAINT fk_notification_user FOREIGN KEY(user_id) REFERENCES users(id)
) ENGINE=InnoDB;
