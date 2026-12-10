package data.impl;

import data.dao.ProductDao;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import model.Product;

public class ProductImpl implements ProductDao {

    /** Mọi truy vấn đều kèm tên danh mục, SKU, ảnh mặt sau và cờ có biến thể đang bán. */
    private static final String SELECT =
            "select p.id, p.id_category, p.image, p.image_back, p.sku, p.name, p.description, "
            + "p.price, p.old_price, p.quantity, p.status, c.name as category_name, "
            + "exists(select 1 from product_variants v where v.id_product = p.id and v.status = 1) as has_variants "
            + "from products p left join categories c on c.id = p.id_category ";

    private static Product map(ResultSet rs) throws SQLException {
        return new Product(rs.getInt("id"), rs.getInt("id_category"), rs.getString("image"),
                rs.getString("name"), rs.getString("description"), rs.getDouble("price"),
                rs.getDouble("old_price"), rs.getInt("quantity"), rs.getBoolean("status"),
                rs.getString("category_name"), rs.getString("image_back"), rs.getString("sku"),
                rs.getBoolean("has_variants"));
    }

    @Override
    public List<Product> findAll() {
        return query(SELECT + "order by p.id desc", List.of());
    }

    @Override
    public Product find(int id) {
        List<Product> list = query(SELECT + "where p.id=?", List.of(id));
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Product> findNewest(int limit) {
        return query(SELECT + "where p.status=1 order by p.id desc limit ?", List.of(Math.max(1, limit)));
    }

    @Override
    public List<Product> findByCategory(int idCategory, int limit) {
        return query(SELECT + "where p.status=1 and p.id_category=? order by p.id desc limit ?",
                List.of(idCategory, Math.max(1, limit)));
    }

    @Override
    public List<Product> findByCategories(Collection<Integer> categoryIds, int limit) {
        if (categoryIds == null || categoryIds.isEmpty()) return List.of();
        StringBuilder sql = new StringBuilder(SELECT).append("where p.status=1 and p.id_category in (");
        List<Object> params = new ArrayList<>();
        boolean first = true;
        for (Integer id : categoryIds) {
            if (id == null || id <= 0) continue;
            if (!first) sql.append(",");
            sql.append("?");
            params.add(id);
            first = false;
        }
        if (first) return List.of();
        sql.append(") order by p.id desc limit ?");
        params.add(Math.max(1, limit));
        return query(sql.toString(), params);
    }

    @Override
    public List<Product> search(String keyword, int idCategory, boolean saleOnly) {
        return search(keyword, idCategory, saleOnly, -1, -1, "newest");
    }

    @Override
    public List<Product> search(String keyword, int idCategory, boolean saleOnly,
                                double minPrice, double maxPrice, String sort) {
        StringBuilder sql = new StringBuilder(SELECT).append("where p.status=1");
        List<Object> params = new ArrayList<>();
        if (idCategory > 0) {
            sql.append(" and p.id_category=?");
            params.add(idCategory);
        }
        if (saleOnly) {
            sql.append(" and p.old_price is not null and p.old_price > p.price");
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" and (p.name like ? or p.description like ? or p.sku like ?)");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (minPrice >= 0) {
            sql.append(" and p.price >= ?");
            params.add(minPrice);
        }
        if (maxPrice >= 0) {
            sql.append(" and p.price <= ?");
            params.add(maxPrice);
        }
        sql.append(" order by ").append(orderBy(sort));
        return query(sql.toString(), params);
    }

    @Override
    public List<Product> filterProducts(Collection<Integer> categoryIds, boolean inStockOnly,
                                        boolean saleOnly, Collection<String> priceRanges, String sort) {
        StringBuilder sql = new StringBuilder(SELECT).append("where p.status=1");
        List<Object> params = new ArrayList<>();
        if (categoryIds != null && !categoryIds.isEmpty()) {
            sql.append(" and p.id_category in (");
            boolean first = true;
            for (Integer id : categoryIds) {
                if (id == null || id <= 0) continue;
                if (!first) sql.append(",");
                sql.append("?");
                params.add(id);
                first = false;
            }
            if (first) sql.append("0");
            sql.append(")");
        }
        if (inStockOnly) {
            sql.append(" and (p.quantity > 0 or exists(select 1 from product_variants v "
                    + "where v.id_product = p.id and v.status = 1 and v.quantity > 0))");
        }
        if (saleOnly) {
            sql.append(" and p.old_price is not null and p.old_price > p.price");
        }
        if (priceRanges != null && !priceRanges.isEmpty()) {
            List<String> ranges = new ArrayList<>();
            for (String range : priceRanges) {
                switch (range == null ? "" : range) {
                    case "under-300" -> ranges.add("p.price < 300000");
                    case "300-500" -> ranges.add("(p.price >= 300000 and p.price <= 500000)");
                    case "500-800" -> ranges.add("(p.price > 500000 and p.price <= 800000)");
                    case "over-800" -> ranges.add("p.price > 800000");
                    default -> { }
                }
            }
            if (!ranges.isEmpty()) {
                sql.append(" and (").append(String.join(" or ", ranges)).append(")");
            }
        }
        sql.append(" order by ").append(orderBy(sort));
        return query(sql.toString(), params);
    }

    private static String orderBy(String sort) {
        return switch (sort == null ? "" : sort) {
            case "name-asc" -> "p.name asc, p.id desc";
            case "name-desc" -> "p.name desc, p.id desc";
            case "price-asc" -> "p.price asc, p.id desc";
            case "price-desc" -> "p.price desc, p.id desc";
            case "best-discount" -> "(case when p.old_price is not null and p.old_price > p.price "
                    + "then (p.old_price - p.price) / p.old_price else 0 end) desc, p.id desc";
            default -> "p.id desc";
        };
    }

    @Override
    public List<Product> findRelated(int idCategory, int excludeId, int limit) {
        return query(SELECT + "where p.status=1 and p.id_category=? and p.id<>? order by p.id desc limit ?",
                List.of(idCategory, excludeId, Math.max(1, limit)));
    }

    private List<Product> query(String sql, List<Object> params) {
        List<Product> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                st.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return list;
    }

    @Override
    public int insertFull(int idCategory, String image, String imageBack, String sku, String name,
                          String description, double price, double oldPrice, int quantity, boolean status) {
        String sql = "insert into products(id_category, image, image_back, sku, name, description, price, old_price, quantity, status) "
                + "values(?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setInt(1, idCategory);
            st.setString(2, image);
            setNullable(st, 3, imageBack);
            setNullable(st, 4, sku);
            st.setString(5, name);
            setNullable(st, 6, description);
            st.setDouble(7, price);
            if (oldPrice > price) st.setDouble(8, oldPrice); else st.setNull(8, Types.DECIMAL);
            st.setInt(9, quantity);
            st.setBoolean(10, status);
            st.executeUpdate();
            try (ResultSet keys = st.getGeneratedKeys()) {
                if (!keys.next()) return 0;
                int id = keys.getInt(1);
                if (sku == null || sku.isBlank()) { // tự sinh mã HX-xxx theo id
                    try (PreparedStatement up = con.prepareStatement(
                            "update products set sku = concat('HX-', lpad(id, 3, '0')) where id=?")) {
                        up.setInt(1, id);
                        up.executeUpdate();
                    }
                }
                return id;
            }
        } catch (SQLException ex) {
            log(ex);
        }
        return 0;
    }

