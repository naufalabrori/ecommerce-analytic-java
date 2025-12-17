-- Create Tables
CREATE TABLE IF NOT EXISTS products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGSERIAL PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id)
);

-- Create Indexes for Performance
CREATE INDEX idx_orders_date ON orders(order_date);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);

-- Insert Sample Products
INSERT INTO products (name, category, price, stock) VALUES
('Laptop Dell XPS 13', 'Electronics', 15000000, 50),
('iPhone 15 Pro', 'Electronics', 18000000, 30),
('Samsung Smart TV 55"', 'Electronics', 8000000, 25),
('MacBook Air M2', 'Electronics', 16000000, 40),
('Samsung Galaxy S24', 'Electronics', 12000000, 45),
('Sony Headphones WH-1000XM5', 'Electronics', 4500000, 60),
('iPad Pro 12.9"', 'Electronics', 14000000, 35),
('Nike Air Max', 'Fashion', 1500000, 100),
('Adidas Ultraboost', 'Fashion', 2000000, 80),
('Levi''s Jeans', 'Fashion', 800000, 150),
('Converse Chuck Taylor', 'Fashion', 900000, 120),
('Zara Jacket', 'Fashion', 1200000, 90),
('H&M T-Shirt', 'Fashion', 300000, 200),
('Uniqlo Hoodie', 'Fashion', 500000, 150),
('The Alchemist Book', 'Books', 150000, 300),
('Sapiens Book', 'Books', 180000, 250),
('Atomic Habits Book', 'Books', 200000, 220),
('Harry Potter Set', 'Books', 1500000, 80),
('Kitchen Mixer', 'Home', 2500000, 60),
('Vacuum Cleaner', 'Home', 3000000, 45);

-- Insert Sample Orders
INSERT INTO orders (customer_name, total_amount, status, order_date) VALUES
('John Doe', 15000000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '10 days'),
('Jane Smith', 18000000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '9 days'),
('Bob Johnson', 8000000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '8 days'),
('Alice Williams', 1500000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '7 days'),
('Charlie Brown', 2000000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '6 days'),
('Diana Prince', 4500000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '5 days'),
('Ethan Hunt', 16000000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '4 days'),
('Fiona Apple', 12000000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '3 days'),
('George Lucas', 800000, 'PROCESSING', CURRENT_TIMESTAMP - INTERVAL '2 days'),
('Hannah Montana', 900000, 'SHIPPED', CURRENT_TIMESTAMP - INTERVAL '1 day'),
('Ian Malcolm', 14000000, 'COMPLETED', CURRENT_TIMESTAMP),
('Julia Roberts', 300000, 'COMPLETED', CURRENT_TIMESTAMP),
('Kevin Hart', 500000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '5 days'),
('Laura Croft', 1500000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '8 days'),
('Michael Scott', 2500000, 'COMPLETED', CURRENT_TIMESTAMP - INTERVAL '6 days');

-- Insert Order Items
INSERT INTO order_items (order_id, product_id, quantity, price) VALUES
(1, 1, 1, 15000000),
(2, 2, 1, 18000000),
(3, 3, 1, 8000000),
(4, 8, 1, 1500000),
(5, 9, 1, 2000000),
(6, 6, 1, 4500000),
(7, 4, 1, 16000000),
(8, 5, 1, 12000000),
(9, 10, 1, 800000),
(10, 11, 1, 900000),
(11, 7, 1, 14000000),
(12, 13, 1, 300000),
(13, 14, 1, 500000),
(14, 18, 1, 1500000),
(15, 19, 1, 2500000);