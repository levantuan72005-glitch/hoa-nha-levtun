-- Hoa nha LevTun v5: sua anh bai viet bi thieu (No Image)
-- Chay 1 lan trong phpMyAdmin, database flowershop.
UPDATE blog_posts SET image = 'hong-do-crimson-kiss-v4.jpg'
WHERE image = 'hong-do-20-bong.jpg' OR image IS NULL OR image = '';
