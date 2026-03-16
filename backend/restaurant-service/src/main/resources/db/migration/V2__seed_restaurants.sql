-- Insert sample restaurants
INSERT INTO restaurants (id, name, description, cuisine, image_url, active, created_at) VALUES
('a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d', 'Pizza Paradise', 'Authentic Italian pizzas with fresh ingredients', 'Italian', 'https://via.placeholder.com/300x200?text=Pizza+Paradise', true, NOW()),
('b2c3d4e5-f6a7-5b6c-9d0e-1f2a3b4c5d6e', 'Burger Bliss', 'Juicy gourmet burgers and crispy fries', 'American', 'https://via.placeholder.com/300x200?text=Burger+Bliss', true, NOW()),
('c3d4e5f6-a7b8-6c7d-0e1f-2a3b4c5d6e7f', 'Sushi Supreme', 'Fresh sushi and Japanese delicacies', 'Japanese', 'https://via.placeholder.com/300x200?text=Sushi+Supreme', true, NOW());

-- Insert menu items for Pizza Paradise
INSERT INTO menu_items (id, restaurant_id, name, description, price, image_url, available) VALUES
('d4e5f6a7-b8c9-7d8e-1f2a-3b4c5d6e7f8a', 'a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d', 'Margherita Pizza', 'Classic pizza with tomato, mozzarella, and basil', 12.99, 'https://via.placeholder.com/200?text=Margherita', true),
('e5f6a7b8-c9d0-8e9f-2a3b-4c5d6e7f8a9b', 'a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d', 'Pepperoni Pizza', 'Loaded with pepperoni and cheese', 14.99, 'https://via.placeholder.com/200?text=Pepperoni', true),
('f6a7b8c9-d0e1-9f0a-3b4c-5d6e7f8a9b0c', 'a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d', 'Veggie Delight Pizza', 'Fresh vegetables and herbs', 13.99, 'https://via.placeholder.com/200?text=Veggie', true),
('a7b8c9d0-e1f2-0a1b-4c5d-6e7f8a9b0c1d', 'a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d', 'Garlic Bread', 'Crispy garlic bread with herbs', 5.99, 'https://via.placeholder.com/200?text=Garlic+Bread', true);

-- Insert menu items for Burger Bliss
INSERT INTO menu_items (id, restaurant_id, name, description, price, image_url, available) VALUES
('b8c9d0e1-f2a3-1b2c-5d6e-7f8a9b0c1d2e', 'b2c3d4e5-f6a7-5b6c-9d0e-1f2a3b4c5d6e', 'Classic Cheeseburger', 'Beef patty with cheddar cheese', 10.99, 'https://via.placeholder.com/200?text=Cheeseburger', true),
('c9d0e1f2-a3b4-2c3d-6e7f-8a9b0c1d2e3f', 'b2c3d4e5-f6a7-5b6c-9d0e-1f2a3b4c5d6e', 'Bacon Burger', 'Burger with crispy bacon and BBQ sauce', 12.99, 'https://via.placeholder.com/200?text=Bacon+Burger', true),
('d0e1f2a3-b4c5-3d4e-7f8a-9b0c1d2e3f4a', 'b2c3d4e5-f6a7-5b6c-9d0e-1f2a3b4c5d6e', 'Veggie Burger', 'Plant-based patty with avocado', 11.99, 'https://via.placeholder.com/200?text=Veggie+Burger', true),
('e1f2a3b4-c5d6-4e5f-8a9b-0c1d2e3f4a5b', 'b2c3d4e5-f6a7-5b6c-9d0e-1f2a3b4c5d6e', 'French Fries', 'Crispy golden fries', 4.99, 'https://via.placeholder.com/200?text=Fries', true);

-- Insert menu items for Sushi Supreme
INSERT INTO menu_items (id, restaurant_id, name, description, price, image_url, available) VALUES
('f2a3b4c5-d6e7-5f6a-9b0c-1d2e3f4a5b6c', 'c3d4e5f6-a7b8-6c7d-0e1f-2a3b4c5d6e7f', 'California Roll', 'Crab, avocado, and cucumber', 8.99, 'https://via.placeholder.com/200?text=California+Roll', true),
('a3b4c5d6-e7f8-6a7b-0c1d-2e3f4a5b6c7d', 'c3d4e5f6-a7b8-6c7d-0e1f-2a3b4c5d6e7f', 'Salmon Nigiri', 'Fresh salmon over rice (2 pieces)', 6.99, 'https://via.placeholder.com/200?text=Salmon+Nigiri', true),
('b4c5d6e7-f8a9-7b8c-1d2e-3f4a5b6c7d8e', 'c3d4e5f6-a7b8-6c7d-0e1f-2a3b4c5d6e7f', 'Spicy Tuna Roll', 'Tuna with spicy mayo', 9.99, 'https://via.placeholder.com/200?text=Spicy+Tuna', true),
('c5d6e7f8-a9b0-8c9d-2e3f-4a5b6c7d8e9f', 'c3d4e5f6-a7b8-6c7d-0e1f-2a3b4c5d6e7f', 'Edamame', 'Steamed soybeans with sea salt', 4.99, 'https://via.placeholder.com/200?text=Edamame', true);
