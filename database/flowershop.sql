-- =====================================================================
--  CSDL cho dự án FlowerShop (MySQL 8 / MariaDB 10.4+)
--  Cách chạy: mở phpMyAdmin (hoặc MySQL Workbench) -> tab SQL -> dán toàn bộ file này -> Go
-- =====================================================================
CREATE DATABASE IF NOT EXISTS flowershop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE flowershop;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS chat_messages;
DROP TABLE IF EXISTS addresses;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS product_variants;
DROP TABLE IF EXISTS blog_comments;
DROP TABLE IF EXISTS blog_posts;
DROP TABLE IF EXISTS contact_messages;
DROP TABLE IF EXISTS newsletter_subscribers;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS sliders;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS shippers;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    email     VARCHAR(100) NOT NULL UNIQUE,
    phone     VARCHAR(15)  NOT NULL UNIQUE,
    password  VARCHAR(100) NOT NULL,              -- mật khẩu lưu dạng văn bản thuần (không băm)
    role      VARCHAR(10)  NOT NULL DEFAULT 'user', -- 'user' hoặc 'admin'
    status    TINYINT      NOT NULL DEFAULT 1      -- 1 = hoạt động, 0 = bị khóa
) ENGINE=InnoDB;

CREATE TABLE categories (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE products (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    id_category  INT           NOT NULL,
    sku          VARCHAR(50)   NULL UNIQUE,        -- mã sản phẩm, ví dụ HX-001
    image        VARCHAR(255)  NOT NULL,          -- tên file trong web/assets/images
    image_back   VARCHAR(255)  NULL,              -- ảnh mặt sau / ảnh thứ hai khi rê chuột
    name         VARCHAR(200)  NOT NULL,
    description  TEXT          NULL,              -- mô tả sản phẩm (hiển thị ở trang chi tiết)
    price        DECIMAL(12,0) NOT NULL,
    old_price    DECIMAL(12,0) NULL,              -- giá gốc (NULL = không giảm giá)
    quantity     INT           NOT NULL DEFAULT 0,
    status       TINYINT(1)    NOT NULL DEFAULT 1, -- 1 = đang bán, 0 = ẩn
    FOREIGN KEY (id_category) REFERENCES categories(id)
) ENGINE=InnoDB;

CREATE TABLE sliders (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(200) NOT NULL,
    image      VARCHAR(255) NOT NULL,             -- tên file trong web/assets/banners
    link       VARCHAR(255) NULL,
    sort_order INT          NOT NULL DEFAULT 0,
    status     TINYINT      NOT NULL DEFAULT 1    -- 1 = đang hiển thị, 0 = ẩn
) ENGINE=InnoDB;

CREATE TABLE product_variants (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    id_product INT           NOT NULL,
    name       VARCHAR(100)  NOT NULL,            -- ví dụ: Nhỏ / Vừa / Lớn
    sku        VARCHAR(50)   NOT NULL UNIQUE,
    price      DECIMAL(12,0) NOT NULL,
    old_price  DECIMAL(12,0) NULL,
    quantity   INT           NOT NULL DEFAULT 0,
    status     TINYINT       NOT NULL DEFAULT 1,
    FOREIGN KEY (id_product) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE addresses (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    id_user    INT          NOT NULL,
    receiver   VARCHAR(100) NOT NULL,
    phone      VARCHAR(15)  NOT NULL,
    address    VARCHAR(255) NOT NULL,
    province   VARCHAR(100) NOT NULL,
    is_default TINYINT      NOT NULL DEFAULT 0,
    FOREIGN KEY (id_user) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE suppliers (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(150) NOT NULL,
    phone   VARCHAR(15)  NULL,
    email   VARCHAR(100) NULL,
    address VARCHAR(255) NULL,
    status  TINYINT      NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE shippers (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(100) NOT NULL,
    phone  VARCHAR(15)  NOT NULL,
    area   VARCHAR(150) NULL,                     -- khu vực giao hàng
    status TINYINT      NOT NULL DEFAULT 1        -- 1 = đang nhận giao, 0 = nghỉ
) ENGINE=InnoDB;

CREATE TABLE orders (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    id_user        INT           NOT NULL,
    email          VARCHAR(100)  NULL,
    receiver       VARCHAR(100)  NOT NULL,
    phone          VARCHAR(15)   NOT NULL,
    address        VARCHAR(255)  NOT NULL,
    province       VARCHAR(100)  NULL,
    note           VARCHAR(255)  NULL,
    payment_method VARCHAR(20)   NOT NULL DEFAULT 'COD', -- 'QR' = thanh toán QR demo, 'COD' = trả khi nhận hàng
    payment_status VARCHAR(20)   NOT NULL DEFAULT 'unpaid', -- 'unpaid' = chưa thanh toán, 'paid' = đã thanh toán
    paid_at        TIMESTAMP     NULL,                      -- thời điểm ghi nhận đã thanh toán
    payment_token  VARCHAR(64)   NULL,                      -- mã bí mật riêng của đơn QR để điện thoại quét xác nhận
    shipping_fee   DECIMAL(12,0) NOT NULL DEFAULT 0,
    total          DECIMAL(14,0) NOT NULL,               -- đã gồm phí vận chuyển
    status         VARCHAR(20)   NOT NULL DEFAULT 'new',
    id_shipper     INT           NULL,
    created_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_user) REFERENCES users(id),
    FOREIGN KEY (id_shipper) REFERENCES shippers(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE order_items (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    id_order    INT           NOT NULL,
    id_product  INT           NOT NULL,
    id_variant  INT           NULL,
    name        VARCHAR(200)  NOT NULL,
    variant_name VARCHAR(100) NULL,
    sku         VARCHAR(50)   NULL,
    price       DECIMAL(12,0) NOT NULL,
    quantity    INT           NOT NULL,
    FOREIGN KEY (id_order)   REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (id_product) REFERENCES products(id),
    FOREIGN KEY (id_variant) REFERENCES product_variants(id) ON DELETE SET NULL
) ENGINE=InnoDB;


CREATE TABLE blog_posts (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    title      VARCHAR(200) NOT NULL,
    slug       VARCHAR(200) NOT NULL UNIQUE,
    summary    VARCHAR(500) NOT NULL,
    content    TEXT         NOT NULL,
    image      VARCHAR(255) NOT NULL,
    tags       VARCHAR(255) NULL,
    author     VARCHAR(100) NOT NULL DEFAULT 'Hoa nhà LevTun',
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE blog_comments (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    id_post    INT          NOT NULL,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(100) NOT NULL,
    content    TEXT         NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_post) REFERENCES blog_posts(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE contact_messages (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(100) NOT NULL,
    phone      VARCHAR(20)  NULL,
    content    TEXT         NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE newsletter_subscribers (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    email      VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Chat hỗ trợ trực tiếp giữa khách hàng đã đăng ký và admin.
-- customer_id = khách chủ cuộc trò chuyện; sender_id = người gửi (khách hoặc admin).
CREATE TABLE chat_messages (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT       NOT NULL,
    sender_id   INT       NOT NULL,
    message     TEXT      NOT NULL,
    is_read     TINYINT   NOT NULL DEFAULT 0,     -- 0 = chưa đọc, 1 = đã đọc
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chat_customer (customer_id, id),
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id)   REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------- dữ liệu mẫu
-- Tài khoản: admin@flowershop.vn / admin123   (quản trị, được thêm sản phẩm)
--            an@example.com      / 123456     (khách hàng)
INSERT INTO users(name, email, phone, password, role) VALUES
 ('Quản Trị Viên', 'admin@flowershop.vn', '0900000001', 'admin123', 'admin'),
 ('Nguyễn Văn An', 'an@example.com',      '0900000002', '123456',   'user');

INSERT INTO categories(id, name) VALUES
 (1, 'Hoa sinh nhật'), (2, 'Hoa cảm ơn'), (3, 'Hoa sự kiện'), (4, 'Hoa tươi'),
 (5, 'Quà tặng'), (6, 'Hoa cô dâu'), (7, 'Hoa ngày phụ nữ'), (8, 'Hoa ngày nhà giáo');

INSERT INTO products(id_category, image, name, description, price, old_price, quantity, status) VALUES
 (1, 'thien-than-nho-v4.jpg', 'Thiên Thần Nhỏ – Bó hồng phấn cánh thiên thần', 'Bó hồng phấn xếp tròn điểm cánh thiên thần trắng và nơ lụa hồng, món quà sinh nhật ngọt ngào khó quên.', 1425000, 1500000, 10, 1),
 (2, 'nang-ha-huong-duong-v4.jpg', 'Nắng Hạ – Bó hướng dương', 'Bó hướng dương vàng rực gói giấy kraft, gửi lời cảm ơn và năng lượng tích cực.', 475000, 500000, 15, 1),
 (3, 'binh-dao-dong-do-v4.jpg', 'Bình đào đông đỏ – Tết An Khang', 'Bình đào đông đỏ rực mix lan hồ điệp và lá bạc, trang trí Tết sang trọng, cầu may mắn đầu năm.', 1900000, 2000000, 5, 1),
 (1, 'may-xanh-blue-cotton-v4.jpg', 'Mây Xanh – Bó hoa trắng xanh Blue Cotton Candy', 'Bó hoa trắng xanh pastel gói giấy xanh nhạt, nhẹ nhàng như mây cho sinh nhật và kỷ niệm.', 665000, 700000, 12, 1),
 (8, 'loi-tri-an-thay-co-v4.jpg', 'Lời Tri Ân – Bó hoa mix tặng thầy cô', 'Bó hoa mix hồng trắng gói giấy nâu lịch sự, kèm thiệp thay lời cảm ơn thầy cô.', 475000, 500000, 20, 1),
 (7, 'gio-hoa-mau-cua-me-v4.jpg', 'Giỏ hoa Màu Của Mẹ – Pink Harmony', 'Giỏ mây cẩm tú cầu và hồng phấn điểm calla, món quà dịu dàng dành tặng mẹ.', 1140000, 1200000, 8, 1),
 (4, 'bo-hong-phan-khong-lo-v4.jpg', 'Bó hồng phấn khổng lồ – Pink Cloud', 'Bó hồng phấn cỡ lớn xếp tròn gói giấy hồng nude, lời yêu bề thế cho dịp đặc biệt.', 2375000, 2500000, 6, 1),
 (4, 'tulip-hong-pink-serenade-v4.jpg', 'Bó tulip hồng – Pink Serenade', 'Tulip hồng tươi gói giấy kraft, lời tỏ tình ngọt ngào khó quên.', 570000, 600000, 16, 1),
 (6, 'hoa-cuoi-nang-tho-v4.jpg', 'Hoa cưới cầm tay Nàng Thơ – White Serenity', 'Hoa cưới cầm tay trắng xanh nhẹ nhàng, tôn váy cưới và vẻ đẹp cô dâu.', 855000, 900000, 6, 1),
 (3, 'gio-hoa-sac-mau-v4.jpg', 'Giỏ hoa Sắc Màu – Grand Bloom', 'Giỏ hoa nhiều màu rực rỡ cắm mây, chúc mừng khai trương và sự kiện thêm nổi bật.', 1425000, 1500000, 7, 1),
 (5, 'hop-hoa-little-flower-v4.jpg', 'Little Flower – Hộp hoa quà tặng', 'Hộp hoa hồng phấn và cẩm chướng xinh xắn, món quà nhỏ gửi yêu thương lớn.', 522500, 550000, 14, 1),
 (7, 'bo-ly-hong-pink-blush-v4.jpg', 'Bó ly hồng Pink Blush – Tặng mẹ và vợ', 'Ly hồng mix cẩm chướng gói giấy xanh đậm sang trọng, gửi yêu thương ngày Phụ nữ.', 665000, 700000, 12, 1),
 (8, 'mot-doa-tulip-tri-an-v4.jpg', 'Một Đóa – Bó tulip tri ân', 'Bó tulip gói giấy tím nhạt thắt nơ hồng, thay lời cảm ơn trang nhã gửi thầy cô.', 456000, 480000, 18, 1),
 (4, 'may-trang-hoa-baby-v4.jpg', 'Mây Trắng – Bó hoa baby trắng', 'Bó hoa baby trắng bồng bềnh như mây, tinh khôi và nhẹ nhàng cho mọi dịp.', 380000, 400000, 20, 1),
 (2, 'cam-chuong-loi-chua-noi-v4.jpg', 'Lời Chưa Nói – Bó cẩm chướng hồng', 'Cẩm chướng hồng phấn gói giấy trắng dịu dàng, thay lời cảm ơn chưa kịp nói.', 522500, 550000, 12, 1),
 (3, 'ngoc-lan-ho-diep-v4.jpg', 'Ngọc Lan – Chậu lan hồ điệp trắng', 'Chậu lan hồ điệp trắng dáng cao sang trọng, hoa bền đẹp cho khai trương và tân gia.', 1900000, 2000000, 5, 1),
 (1, 'hong-do-crimson-kiss-v4.jpg', 'Bó hồng đỏ giấy đen – Crimson Kiss', 'Hồng đỏ thắm gói giấy đen thắt nơ đỏ, cá tính và nồng cháy cho sinh nhật người thương.', 855000, 900000, 15, 1),
 (4, 'hong-vang-nang-mai-v4.jpg', 'Nắng Mai – Bó hồng vàng', 'Hồng vàng tươi gói giấy nâu, tiếp thêm năng lượng và niềm vui mỗi ngày.', 522500, 550000, 15, 1),
 (1, 'hong-tim-violet-whisper-v4.jpg', 'Bó hồng tím – Violet Whisper', 'Hoa hồng tím trầm lãng mạn, tượng trưng tình yêu thủy chung.', 570000, 600000, 13, 1),
 (2, 'thuy-chung-ly-hong-v4.jpg', 'Thủy Chung – Bó ly hồng giấy trắng', 'Ly hồng mix cẩm chướng gói giấy trắng hồng, lời cảm ơn chân thành và bền lâu.', 665000, 700000, 12, 1),
 (5, 'cay-thong-noel-v4.jpg', 'Cây thông Noel – Merry Pine', 'Cây thông mini trang trí quả thông, cam khô và nơ nhung đỏ, quà Giáng sinh ấm áp.', 760000, 800000, 10, 1),
 (1, 'lang-mau-don-peony-v4.jpg', 'Lẵng mẫu đơn hồng – Peony Elegance', 'Lẵng mẫu đơn hồng trắng cắm giỏ mây, biểu tượng phú quý và hạnh phúc.', 1425000, 1500000, 7, 1),
 (4, 'cuc-hoa-mi-trong-treo-v4.jpg', 'Trong Trẻo – Bó cúc họa mi mix', 'Bó cúc họa mi và hoa đồng nội gói kraft, vẻ đẹp trong trẻo cho ngày thường dịu dàng.', 427500, 450000, 20, 1),
 (5, 'gio-hoa-autumn-bloom-v4.jpg', 'Giỏ hoa mix tone cam – Autumn Bloom', 'Giỏ hoa hồng cam vàng ấm áp, món quà chúc mừng và cảm ơn đầy nắng.', 950000, 1000000, 9, 1),
 (4, 'sen-hong-thanh-khiet-v6.jpg', 'Sen Hồng Thanh Khiết – Lotus Serenity', 'Bình sen hồng và nụ sen cắm gốm xanh, vẻ đẹp thanh khiết trang nhã cho không gian sống.', 665000, 700000, 8, 1),
 (6, 'hong-trang-tinh-khoi-v6.jpg', 'Hồng Trắng Tinh Khôi – White Promise', 'Bó hồng trắng tinh khôi điểm lá xanh, lời hứa trong trẻo cho ngày cưới và kỷ niệm.', 760000, 800000, 10, 1),
 (8, 'ly-vang-nang-mai-v6.jpg', 'Ly Vàng Nắng Mai – Golden Lily', 'Bình ly vàng rực rỡ cắm gốm hoa văn, gửi lời tri ân ấm áp tới thầy cô.', 570000, 600000, 12, 1),
 (1, 'cam-tu-cau-tim-v6.jpg', 'Cẩm Tú Cầu Tím – Violet Dream', 'Bó cẩm tú cầu tím xanh bồng bềnh, món quà sinh nhật mộng mơ và khác biệt.', 522500, 550000, 12, 1),
 (5, 'baby-sac-mau-v6.jpg', 'Baby Sắc Màu – Rainbow Breath', 'Bó hoa baby nhuộm sắc màu pastel nhẹ nhàng, món quà nhỏ xinh gửi yêu thương.', 427500, 450000, 18, 1),
 (6, 'tulip-trang-hong-v6.jpg', 'Tulip Trắng Hồng – Blush Tulip', 'Bó tulip trắng hồng phấn xếp tròn, dịu dàng cho cô dâu và những dịp lãng mạn.', 665000, 700000, 10, 1),
 (7, 'mau-don-trang-v6.jpg', 'Mẫu Đơn Trắng – Ivory Peony', 'Mẫu đơn trắng kem cánh mềm nhiều lớp, sang trọng dành tặng người phụ nữ trân quý.', 855000, 900000, 7, 1),
 (7, 'lan-tim-quy-phai-v6.jpg', 'Lan Tím Quý Phái – Royal Orchid', 'Bó lan tím đốm mix hồng phấn quý phái, món quà đẳng cấp cho phái đẹp.', 950000, 1000000, 6, 1),
 (2, 'dong-tien-ruc-ro-v6.jpg', 'Đồng Tiền Rực Rỡ – Gerbera Joy', 'Bó đồng tiền nhiều màu tươi tắn, thay lời cảm ơn vui vẻ và đầy năng lượng.', 475000, 500000, 15, 1),
 (8, 'thach-thao-tim-v6.jpg', 'Thạch Thảo Tím – Aster Whisper', 'Thạch thảo tím nhỏ xinh bền bỉ, biểu tượng lòng biết ơn gửi tới thầy cô.', 427500, 450000, 16, 1),
 (2, 'gio-huong-duong-v6.jpg', 'Giỏ Hướng Dương – Sunshine Basket', 'Giỏ mây hướng dương mix hồng cam rực nắng, lời cảm ơn ấm áp và chân thành.', 760000, 800000, 9, 1),
 (3, 'lang-khai-truong-v6.jpg', 'Giỏ Hoa Chúc Mừng – Blessing Basket', 'Giỏ mây hoa mix chúc mừng khai trương, tân gia và sự kiện thêm may mắn.', 1140000, 1200000, 6, 1);

INSERT INTO blog_posts(title, slug, summary, content, image, tags, author, created_at) VALUES
 ('Cách chăm sóc hoa tươi lâu hơn tại nhà', 'cach-cham-soc-hoa-tuoi-lau-hon',
  'Một vài thói quen nhỏ như thay nước, cắt gốc và tránh nắng gắt sẽ giúp bó hoa của bạn giữ vẻ tươi tắn lâu hơn.',
  'Khi nhận hoa, bạn nên tháo lớp giấy gói ngoài nếu cắm bình, cắt chéo gốc hoa khoảng 1–2 cm bằng kéo sắc và loại bỏ lá nằm dưới mặt nước. Việc này giúp hoa hút nước tốt hơn và hạn chế vi khuẩn làm đục nước.\n\nHãy thay nước mỗi ngày, rửa sạch bình và đặt hoa ở nơi thoáng mát, tránh ánh nắng trực tiếp, quạt thổi mạnh hoặc gần trái cây chín. Nếu trời nóng, bạn có thể cho thêm một viên đá nhỏ vào bình để nước mát hơn.\n\nVới hoa hồng, ly và tulip, việc cắt lại gốc sau 2–3 ngày sẽ giúp hoa hồi sức rõ rệt. Chăm sóc đúng cách, nhiều mẫu hoa tươi có thể giữ vẻ đẹp từ 5 đến 7 ngày.',
  'thuy-chung-ly-hong-v4.jpg', 'Chăm sóc hoa, Hoa tươi, Mẹo hay', 'Hoa nhà LevTun', '2026-12-01 09:00:00'),
 ('Ý nghĩa của những loài hoa được yêu thích', 'y-nghia-cua-nhung-loai-hoa',
  'Hoa hồng nói về tình yêu, hướng dương là niềm vui, cẩm chướng là lòng biết ơn. Hiểu ý nghĩa hoa sẽ giúp món quà thêm tinh tế.',
  'Mỗi loài hoa đều mang một thông điệp riêng. Hoa hồng đỏ tượng trưng cho tình yêu nồng cháy, hồng pastel nhẹ nhàng và lãng mạn, còn tulip đỏ là lời tỏ tình ngọt ngào.\n\nHướng dương hướng về ánh sáng nên thường được chọn để chúc mừng, động viên và gửi năng lượng tích cực. Cẩm chướng gắn với lòng biết ơn, rất hợp tặng mẹ và thầy cô. Cúc họa mi trắng lại mang vẻ trong trẻo, mộc mạc của những tình cảm chân thành.\n\nKhi chọn hoa, hãy nghĩ đến cảm xúc bạn muốn gửi gắm trước, sau đó mới chọn màu sắc và kiểu gói. Một bó hoa đúng ý nghĩa luôn khiến người nhận nhớ lâu hơn.',
  'hong-do-crimson-kiss-v4.jpg', 'Ý nghĩa hoa, Quà tặng, Hoa hồng', 'Hoa nhà LevTun', '2026-12-03 09:00:00'),
 ('Chọn hoa sinh nhật theo tính cách người nhận', 'chon-hoa-sinh-nhat-theo-tinh-cach',
  'Người dịu dàng hợp tông pastel, người năng động hợp hoa rực rỡ. Gợi ý chọn hoa sinh nhật đúng gu người nhận.',
  'Nếu người nhận yêu sự nhẹ nhàng, hãy chọn hồng pastel, cát tường tím hoặc cẩm tú cầu xanh tím. Những tông màu này tạo cảm giác mộng mơ, tinh tế và rất hợp chụp ảnh kỷ niệm.\n\nVới người năng động, hướng dương, đồng tiền hồng hoặc hoa tông vàng sẽ mang lại năng lượng vui tươi. Nếu tặng người yêu, tulip đỏ và hồng đỏ vẫn là lựa chọn kinh điển nhưng chưa bao giờ lỗi thời.\n\nĐừng quên kèm một tấm thiệp viết tay ngắn gọn. Đôi khi lời chúc chân thành mới là phần khiến bó hoa sinh nhật trở nên đặc biệt nhất.',
  'thien-than-nho-v4.jpg', 'Hoa sinh nhật, Chọn hoa, Quà tặng', 'Hoa nhà LevTun', '2026-12-05 09:00:00'),
 ('Hoa cưới cầm tay: chọn sao cho hợp váy và chủ đề tiệc', 'hoa-cuoi-cam-tay',
  'Hoa cầm tay cô dâu cần hài hòa với váy cưới, màu tiệc và vóc dáng. Một vài nguyên tắc đơn giản giúp bạn chọn đúng mẫu.',
  'Hoa cưới cầm tay là điểm nhấn nằm ngay trung tâm bức ảnh cưới, vì vậy màu hoa nên hài hòa với váy và chủ đề trang trí. Váy trắng cổ điển hợp hoa tông trắng hồng, trắng xanh hoặc điểm nhấn pastel nhẹ nhàng.\n\nNếu váy có nhiều chi tiết, bó hoa nên gọn và ít màu để không gây rối mắt. Ngược lại, váy tối giản có thể kết hợp bó hoa dáng tròn đầy đặn hoặc dáng rủ mềm mại để tạo điểm nhấn.\n\nHãy đặt hoa cưới trước ít nhất 3–5 ngày để cửa hàng chuẩn bị đúng loại hoa theo mùa. Vào ngày cưới, giữ hoa ở nơi mát và chỉ lấy ra khi chuẩn bị chụp ảnh hoặc làm lễ.',
  'hoa-cuoi-nang-tho-v4.jpg', 'Hoa cưới, Cô dâu, Tư vấn chọn hoa', 'Hoa nhà LevTun', '2026-12-07 09:00:00');

INSERT INTO blog_comments(id_post, name, email, content, created_at) VALUES
 (1, 'Minh Anh', 'minhanh@example.com', 'Mẹo cắt chéo gốc và thay nước mỗi ngày rất hiệu quả, bó ly nhà mình tươi hơn hẳn.', '2026-12-02 10:15:00'),
 (3, 'Thu Trang', 'thutrang@example.com', 'Gợi ý chọn hoa theo tính cách rất dễ áp dụng, cảm ơn Hoa nhà LevTun.', '2026-12-06 14:30:00');

-- ---------------------------------------------------------------- dữ liệu bổ sung
-- Mã SKU cho 36 sản phẩm: HX-001 ... HX-036 và ảnh hover (góc khác/cận cảnh của CÙNG mẫu hoa)
UPDATE products SET sku = CONCAT('HX-', LPAD(id, 3, '0'));
UPDATE products SET image_back = CASE id
    WHEN 1 THEN 'thien-than-nho-hover-v4.jpg'
    WHEN 2 THEN 'nang-ha-huong-duong-hover-v4.jpg'
    WHEN 3 THEN 'binh-dao-dong-do-hover-v4.jpg'
    WHEN 4 THEN 'may-xanh-blue-cotton-hover-v4.jpg'
    WHEN 5 THEN 'loi-tri-an-thay-co-hover-v4.jpg'
    WHEN 6 THEN 'gio-hoa-mau-cua-me-hover-v4.jpg'
    WHEN 7 THEN 'bo-hong-phan-khong-lo-hover-v4.jpg'
    WHEN 8 THEN 'tulip-hong-pink-serenade-hover-v4.jpg'
    WHEN 9 THEN 'hoa-cuoi-nang-tho-hover-v4.jpg'
    WHEN 10 THEN 'gio-hoa-sac-mau-hover-v4.jpg'
    WHEN 11 THEN 'hop-hoa-little-flower-hover-v4.jpg'
    WHEN 12 THEN 'bo-ly-hong-pink-blush-hover-v4.jpg'
    WHEN 13 THEN 'mot-doa-tulip-tri-an-hover-v4.jpg'
    WHEN 14 THEN 'may-trang-hoa-baby-hover-v4.jpg'
    WHEN 15 THEN 'cam-chuong-loi-chua-noi-hover-v4.jpg'
    WHEN 16 THEN 'ngoc-lan-ho-diep-hover-v4.jpg'
    WHEN 17 THEN 'hong-do-crimson-kiss-hover-v4.jpg'
    WHEN 18 THEN 'hong-vang-nang-mai-hover-v4.jpg'
    WHEN 19 THEN 'hong-tim-violet-whisper-hover-v4.jpg'
    WHEN 20 THEN 'thuy-chung-ly-hong-hover-v4.jpg'
    WHEN 21 THEN 'cay-thong-noel-hover-v4.jpg'
    WHEN 22 THEN 'lang-mau-don-peony-hover-v4.jpg'
    WHEN 23 THEN 'cuc-hoa-mi-trong-treo-hover-v4.jpg'
    WHEN 24 THEN 'gio-hoa-autumn-bloom-hover-v4.jpg'
    WHEN 25 THEN 'sen-hong-thanh-khiet-hover-v6.jpg'
    WHEN 26 THEN 'hong-trang-tinh-khoi-hover-v6.jpg'
    WHEN 27 THEN 'ly-vang-nang-mai-hover-v6.jpg'
    WHEN 28 THEN 'cam-tu-cau-tim-hover-v6.jpg'
    WHEN 29 THEN 'baby-sac-mau-hover-v6.jpg'
    WHEN 30 THEN 'tulip-trang-hong-hover-v6.jpg'
    WHEN 31 THEN 'mau-don-trang-hover-v6.jpg'
    WHEN 32 THEN 'lan-tim-quy-phai-hover-v6.jpg'
    WHEN 33 THEN 'dong-tien-ruc-ro-hover-v6.jpg'
    WHEN 34 THEN 'thach-thao-tim-hover-v6.jpg'
    WHEN 35 THEN 'gio-huong-duong-hover-v6.jpg'
    WHEN 36 THEN 'lang-khai-truong-hover-v6.jpg'
    ELSE image END;

-- Banner trang chủ (ảnh sẵn có trong web/assets/banners)
INSERT INTO sliders(title, image, link, sort_order, status) VALUES
 ('Hoa sinh nhật rực rỡ', 'slide1.jpg', 'products?category=1', 1, 1),
 ('Hoa sự kiện sang trọng', 'slide2.jpg', 'products?category=3', 2, 1),
 ('Ưu đãi hoa tươi mỗi ngày', 'wide1.jpg', 'products?sale=1', 3, 1);

-- Biến thể kích thước Nhỏ / Vừa / Lớn cho 6 sản phẩm (giá, tồn kho và SKU riêng)
INSERT INTO product_variants(id_product, name, sku, price, old_price, quantity, status) VALUES
 (1,  'Nhỏ',  'HX-001-N', 950000, 1000000,  15, 1),
 (1,  'Vừa',  'HX-001-V', 1425000, 1500000,  20, 1),
 (1,  'Lớn',  'HX-001-L', 1900000, 2000000,   8, 1),
 (3,  'Nhỏ',  'HX-003-N', 1425000, 1500000,   6, 1),
 (3,  'Vừa',  'HX-003-V', 1900000, 2000000,  5, 1),
 (3,  'Lớn',  'HX-003-L', 2375000, 2500000,  3, 1),
 (7,  'Nhỏ',  'HX-007-N', 1425000, 1500000,    18, 1),
 (7,  'Vừa',  'HX-007-V', 2375000, 2500000,    25, 1),
 (7,  'Lớn',  'HX-007-L', 2850000, 3000000,  10, 1),
 (9,  'Nhỏ',  'HX-009-N', 665000, 700000,   8, 1),
 (9,  'Vừa',  'HX-009-V', 855000, 900000,   6, 1),
 (9,  'Lớn',  'HX-009-L', 1140000, 1200000,  4, 1),
 (11, 'Nhỏ',  'HX-011-N', 332500, 350000,  16, 1),
 (11, 'Vừa',  'HX-011-V', 522500, 550000,  14, 1),
 (11, 'Lớn',  'HX-011-L', 760000, 800000,   7, 1),
 (16, 'Nhỏ',  'HX-016-N', 1425000, 1500000,   5, 1),
 (16, 'Vừa',  'HX-016-V', 1900000, 2000000,  7, 1),
 (16, 'Lớn',  'HX-016-L', 2375000, 2500000,  3, 1),
 (25, 'Nhỏ', 'HX-025-N', 499000, 525000, 10, 1),
 (25, 'Vừa', 'HX-025-V', 665000, 700000, 8, 1),
 (25, 'Lớn', 'HX-025-L', 931000, 980000, 5, 1),
 (32, 'Nhỏ', 'HX-032-N', 712500, 750000, 10, 1),
 (32, 'Vừa', 'HX-032-V', 950000, 1000000, 8, 1),
 (32, 'Lớn', 'HX-032-L', 1330000, 1400000, 5, 1),
 (36, 'Nhỏ', 'HX-036-N', 855000, 900000, 10, 1),
 (36, 'Vừa', 'HX-036-V', 1140000, 1200000, 8, 1),
 (36, 'Lớn', 'HX-036-L', 1596000, 1680000, 5, 1);

-- Nhà cung cấp hoa và shipper giao hoa mẫu
INSERT INTO suppliers(name, phone, email, address, status) VALUES
 ('Vườn hoa Đà Lạt Fresh', '0912345678', 'lienhe@dalatfresh.example.com', 'Đường Hoa Mai, TP. Đà Lạt, Lâm Đồng', 1),
 ('Chợ hoa Quảng An', '0923456789', 'banbuon@quangan.example.com', 'Chợ hoa Quảng An, Tây Hồ, Hà Nội', 1),
 ('Hoa nhập khẩu Sài Gòn', '0934567890', 'order@hoanhapkhau.example.com', 'Đường Nguyễn Văn Linh, Quận 7, TP. Hồ Chí Minh', 1);

INSERT INTO shippers(name, phone, area, status) VALUES
 ('Trần Văn Giao', '0945678901', 'Quận 1, Quận 3, Quận 5 - TP. Hồ Chí Minh', 1),
 ('Phạm Thị Nhanh', '0956789012', 'Quận Bình Thạnh, Quận Phú Nhuận - TP. Hồ Chí Minh', 1),
 ('Lê Hoàng Tốc', '0967890123', 'TP. Thủ Đức - TP. Hồ Chí Minh', 1);

-- Địa chỉ mặc định của khách mẫu an@example.com
INSERT INTO addresses(id_user, receiver, phone, address, province, is_default)
SELECT id, 'Nguyễn Văn An', '0900000002', '123 Đường Hoa Hồng, Phường Bến Nghé, Quận 1', 'TP. Hồ Chí Minh', 1
FROM users WHERE email = 'an@example.com';
