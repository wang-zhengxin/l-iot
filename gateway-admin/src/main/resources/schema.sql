CREATE TABLE IF NOT EXISTS products (
  product_key VARCHAR(64) PRIMARY KEY,
  product_name VARCHAR(128) NOT NULL,
  status VARCHAR(32) NOT NULL
);

CREATE TABLE IF NOT EXISTS devices (
  product_key VARCHAR(64) NOT NULL,
  device_id VARCHAR(64) NOT NULL,
  device_secret VARCHAR(128) NOT NULL,
  enabled BOOLEAN NOT NULL,
  status VARCHAR(32) NOT NULL,
  PRIMARY KEY (product_key, device_id)
);

CREATE TABLE IF NOT EXISTS commands (
  command_id VARCHAR(64) PRIMARY KEY,
  trace_id VARCHAR(64) NOT NULL,
  product_key VARCHAR(64) NOT NULL,
  device_id VARCHAR(64) NOT NULL,
  command_name VARCHAR(128) NOT NULL,
  status VARCHAR(32) NOT NULL,
  failure_reason VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS traces (
  trace_id VARCHAR(64) PRIMARY KEY,
  message_id VARCHAR(64) NOT NULL,
  product_key VARCHAR(64) NOT NULL,
  device_id VARCHAR(64) NOT NULL,
  event_type VARCHAR(32) NOT NULL,
  event_code VARCHAR(64) NOT NULL
);

CREATE TABLE IF NOT EXISTS rules (
  rule_id VARCHAR(64) PRIMARY KEY,
  product_key VARCHAR(64) NOT NULL,
  rule_type VARCHAR(32) NOT NULL,
  match_value VARCHAR(64) NOT NULL,
  enabled BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS alerts (
  alert_id VARCHAR(64) PRIMARY KEY,
  rule_id VARCHAR(64) NOT NULL,
  product_key VARCHAR(64) NOT NULL,
  device_id VARCHAR(64) NOT NULL,
  alert_code VARCHAR(64) NOT NULL,
  status VARCHAR(32) NOT NULL,
  message VARCHAR(255) NOT NULL
);
