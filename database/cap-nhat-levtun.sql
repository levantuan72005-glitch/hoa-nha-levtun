-- Hoa nhà LevTun: cập nhật tên/giá/mô tả sản phẩm, biến thể và thương hiệu blog.
-- Chạy 1 lần trong phpMyAdmin (tab SQL hoặc Import). Không xóa đơn hàng/dữ liệu hiện có.
USE flowershop;

UPDATE products SET name='Bó hoa Candy Kiss – Tone hồng', description='Bó hồng và cẩm chướng tone hồng gói giấy hồng, nơ lụa ngọt ngào cho sinh nhật người thương.', price=522500, old_price=550000 WHERE id=1;
UPDATE products SET name='Nắng Hạ – Bó hướng dương', description='Bó hướng dương vàng rực gói giấy kraft, gửi lời cảm ơn và năng lượng tích cực.', price=475000, old_price=500000 WHERE id=2;
UPDATE products SET name='Lẵng hoa khai trương Hồng Phát – Crimson Bloom', description='Lẵng hoa hồng mẫu đơn tông hồng cam nổi bật, chúc khai trương hồng phát, làm ăn thuận lợi.', price=1900000, old_price=2000000 WHERE id=3;
UPDATE products SET name='Giỏ mây cẩm tú cầu xanh – Hydrangea Whisper', description='Cẩm tú cầu xanh tím bồng bềnh cắm giỏ mây, món quà sinh nhật mộng mơ và sang trọng.', price=743070, old_price=799000 WHERE id=4;
UPDATE products SET name='Một Đóa – Bó tulip tri ân', description='Bó tulip gói giấy tím nhạt, thay lời cảm ơn trang nhã gửi thầy cô.', price=456000, old_price=480000 WHERE id=5;
UPDATE products SET name='Màu Của Mẹ – Bó cẩm chướng hồng', description='Cẩm chướng hồng phấn gói giấy trắng dịu dàng, dành tặng mẹ lời yêu thương.', price=570000, old_price=600000 WHERE id=6;
UPDATE products SET name='Bó hoa 99 bông hồng đỏ – Crimson Elegance', description='99 bông hồng đỏ thắm xếp tròn sang trọng, lời yêu nồng cháy cho dịp đặc biệt.', price=2375000, old_price=2500000 WHERE id=7;
UPDATE products SET name='Bình hoa ly mix cẩm tú cầu – Harmony Bloom', description='Ly và cẩm tú cầu trắng hồng cắm bình thanh lịch, hương thơm nhẹ cho không gian sống.', price=665000, old_price=700000 WHERE id=8;
UPDATE products SET name='Hoa cưới cầm tay Nàng Thơ – White Serenity', description='Hoa cưới cầm tay trắng xanh nhẹ nhàng, tôn váy cưới và vẻ đẹp cô dâu.', price=855000, old_price=900000 WHERE id=9;
UPDATE products SET name='Kệ hoa chúc mừng – Grand Bloom', description='Kệ hoa tông cam đỏ trang trọng, phù hợp khai trương, khánh thành và sự kiện lớn.', price=2375000, old_price=2500000 WHERE id=10;
UPDATE products SET name='Little Flower – Hộp hoa quà tặng', description='Bó hoa nhỏ gói giấy hồng kèm nơ dài, món quà xinh xắn cho ngày đặc biệt.', price=332500, old_price=350000 WHERE id=11;
UPDATE products SET name='Bó hoa mix Pink Blush – Tặng mẹ và vợ', description='Bó hoa nhiều màu pastel gói giấy hồng, gửi yêu thương ngày Phụ nữ Việt Nam.', price=522500, old_price=550000 WHERE id=12;
UPDATE products SET name='Lời Tri Ân – Bó hoa thầy cô', description='Bó hoa tươi nhiều màu gói kraft lịch sự, kèm thiệp tri ân thầy cô 20/11.', price=475000, old_price=500000 WHERE id=13;
UPDATE products SET name='Mây Trắng – Bó hoa trắng hồng', description='Hoa trắng hồng điểm lá xanh bồng bềnh như mây, nhẹ nhàng và tinh khôi.', price=380000, old_price=400000 WHERE id=14;
UPDATE products SET name='Lời Chưa Nói – Giỏ cẩm chướng', description='Giỏ cẩm chướng hồng và hồng trắng, thay lời cảm ơn chưa kịp nói.', price=760000, old_price=800000 WHERE id=15;
UPDATE products SET name='Ngọc Lan – Chậu lan hồ điệp', description='Chậu lan hồ điệp trắng sang trọng, hoa bền đẹp cho khai trương và tân gia.', price=1425000, old_price=1500000 WHERE id=16;
UPDATE products SET name='Bó hồng đào mix – Peach Glow', description='Hồng đào gói giấy nâu ấm áp, mang niềm vui sinh nhật đến người nhận.', price=475000, old_price=500000 WHERE id=17;
UPDATE products SET name='Nắng Mai – Bó tulip vàng', description='Tulip vàng tươi như nắng sớm, tiếp thêm năng lượng và niềm vui.', price=522500, old_price=550000 WHERE id=18;
UPDATE products SET name='Bó hồng tím – Violet Whisper', description='Hoa hồng tím trầm lãng mạn, tượng trưng tình yêu thủy chung.', price=570000, old_price=600000 WHERE id=19;
UPDATE products SET name='Thủy Chung – Bó hồng phấn', description='Hồng phấn cánh dày gói giấy xanh, lời cảm ơn chân thành và bền lâu.', price=427500, old_price=450000 WHERE id=20;
UPDATE products SET name='Bó lan trắng – Elegance in Bloom', description='Lan và hồng trắng tinh khôi, quà tặng trang nhã cho sự kiện và đối tác.', price=1140000, old_price=1200000 WHERE id=21;
UPDATE products SET name='Bó tulip hồng – Pink Serenade', description='Tulip hồng tươi gói giấy kraft, lời tỏ tình ngọt ngào khó quên.', price=665000, old_price=700000 WHERE id=22;
UPDATE products SET name='Trong Trẻo – Bó hoa trắng hồng', description='Bó hoa trắng hồng điểm baby, vẻ đẹp trong trẻo cho ngày thường dịu dàng.', price=450000, old_price=475000 WHERE id=23;
UPDATE products SET name='Bó hoa mẫu đơn – Peony Elegance', description='Mẫu đơn hồng cánh dày gói giấy trắng, biểu tượng phú quý và hạnh phúc.', price=1140000, old_price=1200000 WHERE id=24;

