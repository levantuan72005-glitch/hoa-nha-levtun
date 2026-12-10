-- Hoa nha LevTun v6: them 12 san pham moi (id 25-36), tong 36 san pham
-- Chay 1 lan trong phpMyAdmin, database flowershop. Chay lai khong loi, khong xoa du lieu.
INSERT INTO products(id, id_category, image, image_back, sku, name, description, price, old_price, quantity, status) VALUES
 (25, 4, 'sen-hong-thanh-khiet-v6.jpg', 'sen-hong-thanh-khiet-hover-v6.jpg', 'HX-025', 'Sen Hồng Thanh Khiết – Lotus Serenity', 'Bình sen hồng và nụ sen cắm gốm xanh, vẻ đẹp thanh khiết trang nhã cho không gian sống.', 665000, 700000, 8, 1),
 (26, 6, 'hong-trang-tinh-khoi-v6.jpg', 'hong-trang-tinh-khoi-hover-v6.jpg', 'HX-026', 'Hồng Trắng Tinh Khôi – White Promise', 'Bó hồng trắng tinh khôi điểm lá xanh, lời hứa trong trẻo cho ngày cưới và kỷ niệm.', 760000, 800000, 10, 1),
 (27, 8, 'ly-vang-nang-mai-v6.jpg', 'ly-vang-nang-mai-hover-v6.jpg', 'HX-027', 'Ly Vàng Nắng Mai – Golden Lily', 'Bình ly vàng rực rỡ cắm gốm hoa văn, gửi lời tri ân ấm áp tới thầy cô.', 570000, 600000, 12, 1),
 (28, 1, 'cam-tu-cau-tim-v6.jpg', 'cam-tu-cau-tim-hover-v6.jpg', 'HX-028', 'Cẩm Tú Cầu Tím – Violet Dream', 'Bó cẩm tú cầu tím xanh bồng bềnh, món quà sinh nhật mộng mơ và khác biệt.', 522500, 550000, 12, 1),
 (29, 5, 'baby-sac-mau-v6.jpg', 'baby-sac-mau-hover-v6.jpg', 'HX-029', 'Baby Sắc Màu – Rainbow Breath', 'Bó hoa baby nhuộm sắc màu pastel nhẹ nhàng, món quà nhỏ xinh gửi yêu thương.', 427500, 450000, 18, 1),
 (30, 6, 'tulip-trang-hong-v6.jpg', 'tulip-trang-hong-hover-v6.jpg', 'HX-030', 'Tulip Trắng Hồng – Blush Tulip', 'Bó tulip trắng hồng phấn xếp tròn, dịu dàng cho cô dâu và những dịp lãng mạn.', 665000, 700000, 10, 1),
 (31, 7, 'mau-don-trang-v6.jpg', 'mau-don-trang-hover-v6.jpg', 'HX-031', 'Mẫu Đơn Trắng – Ivory Peony', 'Mẫu đơn trắng kem cánh mềm nhiều lớp, sang trọng dành tặng người phụ nữ trân quý.', 855000, 900000, 7, 1),
 (32, 7, 'lan-tim-quy-phai-v6.jpg', 'lan-tim-quy-phai-hover-v6.jpg', 'HX-032', 'Lan Tím Quý Phái – Royal Orchid', 'Bó lan tím đốm mix hồng phấn quý phái, món quà đẳng cấp cho phái đẹp.', 950000, 1000000, 6, 1),
 (33, 2, 'dong-tien-ruc-ro-v6.jpg', 'dong-tien-ruc-ro-hover-v6.jpg', 'HX-033', 'Đồng Tiền Rực Rỡ – Gerbera Joy', 'Bó đồng tiền nhiều màu tươi tắn, thay lời cảm ơn vui vẻ và đầy năng lượng.', 475000, 500000, 15, 1),
 (34, 8, 'thach-thao-tim-v6.jpg', 'thach-thao-tim-hover-v6.jpg', 'HX-034', 'Thạch Thảo Tím – Aster Whisper', 'Thạch thảo tím nhỏ xinh bền bỉ, biểu tượng lòng biết ơn gửi tới thầy cô.', 427500, 450000, 16, 1),
 (35, 2, 'gio-huong-duong-v6.jpg', 'gio-huong-duong-hover-v6.jpg', 'HX-035', 'Giỏ Hướng Dương – Sunshine Basket', 'Giỏ mây hướng dương mix hồng cam rực nắng, lời cảm ơn ấm áp và chân thành.', 760000, 800000, 9, 1),
 (36, 3, 'lang-khai-truong-v6.jpg', 'lang-khai-truong-hover-v6.jpg', 'HX-036', 'Giỏ Hoa Chúc Mừng – Blessing Basket', 'Giỏ mây hoa mix chúc mừng khai trương, tân gia và sự kiện thêm may mắn.', 1140000, 1200000, 6, 1)
ON DUPLICATE KEY UPDATE id_category=VALUES(id_category), image=VALUES(image),
 image_back=VALUES(image_back), sku=VALUES(sku), name=VALUES(name),
 description=VALUES(description), price=VALUES(price), old_price=VALUES(old_price),
 quantity=VALUES(quantity), status=VALUES(status);

INSERT INTO product_variants(id_product, name, sku, price, old_price, quantity, status) VALUES
 (25, 'Nhỏ', 'HX-025-N', 499000, 525000, 10, 1),
 (25, 'Vừa', 'HX-025-V', 665000, 700000, 8, 1),
 (25, 'Lớn', 'HX-025-L', 931000, 980000, 5, 1),
 (32, 'Nhỏ', 'HX-032-N', 712500, 750000, 10, 1),
 (32, 'Vừa', 'HX-032-V', 950000, 1000000, 8, 1),
 (32, 'Lớn', 'HX-032-L', 1330000, 1400000, 5, 1),
 (36, 'Nhỏ', 'HX-036-N', 855000, 900000, 10, 1),
 (36, 'Vừa', 'HX-036-V', 1140000, 1200000, 8, 1),
 (36, 'Lớn', 'HX-036-L', 1596000, 1680000, 5, 1)
ON DUPLICATE KEY UPDATE id_product=VALUES(id_product), name=VALUES(name),
 price=VALUES(price), old_price=VALUES(old_price), quantity=VALUES(quantity), status=VALUES(status);
