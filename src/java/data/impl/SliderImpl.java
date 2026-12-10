package data.impl;

import data.dao.SliderDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import model.Slider;

public class SliderImpl implements SliderDao {

    private static Slider map(ResultSet rs) throws SQLException {
        return new Slider(rs.getInt("id"), rs.getString("title"), rs.getString("image"),
                rs.getString("link"), rs.getInt("sort_order"), rs.getBoolean("status"));
    }

    @Override
    public List<Slider> findActive() {
        return query("select * from sliders where status=1 order by sort_order asc, id asc", List.of());
    }

    @Override
    public List<Slider> findAll() {
        return query("select * from sliders order by sort_order asc, id asc", List.of());
    }

    @Override
    public Slider find(int id) {
        List<Slider> list = query("select * from sliders where id=?", List.of(id));
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Slider> query(String sql, List<Object> params) {
        List<Slider> list = new ArrayList<>();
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
    public int insert(String title, String image, String link, int sortOrder, boolean status) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "insert into sliders(title, image, link, sort_order, status) values(?,?,?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            bind(st, title, image, link, sortOrder, status);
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
    public boolean update(int id, String title, String image, String link, int sortOrder, boolean status) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "update sliders set title=?, image=?, link=?, sort_order=?, status=? where id=?")) {
            bind(st, title, image, link, sortOrder, status);
            st.setInt(6, id);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    private void bind(PreparedStatement st, String title, String image, String link,
                      int sortOrder, boolean status) throws SQLException {
        st.setString(1, title);
        st.setString(2, image);
        if (link == null || link.isBlank()) st.setNull(3, Types.VARCHAR);
        else st.setString(3, link.trim());
        st.setInt(4, sortOrder);
        st.setBoolean(5, status);
    }

    @Override
    public boolean setStatus(int id, boolean status) {
        return update("update sliders set status=? where id=?", status, id);
    }

    @Override
    public boolean delete(int id) {
        return update("delete from sliders where id=?", id);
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
        System.getLogger(SliderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
