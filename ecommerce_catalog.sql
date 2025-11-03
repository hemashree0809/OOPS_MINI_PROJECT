-- Create database
CREATE DATABASE IF NOT EXISTS ecommerce_catalog;
USE ecommerce_catalog;

-- Create table for products
CREATE TABLE IF NOT EXISTS products (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(100),
    price DOUBLE,
    description TEXT,
    image_path VARCHAR(255)
);

-- (Optional) Insert some sample products so your UI isn't empty
INSERT INTO products (id, name, category, price, description, image_path) VALUES
(1, 'Smartphone', 'Electronics', 19999.99, 'Latest 5G smartphone with AMOLED display', 'images/smartphone.jpg'),
(2, 'Sneakers', 'Footwear', 2499.00, 'Comfortable running sneakers for men and women', 'images/sneakers.jpg'),
(3, 'T-Shirt', 'Clothing', 699.00, 'Cotton round neck t-shirt', 'images/tshirt.jpg'),
(4, 'Book: Java Programming', 'Books', 499.00, 'Learn Java from scratch', 'images/book.jpg');
USE ecommerce_catalog;

SELECT * FROM products;

