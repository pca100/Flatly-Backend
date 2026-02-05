-- ==============================
-- CREACIÓN BASE DE DATOS
-- ==============================

CREATE DATABASE IF NOT EXISTS app_pisos_gastos
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE app_pisos_gastos;

-- ==============================
-- TABLAS
-- ==============================

-- 1) USERS
CREATE TABLE users (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  role ENUM('STUDENT','OWNER') NOT NULL,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  phone VARCHAR(20) NULL,
  avatar_url VARCHAR(255) NULL
) ENGINE=InnoDB;

-- 2) PROPERTIES
CREATE TABLE properties (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  owner_id BIGINT UNSIGNED NOT NULL,
  title VARCHAR(150) NOT NULL,
  description TEXT NULL,
  price_month DECIMAL(10,2) NOT NULL,
  city VARCHAR(80) NOT NULL,
  zone VARCHAR(120) NOT NULL,
  rooms TINYINT UNSIGNED NOT NULL,
  expenses_included BOOLEAN NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  latitude DECIMAL(10,8) NULL,
  longitude DECIMAL(11,8) NULL,
  address VARCHAR(255) NULL,
  is_available BOOLEAN NOT NULL DEFAULT true,
  bathrooms INT NOT NULL DEFAULT 1,
  square_meters INT NULL,
  is_furnished BOOLEAN NOT NULL DEFAULT false,
  CONSTRAINT fk_properties_owner
    FOREIGN KEY (owner_id) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_properties_city_zone_price ON properties (city, zone, price_month);
CREATE INDEX idx_properties_owner ON properties (owner_id);
CREATE INDEX idx_properties_location ON properties (latitude, longitude);

-- 3) TAGS
CREATE TABLE tags (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(60) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 4) PROPERTY_TAGS
CREATE TABLE property_tags (
  property_id BIGINT UNSIGNED NOT NULL,
  tag_id BIGINT UNSIGNED NOT NULL,
  PRIMARY KEY (property_id, tag_id),

  CONSTRAINT fk_property_tags_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE,

  CONSTRAINT fk_property_tags_tag
    FOREIGN KEY (tag_id) REFERENCES tags(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_property_tags_tag ON property_tags (tag_id);

-- 5) FAVORITES
CREATE TABLE favorites (
  user_id BIGINT UNSIGNED NOT NULL,
  property_id BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, property_id),

  CONSTRAINT fk_favorites_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE,

  CONSTRAINT fk_favorites_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_favorites_property ON favorites (property_id);


-- 5b) PROPERTY_IMAGES (fotos del piso)
CREATE TABLE property_images (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  property_id BIGINT UNSIGNED NOT NULL,
  url VARCHAR(255) NOT NULL,
  order_index INT NOT NULL DEFAULT 0,
  is_main BOOLEAN NOT NULL DEFAULT false,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT fk_property_images_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_property_images_property ON property_images (property_id);

-- 6) HOUSEHOLDS
CREATE TABLE households (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  created_by BIGINT UNSIGNED NOT NULL,
  property_id BIGINT UNSIGNED NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT fk_households_created_by
    FOREIGN KEY (created_by) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE,

  CONSTRAINT fk_households_property
    FOREIGN KEY (property_id) REFERENCES properties(id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_households_created_by ON households (created_by);
CREATE INDEX idx_households_property ON households (property_id);

-- 7) HOUSEHOLD_MEMBERS
CREATE TABLE household_members (
  household_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  joined_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (household_id, user_id),

  CONSTRAINT fk_household_members_household
    FOREIGN KEY (household_id) REFERENCES households(id)
    ON DELETE CASCADE ON UPDATE CASCADE,

  CONSTRAINT fk_household_members_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_household_members_user ON household_members (user_id);

-- 8) BILLS
CREATE TABLE bills (
  id BIGINT UNSIGNED PRIMARY KEY AUTO_INCREMENT,
  household_id BIGINT UNSIGNED NOT NULL,
  type ENUM('RENT','ELECTRICITY','WATER','INTERNET','OTHER') NOT NULL,
  amount_total DECIMAL(10,2) NOT NULL,
  period_year SMALLINT UNSIGNED NOT NULL,
  period_month TINYINT UNSIGNED NOT NULL,
  due_date DATE NULL,
  created_by BIGINT UNSIGNED NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

  status ENUM('pending','paid','overdue') NOT NULL DEFAULT 'pending',
  CONSTRAINT chk_bills_period_month CHECK (period_month BETWEEN 1 AND 12),

  CONSTRAINT fk_bills_household
    FOREIGN KEY (household_id) REFERENCES households(id)
    ON DELETE CASCADE ON UPDATE CASCADE,

  CONSTRAINT fk_bills_created_by
    FOREIGN KEY (created_by) REFERENCES users(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_bills_household_period ON bills (household_id, period_year, period_month);

-- 9) BILL_SPLITS
CREATE TABLE bill_splits (
  bill_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (bill_id, user_id),

  CONSTRAINT fk_bill_splits_bill
    FOREIGN KEY (bill_id) REFERENCES bills(id)
    ON DELETE CASCADE ON UPDATE CASCADE,

  CONSTRAINT fk_bill_splits_user
    FOREIGN KEY (user_id) REFERENCES users(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_bill_splits_user ON bill_splits (user_id);