    @Override
    public boolean insert(int idCategory, String image, String name, double price, double oldPrice,
                          int quantity, boolean status) {
        return insert(idCategory, image, name, "", price, oldPrice, quantity, status);
    }

    @Override
    public boolean insert(int idCategory, String image, String name, String description, double price, double oldPrice,
                          int quantity, boolean status) {
        return insertFull(idCategory, image, null, null, name, description, price, oldPrice, quantity, status) > 0;
    }

    @Override
    public boolean updateFull(int id, int idCategory, String image, String imageBack, String sku, String name,
                              String description, double price, double oldPrice, int quantity, boolean status) {
        String sql = "update products set id_category=?, image=?, image_back=?, sku=?, name=?, description=?, "
                + "price=?, old_price=?, quantity=?, status=? where id=?";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, idCategory);
            st.setString(2, image);
            setNullable(st, 3, imageBack);
            setNullable(st, 4, sku);
            st.setString(5, name);
            setNullable(st, 6, description);
            st.setDouble(7, price);
            if (oldPrice > price) st.setDouble(8, oldPrice); else st.setNull(8, Types.DECIMAL);
            st.setInt(9, quantity);
            st.setBoolean(10, status);
            st.setInt(11, id);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
        }
        return false;
    }

    @Override
    public boolean update(int id, int idCategory, String image, String name, String description, double price,
                          double oldPrice, int quantity, boolean status) {
        Product existing = find(id);
        String imageBack = existing == null ? null : existing.getImageBack();
        String sku = existing == null ? null : existing.getSku();
        return updateFull(id, idCategory, image, imageBack, sku, name, description, price, oldPrice, quantity, status);
    }

    @Override
    public boolean setStatus(int id, boolean status) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement("update products set status=? where id=?")) {
            st.setBoolean(1, status);
            st.setInt(2, id);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
            return false;
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement("delete from products where id=?")) {
            st.setInt(1, id);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            log(ex);
        }
        return false;
    }

    private static void setNullable(PreparedStatement st, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) st.setNull(index, Types.VARCHAR);
        else st.setString(index, value.trim());
    }

    private static void log(SQLException ex) {
        System.getLogger(ProductImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
