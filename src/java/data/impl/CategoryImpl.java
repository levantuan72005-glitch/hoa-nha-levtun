package data.impl;

import data.dao.CategoryDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Category;

public class CategoryImpl implements CategoryDao {

    private static final String SELECT =
            "select c.id, c.name, (select count(*) from products p where p.id_category = c.id) as product_count "
            + "from categories c ";

    private static Category map(ResultSet rs) throws SQLException {
        return new Category(rs.getInt("id"), rs.getString("name"), rs.getInt("product_count"));
    }

    @Override
    public List<Category> findAll() {
        List<Category> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(SELECT + "order by c.id");
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public Category find(int id) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(SELECT + "where c.id=?")) {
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
    public int insert(String name) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "insert into categories(name) values(?)", Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, name);
            st.executeUpdate();
            try (ResultSet keys = st.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return 0;
    }

    @Override
    public boolean update(int id, String name) {
        return update("update categories set name=? where id=?", name, id);
    }

    @Override
    public boolean delete(int id) {
        if (countProducts(id) > 0) return false;
        return update("delete from categories where id=?", id);
    }

    @Override
    public int countProducts(int id) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "select count(*) from products where id_category=?")) {
            st.setInt(1, id);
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
        System.getLogger(CategoryImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
