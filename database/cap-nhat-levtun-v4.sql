-- Hoa nha LevTun v4: doi ten file anh san pham sang ban net hon (-v4)
-- Chay 1 lan trong phpMyAdmin, database flowershop. Khong xoa du lieu.
UPDATE products SET image = REPLACE(image, '-v2.jpg', '-v4.jpg'),
                    image_back = REPLACE(image_back, '-v2.jpg', '-v4.jpg');
UPDATE blog_posts SET image = REPLACE(image, '-v2.jpg', '-v4.jpg');
