-- ===================================================
-- BÀI TẬP DATA STRUCTURE: QUẢN LÝ SẢN PHẨM & GIỎ HÀNG
-- ===================================================

-- Tạo database
CREATE DATABASE IF NOT EXISTS product_management;
USE product_management;

-- Xóa bảng nếu đã tồn tại
DROP TABLE IF EXISTS products;

-- Tạo bảng products
CREATE TABLE products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    description TEXT,
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Dữ liệu mẫu
INSERT INTO products (name, price, description) VALUES
('Laptop Dell XPS 13', 25000000, 'Laptop cao cấp, màn hình 13 inch, chip Intel Core i7'),
('iPhone 15 Pro', 29000000, 'Smartphone Apple thế hệ mới nhất, chip A17 Pro'),
('Samsung Galaxy S24', 22000000, 'Flagship Android 2024, màn hình Dynamic AMOLED'),
('AirPods Pro 2', 6000000, 'Tai nghe không dây chống ồn chủ động'),
('MacBook Pro M3', 45000000, 'Laptop Apple chip M3 mạnh mẽ, 16GB RAM'),
('iPad Air', 15000000, 'Máy tính bảng Apple, chip M1, màn hình 10.9 inch'),
('Apple Watch Series 9', 9000000, 'Đồng hồ thông minh Apple, theo dõi sức khỏe'),
('Sony WH-1000XM5', 8000000, 'Tai nghe chống ồn cao cấp Sony'),
('Samsung Galaxy Tab S9', 18000000, 'Máy tính bảng Android cao cấp'),
('Microsoft Surface Pro 9', 28000000, 'Laptop 2-in-1, màn hình cảm ứng 13 inch');

-- Kiểm tra dữ liệu
SELECT * FROM products;

-- ===================================================
-- HƯỚNG DẪN SỬ DỤNG:
-- 1. Mở MySQL Workbench hoặc Command Line
-- 2. Chạy toàn bộ script này
-- 3. Kiểm tra kết quả bằng SELECT
-- ===================================================

