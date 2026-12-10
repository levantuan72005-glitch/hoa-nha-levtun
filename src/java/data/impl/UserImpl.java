package data.impl;

import data.dao.UserDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.User;

public class UserImpl implements UserDao {

    private static User map(ResultSet rs) throws SQLException {
        int orderCount = 0;
        try { orderCount = rs.getInt("order_count"); } catch (SQLException ignored) { }
        return new User(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                rs.getString("phone"), rs.getString("role"), rs.getInt("status"), orderCount);
    }

    @Override
    public User findUser(String emailphone, String password) {
        String column = emailphone.contains("@") ? "email" : "phone";
        // Mật khẩu lưu dạng văn bản thuần trong CSDL; so khớp trực tiếp với cột password.
        String sql = "select id, name, email, phone, role, status from users where " + column + "=? and password=?";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, emailphone.trim());
            st.setString(2, password);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return null;
    }

    @Override
    public User findById(int id) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "select id, name, email, phone, role, status from users where id=?")) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return null;
    }

    @Override
    public boolean existsEmail(String email) {
        return exists("select 1 from users where email=?", email);
    }

    @Override
    public boolean existsPhone(String phone) {
        return exists("select 1 from users where phone=?", phone);
    }

    private boolean exists(String sql, String value) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, value);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return true;
    }

    @Override
    public boolean insert(String name, String email, String phone, String password, String role) {
        // Lưu mật khẩu thuần (không băm) theo yêu cầu: đăng ký/đăng nhập/đổi mật khẩu đều so khớp trực tiếp.
        String sql = "insert into users(name, email, phone, password, role) values(?,?,?,?,?)";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, name);
            st.setString(2, email);
            st.setString(3, phone);
            st.setString(4, password);
            st.setString(5, role);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
        }
        return false;
    }

    @Override
    public boolean updateProfile(int id, String name, String phone) {
        return update("update users set name=?, phone=? where id=?", name, phone, id);
    }

    @Override
    public boolean changePassword(int id, String oldPassword, String newPassword) {
        // Mật khẩu lưu dạng văn bản thuần trong CSDL; so khớp trực tiếp giống findUser/insert.
        return update("update users set password=? where id=? and password=?", newPassword, id, oldPassword);
    }

    @Override
    public List<User> findAllCustomers() {
        List<User> list = new ArrayList<>();
        String sql = "select u.id, u.name, u.email, u.phone, u.role, u.status, "
                + "(select count(*) from orders o where o.id_user = u.id) as order_count "
                + "from users u where u.role='user' order by u.id desc";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public boolean updateCustomer(int id, String name, String phone, int status) {
        return update("update users set name=?, phone=?, status=? where id=? and role='user'",
                name, phone, status == 0 ? 0 : 1, id);
    }

    @Override
    public boolean setStatus(int id, int status) {
        return update("update users set status=? where id=? and role='user'", status == 0 ? 0 : 1, id);
    }

    @Override
    public boolean deleteCustomer(int id) {
        if (countOrders(id) > 0) return false;
        return update("delete from users where id=? and role='user'", id);
    }

    @Override
    public int countOrders(int userId) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement("select count(*) from orders where id_user=?")) {
            st.setInt(1, userId);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return 0;
    }

    private boolean update(String sql, Object... params) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) st.setObject(i + 1, params[i]);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    private static void log(SQLException ex) {
        System.getLogger(UserImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
