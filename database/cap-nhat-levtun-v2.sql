-- Hoa nhà LevTun v2: cập nhật 24 sản phẩm (tên/mô tả/giá/ảnh chính/ảnh hover cùng mẫu)
-- Chạy 1 lần trong phpMyAdmin (database flowershop). Chỉ UPDATE, không xóa đơn hàng/dữ liệu.
USE flowershop;

UPDATE products SET id_category=1, image='thien-than-nho-v2.jpg', image_back='thien-than-nho-hover-v2.jpg', name='Thiên Thần Nhỏ – Bó hồng phấn cánh thiên thần', description='Bó hồng phấn xếp tròn điểm cánh thiên thần trắng và nơ lụa hồng, món quà sinh nhật ngọt ngào khó quên.', price=1425000, old_price=1500000 WHERE id=1;
UPDATE products SET id_category=2, image='nang-ha-huong-duong-v2.jpg', image_back='nang-ha-huong-duong-hover-v2.jpg', name='Nắng Hạ – Bó hướng dương', description='Bó hướng dương vàng rực gói giấy kraft, gửi lời cảm ơn và năng lượng tích cực.', price=475000, old_price=500000 WHERE id=2;
UPDATE products SET id_category=3, image='binh-dao-dong-do-v2.jpg', image_back='binh-dao-dong-do-hover-v2.jpg', name='Bình đào đông đỏ – Tết An Khang', description='Bình đào đông đỏ rực mix lan hồ điệp và lá bạc, trang trí Tết sang trọng, cầu may mắn đầu năm.', price=1900000, old_price=2000000 WHERE id=3;
UPDATE products SET id_category=1, image='may-xanh-blue-cotton-v2.jpg', image_back='may-xanh-blue-cotton-hover-v2.jpg', name='Mây Xanh – Bó hoa trắng xanh Blue Cotton Candy', description='Bó hoa trắng xanh pastel gói giấy xanh nhạt, nhẹ nhàng như mây cho sinh nhật và kỷ niệm.', price=665000, old_price=700000 WHERE id=4;
UPDATE products SET id_category=8, image='loi-tri-an-thay-co-v2.jpg', image_back='loi-tri-an-thay-co-hover-v2.jpg', name='Lời Tri Ân – Bó hoa mix tặng thầy cô', description='Bó hoa mix hồng trắng gói giấy nâu lịch sự, kèm thiệp thay lời cảm ơn thầy cô.', price=475000, old_price=500000 WHERE id=5;
UPDATE products SET id_category=7, image='gio-hoa-mau-cua-me-v2.jpg', image_back='gio-hoa-mau-cua-me-hover-v2.jpg', name='Giỏ hoa Màu Của Mẹ – Pink Harmony', description='Giỏ mây cẩm tú cầu và hồng phấn điểm calla, món quà dịu dàng dành tặng mẹ.', price=1140000, old_price=1200000 WHERE id=6;
UPDATE products SET id_category=4, image='bo-hong-phan-khong-lo-v2.jpg', image_back='bo-hong-phan-khong-lo-hover-v2.jpg', name='Bó hồng phấn khổng lồ – Pink Cloud', description='Bó hồng phấn cỡ lớn xếp tròn gói giấy hồng nude, lời yêu bề thế cho dịp đặc biệt.', price=2375000, old_price=2500000 WHERE id=7;
UPDATE products SET id_category=4, image='tulip-hong-pink-serenade-v2.jpg', image_back='tulip-hong-pink-serenade-hover-v2.jpg', name='Bó tulip hồng – Pink Serenade', description='Tulip hồng tươi gói giấy kraft, lời tỏ tình ngọt ngào khó quên.', price=570000, old_price=600000 WHERE id=8;
UPDATE products SET id_category=6, image='hoa-cuoi-nang-tho-v2.jpg', image_back='hoa-cuoi-nang-tho-hover-v2.jpg', name='Hoa cưới cầm tay Nàng Thơ – White Serenity', description='Hoa cưới cầm tay trắng xanh nhẹ nhàng, tôn váy cưới và vẻ đẹp cô dâu.', price=855000, old_price=900000 WHERE id=9;
UPDATE products SET id_category=3, image='gio-hoa-sac-mau-v2.jpg', image_back='gio-hoa-sac-mau-hover-v2.jpg', name='Giỏ hoa Sắc Màu – Grand Bloom', description='Giỏ hoa nhiều màu rực rỡ cắm mây, chúc mừng khai trương và sự kiện thêm nổi bật.', price=1425000, old_price=1500000 WHERE id=10;
UPDATE products SET id_category=5, image='hop-hoa-little-flower-v2.jpg', image_back='hop-hoa-little-flower-hover-v2.jpg', name='Little Flower – Hộp hoa quà tặng', description='Hộp hoa hồng phấn và cẩm chướng xinh xắn, món quà nhỏ gửi yêu thương lớn.', price=522500, old_price=550000 WHERE id=11;
UPDATE products SET id_category=7, image='bo-ly-hong-pink-blush-v2.jpg', image_back='bo-ly-hong-pink-blush-hover-v2.jpg', name='Bó ly hồng Pink Blush – Tặng mẹ và vợ', description='Ly hồng mix cẩm chướng gói giấy xanh đậm sang trọng, gửi yêu thương ngày Phụ nữ.', price=665000, old_price=700000 WHERE id=12;
UPDATE products SET id_category=8, image='mot-doa-tulip-tri-an-v2.jpg', image_back='mot-doa-tulip-tri-an-hover-v2.jpg', name='Một Đóa – Bó tulip tri ân', description='Bó tulip gói giấy tím nhạt thắt nơ hồng, thay lời cảm ơn trang nhã gửi thầy cô.', price=456000, old_price=480000 WHERE id=13;
UPDATE products SET id_category=4, image='may-trang-hoa-baby-v2.jpg', image_back='may-trang-hoa-baby-hover-v2.jpg', name='Mây Trắng – Bó hoa baby trắng', description='Bó hoa baby trắng bồng bềnh như mây, tinh khôi và nhẹ nhàng cho mọi dịp.', price=380000, old_price=400000 WHERE id=14;
UPDATE products SET id_category=2, image='cam-chuong-loi-chua-noi-v2.jpg', image_back='cam-chuong-loi-chua-noi-hover-v2.jpg', name='Lời Chưa Nói – Bó cẩm chướng hồng', description='Cẩm chướng hồng phấn gói giấy trắng dịu dàng, thay lời cảm ơn chưa kịp nói.', price=522500, old_price=550000 WHERE id=15;
UPDATE products SET id_category=3, image='ngoc-lan-ho-diep-v2.jpg', image_back='ngoc-lan-ho-diep-hover-v2.jpg', name='Ngọc Lan – Chậu lan hồ điệp trắng', description='Chậu lan hồ điệp trắng dáng cao sang trọng, hoa bền đẹp cho khai trương và tân gia.', price=1900000, old_price=2000000 WHERE id=16;
UPDATE products SET id_category=1, image='hong-do-crimson-kiss-v2.jpg', image_back='hong-do-crimson-kiss-hover-v2.jpg', name='Bó hồng đỏ giấy đen – Crimson Kiss', description='Hồng đỏ thắm gói giấy đen thắt nơ đỏ, cá tính và nồng cháy cho sinh nhật người thương.', price=855000, old_price=900000 WHERE id=17;
UPDATE products SET id_category=4, image='hong-vang-nang-mai-v2.jpg', image_back='hong-vang-nang-mai-hover-v2.jpg', name='Nắng Mai – Bó hồng vàng', description='Hồng vàng tươi gói giấy nâu, tiếp thêm năng lượng và niềm vui mỗi ngày.', price=522500, old_price=550000 WHERE id=18;
UPDATE products SET id_category=1, image='hong-tim-violet-whisper-v2.jpg', image_back='hong-tim-violet-whisper-hover-v2.jpg', name='Bó hồng tím – Violet Whisper', description='Hoa hồng tím trầm lãng mạn, tượng trưng tình yêu thủy chung.', price=570000, old_price=600000 WHERE id=19;
UPDATE products SET id_category=2, image='thuy-chung-ly-hong-v2.jpg', image_back='thuy-chung-ly-hong-hover-v2.jpg', name='Thủy Chung – Bó ly hồng giấy trắng', description='Ly hồng mix cẩm chướng gói giấy trắng hồng, lời cảm ơn chân thành và bền lâu.', price=665000, old_price=700000 WHERE id=20;
UPDATE products SET id_category=5, image='cay-thong-noel-v2.jpg', image_back='cay-thong-noel-hover-v2.jpg', name='Cây thông Noel – Merry Pine', description='Cây thông mini trang trí quả thông, cam khô và nơ nhung đỏ, quà Giáng sinh ấm áp.', price=760000, old_price=800000 WHERE id=21;
UPDATE products SET id_category=1, image='lang-mau-don-peony-v2.jpg', image_back='lang-mau-don-peony-hover-v2.jpg', name='Lẵng mẫu đơn hồng – Peony Elegance', description='Lẵng mẫu đơn hồng trắng cắm giỏ mây, biểu tượng phú quý và hạnh phúc.', price=1425000, old_price=1500000 WHERE id=22;
UPDATE products SET id_category=4, image='cuc-hoa-mi-trong-treo-v2.jpg', image_back='cuc-hoa-mi-trong-treo-hover-v2.jpg', name='Trong Trẻo – Bó cúc họa mi mix', description='Bó cúc họa mi và hoa đồng nội gói kraft, vẻ đẹp trong trẻo cho ngày thường dịu dàng.', price=427500, old_price=450000 WHERE id=23;
UPDATE products SET id_category=5, image='gio-hoa-autumn-bloom-v2.jpg', image_back='gio-hoa-autumn-bloom-hover-v2.jpg', name='Giỏ hoa mix tone cam – Autumn Bloom', description='Giỏ hoa hồng cam vàng ấm áp, món quà chúc mừng và cảm ơn đầy nắng.', price=950000, old_price=1000000 WHERE id=24;

