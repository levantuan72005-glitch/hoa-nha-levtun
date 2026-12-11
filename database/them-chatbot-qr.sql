-- =====================================================================
--  Thêm chat khách hàng <-> admin + thanh toán QR demo cho Hoa nhà LevTun
--  Chạy 1 lần trên database ĐANG DÙNG (MySQL ở máy qua phpMyAdmin,
--  hoặc TiDB online). File này chỉ tạo thêm bảng/cột còn thiếu và đổi
--  phương thức VNPAY cũ thành QR, KHÔNG xóa dữ liệu, chạy lại nhiều
--  lần không lỗi (MySQL 8 / MariaDB / TiDB đều chạy được).
--  Cài mới hoàn toàn thì dùng database/flowershop.sql, không cần file này.
-- =====================================================================
USE flowershop;

-- Bảng tin nhắn chat (nếu đã chạy them-chat.sql trước đó thì bỏ qua).
CREATE TABLE IF NOT EXISTS chat_messages (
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

-- Cột trạng thái thanh toán của đơn: 'unpaid' = chưa, 'paid' = đã thanh toán.
-- Kiểm tra information_schema rồi mới ALTER nên chạy lại không lỗi trùng cột.
SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders'
        AND COLUMN_NAME = 'payment_status') = 0,
    'ALTER TABLE orders ADD COLUMN payment_status VARCHAR(20) NOT NULL DEFAULT ''unpaid'' AFTER payment_method',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Thời điểm ghi nhận đã thanh toán (khách bấm xác nhận QR hoặc admin xác nhận thu tiền).
SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders'
        AND COLUMN_NAME = 'paid_at') = 0,
    'ALTER TABLE orders ADD COLUMN paid_at TIMESTAMP NULL AFTER payment_status',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Đơn cũ chọn VNPAY (demo) nay hiển thị/xử lý như thanh toán QR demo.
UPDATE orders SET payment_method = 'QR' WHERE payment_method = 'VNPAY';
