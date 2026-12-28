CREATE DATABASE IF NOT EXISTS cleankicks CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cleankicks;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  no_hp VARCHAR(20),
  role ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE service_types (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama_paket VARCHAR(100) NOT NULL UNIQUE,
  deskripsi TEXT,
  harga DECIMAL(12,2) NOT NULL CHECK (harga > 0),
  estimasi_hari INT NOT NULL CHECK (estimasi_hari > 0),
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  service_type_id INT NOT NULL,
  merek_sepatu VARCHAR(100) NOT NULL,
  catatan TEXT,
  foto_awal_path VARCHAR(255) NOT NULL,
  status ENUM('PENDING','IN_PROGRESS','READY_PICKUP','COMPLETED') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
  CONSTRAINT fk_orders_service FOREIGN KEY (service_type_id) REFERENCES service_types(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE tracking_logs (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  catatan_progres TEXT NOT NULL,
  before_photo_path VARCHAR(255),
  after_photo_path VARCHAR(255),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_tracking_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT INTO service_types (nama_paket, deskripsi, harga, estimasi_hari) VALUES
 ('Fast Clean','Cuci bagian luar sepatu',35000,2),
 ('Deep Clean','Cuci menyeluruh luar dan dalam',60000,3),
 ('Unyellowing','Menghilangkan kuning pada sol',75000,4);