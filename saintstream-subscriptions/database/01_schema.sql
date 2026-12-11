CREATE DATABASE IF NOT EXISTS saintstream_subs CHARACTER SET utf8mb4;
USE saintstream_subs;

DROP TABLE IF EXISTS plan_features;
DROP TABLE IF EXISTS subscription_history;
DROP TABLE IF EXISTS user_subscriptions;
DROP TABLE IF EXISTS pricing_plans;
DROP TABLE IF EXISTS users;

-- users və pricing_plans: əsas cədvəllər (FOREIGN KEY-lər bunlara bağlanır)
CREATE TABLE users (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE pricing_plans (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(50)   NOT NULL,
    description   VARCHAR(255)  NOT NULL,
    monthly_price DECIMAL(8,2)  NOT NULL,
    yearly_price  DECIMAL(8,2)  NOT NULL,
    is_popular    BOOLEAN       NOT NULL DEFAULT FALSE
);

CREATE TABLE user_subscriptions (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL UNIQUE,
    plan_id       INT NOT NULL,
    billing_cycle ENUM('monthly','yearly') NOT NULL,
    is_trial      BOOLEAN NOT NULL DEFAULT FALSE,
    status        ENUM('active','trial','expired','cancelled') NOT NULL DEFAULT 'active',
    started_at    DATETIME NOT NULL,
    expires_at    DATETIME NOT NULL,
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (plan_id) REFERENCES pricing_plans(id)
);

CREATE TABLE subscription_history (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    plan_id       INT NOT NULL,
    billing_cycle ENUM('monthly','yearly') NOT NULL,
    is_trial      BOOLEAN NOT NULL DEFAULT FALSE,
    status        ENUM('expired','cancelled') NOT NULL,
    started_at    DATETIME NOT NULL,
    expired_at    DATETIME NOT NULL,
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (plan_id) REFERENCES pricing_plans(id)
);

CREATE TABLE plan_features (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    plan_id       INT NOT NULL,
    feature_name  VARCHAR(100) NOT NULL,
    feature_value VARCHAR(255) NOT NULL,
    order_number  INT NOT NULL,
    FOREIGN KEY (plan_id) REFERENCES pricing_plans(id)
);
