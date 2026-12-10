package data.driver;

import data.utils.Constants;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLDriver {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            System.getLogger(MySQLDriver.class.getName()).log(System.Logger.Level.ERROR,
                    "Thiếu thư viện mysql-connector-j trong WEB-INF/lib", ex);
        }
    }

    /** Mở một kết nối mới. Nơi gọi phải đóng bằng try-with-resources. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(Constants.DB_URL, Constants.USER, Constants.PASS);
    }
}