UPDATE product_variants SET price=380000, old_price=400000 WHERE id_product=1 AND name='Nhỏ';
UPDATE product_variants SET price=522500, old_price=550000 WHERE id_product=1 AND name='Vừa';
UPDATE product_variants SET price=760000, old_price=800000 WHERE id_product=1 AND name='Lớn';
UPDATE product_variants SET price=1425000, old_price=1500000 WHERE id_product=3 AND name='Nhỏ';
UPDATE product_variants SET price=1900000, old_price=2000000 WHERE id_product=3 AND name='Vừa';
UPDATE product_variants SET price=2375000, old_price=2500000 WHERE id_product=3 AND name='Lớn';
UPDATE product_variants SET price=1140000, old_price=1200000 WHERE id_product=7 AND name='Nhỏ';
UPDATE product_variants SET price=2375000, old_price=2500000 WHERE id_product=7 AND name='Vừa';
UPDATE product_variants SET price=2850000, old_price=3000000 WHERE id_product=7 AND name='Lớn';
UPDATE product_variants SET price=665000, old_price=700000 WHERE id_product=9 AND name='Nhỏ';
UPDATE product_variants SET price=855000, old_price=900000 WHERE id_product=9 AND name='Vừa';
UPDATE product_variants SET price=1140000, old_price=1200000 WHERE id_product=9 AND name='Lớn';
UPDATE product_variants SET price=237500, old_price=250000 WHERE id_product=11 AND name='Nhỏ';
UPDATE product_variants SET price=332500, old_price=350000 WHERE id_product=11 AND name='Vừa';
UPDATE product_variants SET price=522500, old_price=550000 WHERE id_product=11 AND name='Lớn';
UPDATE product_variants SET price=1045000, old_price=1100000 WHERE id_product=16 AND name='Nhỏ';
UPDATE product_variants SET price=1425000, old_price=1500000 WHERE id_product=16 AND name='Vừa';
UPDATE product_variants SET price=1900000, old_price=2000000 WHERE id_product=16 AND name='Lớn';

UPDATE blog_posts SET author='Hoa nhà LevTun' WHERE author='Hoa Xinh';
UPDATE blog_comments SET content=REPLACE(content,'Hoa Xinh','Hoa nhà LevTun') WHERE content LIKE '%Hoa Xinh%';
-- Ảnh độ phân giải cao đổi đuôi .png -> .jpg (giữ nguyên tên gốc)
UPDATE products SET image=REPLACE(image,'.png','.jpg'), image_back=REPLACE(image_back,'.png','.jpg');
UPDATE blog_posts SET image=REPLACE(image,'.png','.jpg');
UPDATE sliders SET image=REPLACE(image,'.png','.jpg');
