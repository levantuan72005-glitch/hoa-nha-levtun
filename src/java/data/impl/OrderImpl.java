package data.impl;

import data.dao.OrderDao;
import data.dao.OrderException;
import data.driver.MySQLDriver;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import model.CartItem;
import model.Order;
import model.OrderItem;
import model.User;

public class OrderImpl implements OrderDao {

    private record Line(int productId, int variantId, String name, String variantName,
                        String sku, double price, int quantity) { }

    private static final Set<String> STATUSES = Set.of("new", "confirmed", "shipping", "done", "cancelled");

    private static final String SELECT_ORDER =
            "select o.*, s.name as shipper_name, u.name as customer_name, "
            + "(select group_concat(concat(name, ' x', quantity) separator ', ') "
            + "from order_items where id_order = o.id) as product_summary "
            + "from orders o "
            + "left join shippers s on s.id = o.id_shipper "
            + "left join users u on u.id = o.id_user ";

    private static Order mapOrder(ResultSet rs) throws SQLException {
        return new Order(rs.getInt("id"), rs.getInt("id_user"), rs.getString("receiver"), rs.getString("phone"),
                rs.getString("address"), rs.getString("note"), rs.getDouble("total"), rs.getString("status"),
                rs.getTimestamp("created_at"), rs.getString("email"), rs.getString("province"),
                rs.getString("payment_method"), rs.getDouble("shipping_fee"),
                rs.getInt("id_shipper"), rs.getString("shipper_name"), rs.getString("customer_name"),
                rs.getString("payment_status"), rs.getTimestamp("paid_at"), rs.getString("product_summary"),
                optionalString(rs, "payment_token"));
    }

    /** Đọc cột có thể chưa tồn tại nếu chưa chạy migration mới nhất (trả rỗng thay vì lỗi). */
    private static String optionalString(ResultSet rs, String column) {
        try {
            String v = rs.getString(column);
            return v == null ? "" : v;
        } catch (SQLException ex) {
            return "";
        }
    }

    @Override
    public int create(User user, List<CartItem> items, String receiver, String phone, String address, String note)
            throws OrderException {
        return create(user, items, user == null ? "" : user.getEmail(), receiver, phone, address, "", note, "COD", 0);
    }

    @Override
    public int create(User user, List<CartItem> items, String email, String receiver, String phone,
                      String address, String province, String note, String paymentMethod, double shippingFee)
            throws OrderException {
        // QR (kể cả giá trị VNPAY cũ gửi lên) hoặc COD; đơn mới luôn ở trạng thái chưa thanh toán.
        String method = paymentMethod != null
                && (paymentMethod.equalsIgnoreCase("QR") || paymentMethod.equalsIgnoreCase("VNPAY"))
                ? "QR" : "COD";
        double ship = Math.max(0, shippingFee);
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                List<Line> lines = new ArrayList<>();
                double subtotal = 0;
                for (CartItem item : items) {
                    Line line = reserveLine(con, item); // kiểm tra + trừ tồn kho ngay trong transaction
                    lines.add(line);
                    subtotal += line.price() * line.quantity();
                }

                int orderId;
                try (PreparedStatement st = con.prepareStatement(
                        "insert into orders(id_user, email, receiver, phone, address, province, note, "
                                + "payment_method, payment_status, payment_token, shipping_fee, total) "
                                + "values(?,?,?,?,?,?,?,?, 'unpaid', ?, ?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    st.setInt(1, user.getId());
                    setNullable(st, 2, email);
                    st.setString(3, receiver);
                    st.setString(4, phone);
                    st.setString(5, address);
                    setNullable(st, 6, province);
                    setNullable(st, 7, note);
                    st.setString(8, method);
                    // Đơn QR có mã bí mật riêng để điện thoại quét QR xác nhận thanh toán.
                    if ("QR".equals(method)) st.setString(9, newPaymentToken());
                    else st.setNull(9, Types.VARCHAR);
                    st.setDouble(10, ship);
                    st.setDouble(11, subtotal + ship);
                    st.executeUpdate();
                    try (ResultSet keys = st.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Không lấy được mã đơn hàng");
                        orderId = keys.getInt(1);
                    }
                }

                for (Line line : lines) {
                    try (PreparedStatement st = con.prepareStatement(
                            "insert into order_items(id_order, id_product, id_variant, name, variant_name, sku, price, quantity) "
                                    + "values(?,?,?,?,?,?,?,?)")) {
                        st.setInt(1, orderId);
                        st.setInt(2, line.productId());
                        if (line.variantId() > 0) st.setInt(3, line.variantId());
                        else st.setNull(3, Types.INTEGER);
                        st.setString(4, line.name());
                        setNullable(st, 5, line.variantName());
                        setNullable(st, 6, line.sku());
                        st.setDouble(7, line.price());
                        st.setInt(8, line.quantity());
                        st.executeUpdate();
                    }
                }
                con.commit();
                return orderId;
            } catch (OrderException | SQLException ex) {
                con.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            throw new OrderException("Không thể lưu đơn hàng, vui lòng thử lại sau.");
        }
    }

