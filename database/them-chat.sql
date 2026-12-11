-- =====================================================================
--  Thêm chức năng chat khách hàng <-> admin cho Hoa nhà LevTun
--  Chạy 1 lần trên database ĐANG DÙNG (MySQL ở máy qua phpMyAdmin,
--  hoặc TiDB online). File này chỉ tạo thêm bảng chat_messages nếu
--  chưa có, KHÔNG xóa/sửa dữ liệu cũ, chạy lại nhiều lần không lỗi.
-- =====================================================================
USE flowershop;

CREATE TABLE IF NOT EXISTS chat_messages (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT       NOT NULL,               -- khách hàng chủ cuộc trò chuyện
    sender_id   INT       NOT NULL,               -- người gửi: khách hoặc admin
    message     TEXT      NOT NULL,
    is_read     TINYINT   NOT NULL DEFAULT 0,     -- 0 = chưa đọc, 1 = đã đọc
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_chat_customer (customer_id, id),
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id)   REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
