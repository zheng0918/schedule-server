CREATE TABLE app_user (
  id BIGSERIAL PRIMARY KEY,
  openid VARCHAR(64) UNIQUE NOT NULL,
  unionid VARCHAR(64),
  nickname VARCHAR(64),
  avatar_url VARCHAR(512),
  phone VARCHAR(20),
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE campus (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES app_user(id),
  name VARCHAR(64) NOT NULL,
  address VARCHAR(256),
  remark VARCHAR(256),
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  CONSTRAINT uk_campus_user_name UNIQUE (user_id, name)
);
CREATE INDEX idx_campus_user ON campus(user_id);

CREATE TABLE klass (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES app_user(id),
  campus_id BIGINT NOT NULL REFERENCES campus(id),
  name VARCHAR(64) NOT NULL,
  fee_mode VARCHAR(16) NOT NULL CHECK (fee_mode IN ('PER_SESSION','PER_HOUR')),
  fee_amount DECIMAL(10,2) NOT NULL CHECK (fee_amount >= 0),
  color_tag VARCHAR(16),
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  CONSTRAINT uk_klass_user_name UNIQUE (user_id, name)
);
CREATE INDEX idx_klass_user ON klass(user_id);

CREATE TABLE schedule (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES app_user(id),
  klass_id BIGINT NOT NULL REFERENCES klass(id),
  course_date DATE NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  note VARCHAR(256),
  source VARCHAR(16) NOT NULL DEFAULT 'MANUAL' CHECK (source IN ('MANUAL','AI')),
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  CONSTRAINT chk_time_order CHECK (end_time > start_time)
);
CREATE INDEX idx_schedule_user_date ON schedule(user_id, course_date);

CREATE TABLE notify_subscription (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES app_user(id),
  template_id VARCHAR(128) NOT NULL,
  quota INT NOT NULL DEFAULT 0,
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
  CONSTRAINT uk_notify_user_template UNIQUE (user_id, template_id)
);
