package data.utils;

/**
 * Cấu hình kết nối MySQL.
 * - Chạy local (NetBeans): không cần làm gì, mặc định localhost/root/rỗng.
 * - Deploy online (Render): đặt 3 biến môi trường DB_URL, DB_USER, DB_PASS
 *   trong trang Environment của Render, code sẽ tự đọc.
 *   Ví dụ DB_URL cho TiDB Cloud:
 *   jdbc:mysql://<host>:<port>/flowershop?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&sslMode=REQUIRED
 */
public class Constants {
    public static final String DB_URL = env("DB_URL",
            "jdbc:mysql://localhost:3306/flowershop?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC");
    public static final String USER = env("DB_USER", "root");
    public static final String PASS = env("DB_PASS", "");

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }
}
