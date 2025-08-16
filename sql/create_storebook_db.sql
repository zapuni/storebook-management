-- CREATE DATABASE IF NOT EXISTS storebook;
-- USE storebook;

-- Xóa bảng nếu đã tồn tại (để tái tạo)
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS books;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    dob DATE NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    note VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_phone (phone)
);

CREATE TABLE accounts (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    username VARCHAR(60) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_username (username),
    INDEX idx_customer_id (customer_id)
);

CREATE TABLE addresses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    house_no VARCHAR(60) NOT NULL,
    street VARCHAR(120) NOT NULL,
    commune VARCHAR(120) NOT NULL,
    district VARCHAR(120) NOT NULL,
    province VARCHAR(120) NOT NULL,
    is_default TINYINT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_addresses_account
        FOREIGN KEY (account_id) REFERENCES accounts(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_account_id (account_id),
    INDEX idx_is_default (is_default)
);

CREATE TABLE books (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(255) NOT NULL,
    category VARCHAR(120) NOT NULL,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    stock_quantity INT NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category (category),
    INDEX idx_price (price)
);

CREATE TABLE orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    address_id INT NOT NULL,
    order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    note VARCHAR(255) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_orders_address
        FOREIGN KEY (address_id) REFERENCES addresses(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_customer_id (customer_id),
    INDEX idx_order_date (order_date),
    INDEX idx_status (status)
);

CREATE TABLE order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    book_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    subtotal DECIMAL(12,2) NOT NULL CHECK (subtotal >= 0),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_order_items_book
        FOREIGN KEY (book_id) REFERENCES books(id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    INDEX idx_order_id (order_id),
    INDEX idx_book_id (book_id),
    UNIQUE KEY unique_order_book (order_id, book_id)
);

-- Dữ liệu mẫu (không cần chỉ định id vì AUTO_INCREMENT)
INSERT INTO customers (full_name, email, phone) VALUES
('Nguyễn Văn An', 'an.nguyen@email.com', '0901234567'),
('Trần Thị Bình', 'binh.tran@email.com', '0902345678'),
('Lê Văn Cường', 'cuong.le@email.com', '0903456789');

INSERT INTO books (title, author, category, price, stock_quantity) VALUES
('Java Programming', 'John Doe', 'Programming', 29.99, 100),
('Spring Boot Guide', 'Jane Smith', 'Programming', 39.99, 75),
('Database Design', 'Bob Johnson', 'Database', 34.99, 50),
('Web Development', 'Alice Brown', 'Web', 24.99, 80),
('Python for Beginners', 'Charlie Wilson', 'Programming', 19.99, 120);

INSERT INTO books (title, author, category, price, stock_quantity) VALUES
('Data Structures in C++', 'David Miller', 'Programming', 45.50, 60),
('Algorithms Unleashed', 'Emily Davis', 'Programming', 49.99, 55),
('Machine Learning Basics', 'Frank White', 'AI', 55.00, 45),
('Artificial Intelligence', 'Grace Taylor', 'AI', 60.00, 40),
('Computer Networks', 'Harry Moore', 'Networking', 40.00, 70),
('Operating Systems', 'Ivy Lee', 'Systems', 35.00, 65),
('Cloud Computing', 'Jack Clark', 'Cloud', 52.00, 50),
('Cybersecurity Essentials', 'Kelly Roberts', 'Security', 48.00, 60),
('Digital Marketing', 'Liam Evans', 'Marketing', 28.50, 90),
('Financial Accounting', 'Mia Wilson', 'Finance', 39.00, 75),
('Human Psychology', 'Noah Thompson', 'Psychology', 33.00, 85),
('The Art of Public Speaking', 'Olivia Davis', 'Self-help', 22.50, 110),
('Effective Communication', 'Paul Walker', 'Self-help', 25.00, 105),
('World History', 'Quinn King', 'History', 31.00, 95),
('Introduction to Biology', 'Rachel Green', 'Science', 27.00, 80),
('Physics for Dummies', 'Sam Wright', 'Science', 29.00, 70),
('Chemistry 101', 'Tina Hall', 'Science', 26.50, 65),
('Photography Masterclass', 'Victor Adams', 'Art', 38.00, 50),
('Drawing and Painting', 'Wendy Scott', 'Art', 36.00, 55),
('Cooking for Beginners', 'Xavier Young', 'Cooking', 21.00, 120);


-- -- Trigger để tự động tính subtotal trong order_items
-- DELIMITER //
-- CREATE TRIGGER tr_order_items_subtotal
--     BEFORE INSERT ON order_items
--     FOR EACH ROW
-- BEGIN
--     SET NEW.subtotal = NEW.quantity * NEW.unit_price;
-- END//

-- CREATE TRIGGER tr_order_items_subtotal_update
--     BEFORE UPDATE ON order_items
--     FOR EACH ROW
-- BEGIN
--     SET NEW.subtotal = NEW.quantity * NEW.unit_price;
-- END//
-- DELIMITER ;
