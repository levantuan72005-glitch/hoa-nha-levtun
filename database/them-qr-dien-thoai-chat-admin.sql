-- =====================================================================
--  Thêm QR quét bằng điện thoại xác nhận thanh toán cho Hoa nhà LevTun
--  (khung chat nổi cho admin dùng bảng chat_messages đã có, không cần SQL).
--  Chạy 1 lần trên database ĐANG DÙNG (MySQL ở máy qua phpMyAdmin,
--  hoặc TiDB online) TRƯỚC khi deploy code mới. File này chỉ tạo thêm
--  cột còn thiếu, KHÔNG xóa dữ liệu, chạy lại nhiều lần không lỗi
--  (MySQL 8 / MariaDB / TiDB đều chạy được).
--  Cài mới hoàn toàn thì dùng database/flowershop.sql, không cần file này.
-- =====================================================================
USE flowershop;

-- Mã bí mật riêng của từng đơn QR: nằm trong link mà mã QR chứa,
-- điện thoại quét QR mở trang xác nhận, đúng mã mới xác nhận được.
-- Kiểm tra information_schema rồi mới ALTER nên chạy lại không lỗi trùng cột.
SET @sql = IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'orders'
        AND COLUMN_NAME = 'payment_token') = 0,
    'ALTER TABLE orders ADD COLUMN payment_token VARCHAR(64) NULL AFTER paid_at',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
