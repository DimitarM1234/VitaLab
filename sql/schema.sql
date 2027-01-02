CREATE DATABASE IF NOT EXISTS vitalab;
USE vitalab;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  password_salt VARCHAR(255) NOT NULL,
  role VARCHAR(30) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME NULL
);

CREATE TABLE patients (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NULL UNIQUE,
  full_name VARCHAR(120) NOT NULL,
  egn VARCHAR(10) NOT NULL UNIQUE,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  birth_date DATE NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE lab_tests (
  id INT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(20) NOT NULL UNIQUE,
  name VARCHAR(120) NOT NULL,
  category VARCHAR(30) NOT NULL,
  unit VARCHAR(30) NOT NULL,
  ref_min DECIMAL(10, 3) NULL,
  ref_max DECIMAL(10, 3) NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  fasting_required BOOLEAN NULL,
  fasting_hours INT NULL,
  specimen_type VARCHAR(120) NULL,
  incubation_days INT NULL,
  price DECIMAL(10, 2) NOT NULL
);

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_number VARCHAR(30) NOT NULL UNIQUE,
  patient_id INT NOT NULL,
  created_by_user_id INT NOT NULL,
  status VARCHAR(30) NOT NULL DEFAULT 'REGISTERED',
  created_at DATETIME NULL,
  FOREIGN KEY (patient_id) REFERENCES patients(id),
  FOREIGN KEY (created_by_user_id) REFERENCES users(id)
);

CREATE TABLE order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  lab_test_id INT NOT NULL,
  price_at_order DECIMAL(10, 2) NOT NULL,
  UNIQUE (order_id, lab_test_id),
  FOREIGN KEY (order_id) REFERENCES orders(id),
  FOREIGN KEY (lab_test_id) REFERENCES lab_tests(id)
);

CREATE TABLE lab_results (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_item_id INT NOT NULL UNIQUE,
  measured_value VARCHAR(50) NOT NULL,
  is_abnormal BOOLEAN NOT NULL DEFAULT FALSE,
  technician_notes VARCHAR(255) NULL,
  entered_by_user_id INT NOT NULL,
  entered_at DATETIME NULL,
  FOREIGN KEY (order_item_id) REFERENCES order_items(id),
  FOREIGN KEY (entered_by_user_id) REFERENCES users(id)
);
