package data.impl;

import data.dao.AddressDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Address;

public class AddressImpl implements AddressDao {

    private static Address map(ResultSet rs) throws SQLException {
        return new Address(rs.getInt("id"), rs.getInt("id_user"), rs.getString("receiver"),
                rs.getString("phone"), rs.getString("address"), rs.getString("province"),
                rs.getBoolean("is_default"));
    }

    @Override
    public List<Address> findByUser(int userId) {
        List<Address> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "select * from addresses where id_user=? order by is_default desc, id desc")) {
            st.setInt(1, userId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public Address find(int id, int userId) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "select * from addresses where id=? and id_user=?")) {
            st.setInt(1, id);
            st.setInt(2, userId);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return null;
    }

    @Override
    public Address findDefault(int userId) {
        List<Address> list = findByUser(userId);
        for (Address a : list) if (a.isDefault()) return a;
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public int insert(int userId, String receiver, String phone, String address, String province, boolean isDefault) {
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (isDefault) clearDefault(con, userId);
                int id;
                try (PreparedStatement st = con.prepareStatement(
                        "insert into addresses(id_user, receiver, phone, address, province, is_default) values(?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    st.setInt(1, userId);
                    st.setString(2, receiver);
                    st.setString(3, phone);
                    st.setString(4, address);
                    st.setString(5, province);
                    st.setBoolean(6, isDefault);
                    st.executeUpdate();
                    try (ResultSet keys = st.getGeneratedKeys()) {
                        id = keys.next() ? keys.getInt(1) : 0;
                    }
                }
                con.commit();
                return id;
            } catch (SQLException ex) {
                con.rollback();
                log(ex);
                return 0;
            }
        } catch (SQLException ex) {
            log(ex);
            return 0;
        }
    }

    @Override
    public boolean update(int id, int userId, String receiver, String phone, String address,
                          String province, boolean isDefault) {
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                if (isDefault) clearDefault(con, userId);
                boolean ok;
                try (PreparedStatement st = con.prepareStatement(
                        "update addresses set receiver=?, phone=?, address=?, province=?, is_default=? "
                                + "where id=? and id_user=?")) {
                    st.setString(1, receiver);
                    st.setString(2, phone);
                    st.setString(3, address);
                    st.setString(4, province);
                    st.setBoolean(5, isDefault);
                    st.setInt(6, id);
                    st.setInt(7, userId);
                    ok = st.executeUpdate() > 0;
                }
                con.commit();
                return ok;
            } catch (SQLException ex) {
                con.rollback();
                log(ex);
                return false;
            }
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    @Override
    public boolean delete(int id, int userId) {
        return update("delete from addresses where id=? and id_user=?", id, userId);
    }

    @Override
    public boolean setDefault(int id, int userId) {
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                clearDefault(con, userId);
                boolean ok;
                try (PreparedStatement st = con.prepareStatement(
                        "update addresses set is_default=1 where id=? and id_user=?")) {
                    st.setInt(1, id);
                    st.setInt(2, userId);
                    ok = st.executeUpdate() > 0;
                }
                con.commit();
                return ok;
            } catch (SQLException ex) {
                con.rollback();
                log(ex);
                return false;
            }
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    private void clearDefault(Connection con, int userId) throws SQLException {
        try (PreparedStatement st = con.prepareStatement(
                "update addresses set is_default=0 where id_user=?")) {
            st.setInt(1, userId);
            st.executeUpdate();
        }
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
        System.getLogger(AddressImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
