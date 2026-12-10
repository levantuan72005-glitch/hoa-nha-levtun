package data.impl;

import data.dao.ShipperDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Shipper;

public class ShipperImpl implements ShipperDao {

    private static Shipper map(ResultSet rs) throws SQLException {
        return new Shipper(rs.getInt("id"), rs.getString("name"), rs.getString("phone"),
                rs.getString("area"), rs.getBoolean("status"));
    }

    @Override
    public List<Shipper> findAll() {
        return query("select * from shippers order by id desc", List.of());
    }

    @Override
    public List<Shipper> findActive() {
        return query("select * from shippers where status=1 order by name asc", List.of());
    }

    @Override
    public Shipper find(int id) {
        List<Shipper> list = query("select * from shippers where id=?", List.of(id));
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Shipper> query(String sql, List<Object> params) {
        List<Shipper> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) st.setObject(i + 1, params.get(i));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public int insert(String name, String phone, String area, boolean status) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "insert into shippers(name, phone, area, status) values(?,?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            bind(st, name, phone, area, status);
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
    public boolean update(int id, String name, String phone, String area, boolean status) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "update shippers set name=?, phone=?, area=?, status=? where id=?")) {
            bind(st, name, phone, area, status);
            st.setInt(5, id);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    private void bind(PreparedStatement st, String name, String phone, String area,
                      boolean status) throws SQLException {
        st.setString(1, name);
        st.setString(2, phone);
        if (area == null || area.isBlank()) st.setNull(3, Types.VARCHAR);
        else st.setString(3, area.trim());
        st.setBoolean(4, status);
    }

    @Override
    public boolean setStatus(int id, boolean status) {
        return update("update shippers set status=? where id=?", status, id);
    }

    @Override
    public boolean delete(int id) {
        // Đơn đã gán shipper này sẽ tự chuyển id_shipper thành NULL (ON DELETE SET NULL).
        return update("delete from shippers where id=?", id);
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
        System.getLogger(ShipperImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