UPDATE product_variants SET price=950000, old_price=1000000 WHERE id_product=1 AND name='Nhỏ';
UPDATE product_variants SET price=1425000, old_price=1500000 WHERE id_product=1 AND name='Vừa';
UPDATE product_variants SET price=1900000, old_price=2000000 WHERE id_product=1 AND name='Lớn';
UPDATE product_variants SET price=1425000, old_price=1500000 WHERE id_product=3 AND name='Nhỏ';
UPDATE product_variants SET price=1900000, old_price=2000000 WHERE id_product=3 AND name='Vừa';
UPDATE product_variants SET price=2375000, old_price=2500000 WHERE id_product=3 AND name='Lớn';
UPDATE product_variants SET price=1425000, old_price=1500000 WHERE id_product=7 AND name='Nhỏ';
UPDATE product_variants SET price=2375000, old_price=2500000 WHERE id_product=7 AND name='Vừa';
UPDATE product_variants SET price=2850000, old_price=3000000 WHERE id_product=7 AND name='Lớn';
UPDATE product_variants SET price=665000, old_price=700000 WHERE id_product=9 AND name='Nhỏ';
UPDATE product_variants SET price=855000, old_price=900000 WHERE id_product=9 AND name='Vừa';
UPDATE product_variants SET price=1140000, old_price=1200000 WHERE id_product=9 AND name='Lớn';
UPDATE product_variants SET price=332500, old_price=350000 WHERE id_product=11 AND name='Nhỏ';
UPDATE product_variants SET price=522500, old_price=550000 WHERE id_product=11 AND name='Vừa';
UPDATE product_variants SET price=760000, old_price=800000 WHERE id_product=11 AND name='Lớn';
UPDATE product_variants SET price=1425000, old_price=1500000 WHERE id_product=16 AND name='Nhỏ';
UPDATE product_variants SET price=1900000, old_price=2000000 WHERE id_product=16 AND name='Vừa';
UPDATE product_variants SET price=2375000, old_price=2500000 WHERE id_product=16 AND name='Lớn';

UPDATE blog_posts SET image='thuy-chung-ly-hong-v2.jpg' WHERE slug='cach-cham-soc-hoa-tuoi-lau-hon';
UPDATE blog_posts SET image='thien-than-nho-v2.jpg' WHERE image='rose-pastel-sinh-nhat.jpg';
UPDATE blog_posts SET image='gio-hoa-mau-cua-me-v2.jpg' WHERE image='hoa-20-10-tang-me.jpg';
UPDATE blog_posts SET image='hoa-cuoi-nang-tho-v2.jpg' WHERE image='hoa-cuoi-cam-tay.jpg';
