package data.impl;

import data.dao.VariantDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.ProductVariant;

public class VariantImpl implements VariantDao {

    private static ProductVariant map(ResultSet rs) throws SQLException {
        return new ProductVariant(rs.getInt("id"), rs.getInt("id_product"), rs.getString("name"),
                rs.getString("sku"), rs.getDouble("price"), rs.getDouble("old_price"),
                rs.getInt("quantity"), rs.getBoolean("status"));
    }

    @Override
    public List<ProductVariant> findByProduct(int productId) {
        return query("select * from product_variants where id_product=? and status=1 order by price asc, id asc",
                productId);
    }

    @Override
    public List<ProductVariant> findAllByProduct(int productId) {
        return query("select * from product_variants where id_product=? order by price asc, id asc", productId);
    }

    @Override
    public ProductVariant find(int id) {
        List<ProductVariant> list = query("select * from product_variants where id=?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    private List<ProductVariant> query(String sql, int param) {
        List<ProductVariant> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, param);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public boolean replaceForProduct(int productId, List<ProductVariant> variants) {
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                Set<Integer> keepIds = new HashSet<>();
                for (ProductVariant v : variants) {
                    if (v.getId() > 0) {
                        try (PreparedStatement st = con.prepareStatement(
                                "update product_variants set name=?, sku=?, price=?, old_price=?, quantity=?, status=? "
                                        + "where id=? and id_product=?")) {
                            bind(st, v);
                            st.setInt(7, v.getId());
                            st.setInt(8, productId);
                            if (st.executeUpdate() == 0) throw new SQLException("Không tìm thấy biến thể " + v.getId());
                        }
                        keepIds.add(v.getId());
                    } else {
                        try (PreparedStatement st = con.prepareStatement(
                                "insert into product_variants(id_product, name, sku, price, old_price, quantity, status) "
                                        + "values(?,?,?,?,?,?,?)")) {
                            st.setInt(1, productId);
                            bind(st, v, 1);
                            st.executeUpdate();
                        }
                    }
                }
                // Xóa biến thể cũ không còn trong form (đơn hàng cũ giữ tên/SKU, id_variant thành NULL).
                List<Integer> existing = new ArrayList<>();
                try (PreparedStatement st = con.prepareStatement(
                        "select id from product_variants where id_product=?")) {
                    st.setInt(1, productId);
                    try (ResultSet rs = st.executeQuery()) {
                        while (rs.next()) existing.add(rs.getInt(1));
                    }
                }
                for (int id : existing) {
                    if (!keepIds.contains(id)) {
                        try (PreparedStatement st = con.prepareStatement(
                                "delete from product_variants where id=?")) {
                            st.setInt(1, id);
                            st.executeUpdate();
                        }
                    }
                }
                con.commit();
                return true;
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

    private void bind(PreparedStatement st, ProductVariant v) throws SQLException {
        bind(st, v, 0);
    }

    private void bind(PreparedStatement st, ProductVariant v, int offset) throws SQLException {
        st.setString(offset + 1, v.getName());
        st.setString(offset + 2, v.getSku());
        st.setDouble(offset + 3, v.getPrice());
        if (v.getOldPrice() > v.getPrice()) st.setDouble(offset + 4, v.getOldPrice());
        else st.setNull(offset + 4, Types.DECIMAL);
        st.setInt(offset + 5, v.getQuantity());
        st.setBoolean(offset + 6, v.isStatus());
    }

    private static void log(SQLException ex) {
        System.getLogger(VariantImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
