CREATE DATABASE IF NOT EXISTS db_gogo_family;
USE db_gogo_family;

CREATE TABLE IF NOT EXISTS pesanan (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pelanggan VARCHAR(100) NOT NULL,
    menu VARCHAR(100) NOT NULL,
    jumlah INT NOT NULL,
    total INT NOT NULL,
    status VARCHAR(25) NOT NULL DEFAULT 'Diproses'
);