    /** Khóa dòng sản phẩm/biến thể, kiểm tra tồn kho rồi trừ ngay; giá lấy từ CSDL tại thời điểm đặt. */
    private Line reserveLine(Connection con, CartItem item) throws SQLException, OrderException {
        int productId = item.getProduct().getId();
        String productName = item.getProduct().getName();
        String name;
        String sku;
        try (PreparedStatement st = con.prepareStatement(
                "select name, sku, price, quantity, status from products where id=? for update")) {
            st.setInt(1, productId);
            try (ResultSet rs = st.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("status")) {
                    throw new OrderException("Sản phẩm \"" + productName + "\" hiện không còn bán.");
                }
                name = rs.getString("name");
                sku = rs.getString("sku");
                if (item.getVariantId() <= 0) {
                    int stock = rs.getInt("quantity");
                    if (stock < item.getQuantity()) {
                        throw new OrderException("Sản phẩm \"" + name + "\" chỉ còn " + stock + " sản phẩm.");
                    }
                    deduct(con, "update products set quantity = quantity - ? where id=?",
                            item.getQuantity(), productId);
                    return new Line(productId, 0, name, "", sku, rs.getDouble("price"), item.getQuantity());
                }
            }
        }
        // Dòng có biến thể: giá và tồn kho lấy theo biến thể.
        try (PreparedStatement st = con.prepareStatement(
                "select id_product, name, sku, price, quantity, status from product_variants where id=? for update")) {
            st.setInt(1, item.getVariantId());
            try (ResultSet rs = st.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("status") || rs.getInt("id_product") != productId) {
                    throw new OrderException("Kích thước đã chọn của \"" + name + "\" hiện không còn bán.");
                }
                int stock = rs.getInt("quantity");
                if (stock < item.getQuantity()) {
                    throw new OrderException("Sản phẩm \"" + name + "\" (" + rs.getString("name")
                            + ") chỉ còn " + stock + " sản phẩm.");
                }
                deduct(con, "update product_variants set quantity = quantity - ? where id=?",
                        item.getQuantity(), item.getVariantId());
                return new Line(productId, item.getVariantId(), name, rs.getString("name"),
                        rs.getString("sku"), rs.getDouble("price"), item.getQuantity());
            }
        }
    }

    private void deduct(Connection con, String sql, int quantity, int id) throws SQLException {
        try (PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, quantity);
            st.setInt(2, id);
            st.executeUpdate();
        }
    }

    @Override
    public List<Order> findByUser(int userId) {
        return queryOrders(SELECT_ORDER + "where o.id_user=? order by o.id desc", List.of(userId));
    }

    @Override
    public List<Order> findAll() {
        return queryOrders(SELECT_ORDER + "order by o.id desc", List.of());
    }

    @Override
    public Order find(int id) {
        List<Order> list = queryOrders(SELECT_ORDER + "where o.id=?", List.of(id));
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Order> queryOrders(String sql, List<Object> params) {
        List<Order> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) st.setObject(i + 1, params.get(i));
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(mapOrder(rs));
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return list;
    }

    @Override
    public List<OrderItem> findItems(int orderId) {
        List<OrderItem> list = new ArrayList<>();
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "select * from order_items where id_order=? order by id")) {
            st.setInt(1, orderId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    list.add(new OrderItem(rs.getInt("id"), rs.getInt("id_order"), rs.getInt("id_product"),
                            rs.getString("name"), rs.getDouble("price"), rs.getInt("quantity"),
                            rs.getInt("id_variant"), rs.getString("variant_name"), rs.getString("sku")));
                }
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return list;
    }

    @Override
    public boolean cancel(int orderId, int userId) throws OrderException {
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                String status = lockStatus(con, orderId);
                if (status == null) throw new OrderException("Không tìm thấy đơn hàng.");
                int owner = ownerOf(con, orderId);
                if (owner != userId) throw new OrderException("Đơn hàng không thuộc về bạn.");
                if (!"new".equals(status)) throw new OrderException("Chỉ hủy được đơn đang ở trạng thái Mới.");
                restoreStock(con, orderId);
                setStatus(con, orderId, "cancelled");
                con.commit();
                return true;
            } catch (OrderException | SQLException ex) {
                con.rollback();
                if (ex instanceof OrderException oe) throw oe;
                throw new OrderException("Không hủy được đơn, vui lòng thử lại sau.");
            }
        } catch (SQLException ex) {
            throw new OrderException("Không hủy được đơn, vui lòng thử lại sau.");
        }
    }

    @Override
    public boolean updateStatus(int orderId, String status) throws OrderException {
        if (!STATUSES.contains(status)) throw new OrderException("Trạng thái không hợp lệ.");
        try (Connection con = MySQLDriver.getConnection()) {
            con.setAutoCommit(false);
            try {
                String current = lockStatus(con, orderId);
                if (current == null) throw new OrderException("Không tìm thấy đơn hàng.");
                if (!current.equals(status)) {
                    if ("cancelled".equals(status)) restoreStock(con, orderId);
                    if ("cancelled".equals(current)) deductStock(con, orderId); // mở lại đơn đã hủy
                    setStatus(con, orderId, status);
                }
                con.commit();
                return true;
            } catch (OrderException | SQLException ex) {
                con.rollback();
                if (ex instanceof OrderException oe) throw oe;
                throw new OrderException("Không đổi được trạng thái đơn, vui lòng thử lại sau.");
            }
        } catch (SQLException ex) {
            throw new OrderException("Không đổi được trạng thái đơn, vui lòng thử lại sau.");
        }
    }

    @Override
    public boolean assignShipper(int orderId, int shipperId) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement("update orders set id_shipper=? where id=?")) {
            if (shipperId > 0) st.setInt(1, shipperId); else st.setNull(1, Types.INTEGER);
            st.setInt(2, orderId);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }
    }

    @Override
    public boolean markPaidByCustomer(int orderId, int userId) {
        return markPaid("update orders set payment_status='paid', paid_at=now() where id=? and id_user=? "
                + "and payment_method in ('QR','VNPAY') and status <> 'cancelled' "
                + "and payment_status <> 'paid'", orderId, userId);
    }

    @Override
    public boolean confirmPaidByAdmin(int orderId) {
        return markPaid("update orders set payment_status='paid', paid_at=now() where id=? "
                + "and status <> 'cancelled' and payment_status <> 'paid'", orderId);
    }

    @Override
    public String ensurePaymentToken(int orderId, int userId) {
        try (Connection con = MySQLDriver.getConnection()) {
            String token = null;
            try (PreparedStatement st = con.prepareStatement(
                    "select payment_token from orders where id=? and id_user=? "
                            + "and payment_method in ('QR','VNPAY') and status <> 'cancelled' "
                            + "and payment_status <> 'paid'")) {
                st.setInt(1, orderId);
                st.setInt(2, userId);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) return null;
                    token = rs.getString(1);
                }
            }
            if (token != null && !token.isBlank()) return token;
            String fresh = newPaymentToken();
            try (PreparedStatement st = con.prepareStatement(
                    "update orders set payment_token=? where id=? and id_user=? "
                            + "and (payment_token is null or payment_token='')")) {
                st.setString(1, fresh);
                st.setInt(2, orderId);
                st.setInt(3, userId);
                if (st.executeUpdate() > 0) return fresh;
            }
            // Có thể một request khác vừa tạo mã: đọc lại mã hiện có.
            try (PreparedStatement st = con.prepareStatement(
                    "select payment_token from orders where id=? and id_user=?")) {
                st.setInt(1, orderId);
                st.setInt(2, userId);
                try (ResultSet rs = st.executeQuery()) {
                    return rs.next() ? rs.getString(1) : null;
                }
            }
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return null;
        }
    }

    @Override
    public boolean markPaidByToken(int orderId, String token) {
        if (token == null || token.isBlank()) return false;
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(
                     "update orders set payment_status='paid', paid_at=now() where id=? "
                             + "and payment_token=? and payment_method in ('QR','VNPAY') "
                             + "and status <> 'cancelled' and payment_status <> 'paid'")) {
            st.setInt(1, orderId);
            st.setString(2, token);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }
    }

    private static String newPaymentToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private boolean markPaid(String sql, int... params) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) st.setInt(i + 1, params[i]);
            return st.executeUpdate() > 0;
        } catch (SQLException ex) {
            System.getLogger(OrderImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return false;
        }
    }

    private String lockStatus(Connection con, int orderId) throws SQLException {
        try (PreparedStatement st = con.prepareStatement("select status from orders where id=? for update")) {
            st.setInt(1, orderId);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next() ? rs.getString("status") : null;
            }
        }
    }

    private int ownerOf(Connection con, int orderId) throws SQLException {
        try (PreparedStatement st = con.prepareStatement("select id_user from orders where id=?")) {
            st.setInt(1, orderId);
            try (ResultSet rs = st.executeQuery()) {
                return rs.next() ? rs.getInt("id_user") : -1;
            }
        }
    }

    private void setStatus(Connection con, int orderId, String status) throws SQLException {
        try (PreparedStatement st = con.prepareStatement("update orders set status=? where id=?")) {
            st.setString(1, status);
            st.setInt(2, orderId);
            st.executeUpdate();
        }
    }

    private void restoreStock(Connection con, int orderId) throws SQLException {
        changeStock(con, orderId, +1);
    }

    private void deductStock(Connection con, int orderId) throws SQLException {
        changeStock(con, orderId, -1);
    }

    /** Hoàn/trừ tồn đúng biến thể nếu dòng đơn có biến thể, ngược lại theo sản phẩm. */
    private void changeStock(Connection con, int orderId, int sign) throws SQLException {
        List<int[]> rows = new ArrayList<>();
        try (PreparedStatement st = con.prepareStatement(
                "select id_product, id_variant, quantity from order_items where id_order=?")) {
            st.setInt(1, orderId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    rows.add(new int[]{rs.getInt("id_product"), rs.getInt("id_variant"), rs.getInt("quantity")});
                }
            }
        }
        for (int[] row : rows) {
            String sql = row[1] > 0
                    ? "update product_variants set quantity = quantity + ? where id=?"
                    : "update products set quantity = quantity + ? where id=?";
            try (PreparedStatement up = con.prepareStatement(sql)) {
                up.setInt(1, sign * row[2]);
                up.setInt(2, row[1] > 0 ? row[1] : row[0]);
                up.executeUpdate();
            }
        }
    }

    private static void setNullable(PreparedStatement st, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) st.setNull(index, Types.VARCHAR);
        else st.setString(index, value.trim());
    }
}
