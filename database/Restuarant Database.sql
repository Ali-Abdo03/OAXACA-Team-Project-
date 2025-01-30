CREATE TABLE MenuItem (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category ENUM('Sides', 'Mains', 'Drinks') NOT NULL,
    price DECIMAL(5,2) NOT NULL,
    description TEXT
);
INSERT INTO MenuItem (name, category, description, price) VALUES
-- Sides
('Chips and Salsa', 'Sides', 'Corn chips with house made mojo salsa verde, salsa roja and pico de gallo.', 5.95),
('Chips and Guac', 'Sides', 'Corn chips with guacamole and pico de gallo.', 7.95),
('Rice and Beans', 'Sides', 'House rice & black beans with piquillo peppers, feta and salsa verde.', 5.95),
('House Slaw', 'Sides', 'Red cabbage and chipotle mayonnaise.', 4.95),

-- Mains
('Tacos', 'Mains', '4 tacos served on a 5” soft shell corn tortillas with pico de gallo & salsa roja.', 11.95),
('Burrito', 'Mains', '15” flour tortilla with avocado salsa, lime crema, pico de gallo.', 12.25),
('Quesadilla', 'Mains', '15” flour tortilla with melted monterey jack cheese, avocado salsa, lime crema, pico de gallo.', 12.25),
('Nachos', 'Mains', 'Corn chips, house made cheese sauce, salsas, jalapenos, pickled red onions and pico de gallo.', 9.50),

-- Drinks
('Coca-Cola', 'Drinks', 'Classic Coca-Cola soft drink.', 2.00),
('Fanta', 'Drinks', 'Refreshing orange Fanta.', 2.00),
('Sprite', 'Drinks', 'Lemon-lime flavored soft drink.', 2.00),
('Lemonade', 'Drinks', 'Freshly squeezed lemonade.', 3.50);
USE restuarant;
SELECT * FROM MenuItem;

