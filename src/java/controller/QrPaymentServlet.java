package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import model.Order;
import model.User;

/**
 * Thanh toán QR demo, không có tiền thật:
 * - GET  /payment/qr?orderId=...        trang QR của chủ đơn (cần đăng nhập, AuthFilter).
 *   Mã QR chứa link xác nhận riêng của đơn để điện thoại quét mở trang xác nhận.
 * - POST /payment/qr                    khách bấm "Tôi đã thanh toán" trên máy tính.
 * - GET  /payment/qr/status?orderId=... JSON {paid:true/false} cho trang QR tự kiểm tra
 *   (polling) khi khách xác nhận bằng điện thoại. Chỉ chủ đơn xem được.
 * - GET/POST /payment/confirm?orderId=...&token=... trang xác nhận công khai cho điện thoại
 *   quét QR, không cần đăng nhập; mã bí mật token riêng của từng đơn là điều kiện xác nhận.
 * Đơn chỉ được ghi nhận đã thanh toán khi có người bấm xác nhận, không tự động theo thời gian.
 * Đơn đã hủy không thanh toán được; đơn đã thanh toán quét lại chỉ hiện đã thành công.
 */
@WebServlet(name = "QrPaymentServlet",
        urlPatterns = {"/payment/qr", "/payment/qr/status", "/payment/confirm"})
public class QrPaymentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/payment/confirm".equals(path)) {
            showConfirm(request, response, false);
            return;
        }
        if ("/payment/qr/status".equals(path)) {
            showStatus(request, response);
            return;
        }
        Order order = ownOrder(request, response);
        if (order == null) return;
        if (!order.isQrPayment()) {
            flash(request.getSession(),
                    "Đơn #" + order.getId() + " thanh toán khi nhận hàng (COD), không cần quét mã QR.",
                    "warning");
            response.sendRedirect(request.getContextPath() + "/orders?id=" + order.getId());
            return;
        }
        String payload = "";
        if (order.isQrPayable()) {
            // Tạo mã bí mật nếu đơn cũ chưa có, QR chứa link xác nhận của đúng đơn này.
            User user = (User) request.getSession().getAttribute("user");
            String token = Database.getOrderDao().ensurePaymentToken(order.getId(), user.getId());
            if (token != null && !token.isBlank()) {
                payload = confirmUrl(request, order.getId(), token);
            }
        }
        request.setAttribute("order", order);
        request.setAttribute("items", Database.getOrderDao().findItems(order.getId()));
        request.setAttribute("qrPayload", payload);
        request.setAttribute("title", "Thanh toán QR (demo)");
        request.getRequestDispatcher("/views/qrpayment.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if ("/payment/confirm".equals(request.getServletPath())) {
            showConfirm(request, response, true);
            return;
        }
        HttpSession session = request.getSession();
        Order order = ownOrder(request, response);
        if (order == null) return;
        String back = request.getContextPath() + "/payment/qr?orderId=" + order.getId();
        if ("cancelled".equals(order.getStatus())) {
            flash(session, "Đơn #" + order.getId() + " đã hủy, không thanh toán được nữa.", "danger");
        } else if (!order.isQrPayment()) {
            flash(session, "Đơn #" + order.getId()
                    + " thanh toán khi nhận hàng (COD), không cần quét mã QR.", "warning");
            back = request.getContextPath() + "/orders?id=" + order.getId();
        } else if (order.isPaid()) {
            flash(session, "Đơn #" + order.getId() + " đã được ghi nhận thanh toán rồi.", "success");
        } else if (Database.getOrderDao().markPaidByCustomer(
                order.getId(), ((User) session.getAttribute("user")).getId())) {
            flash(session, "Thanh toán thành công (demo)! Đơn #" + order.getId()
                    + " đã được ghi nhận đã thanh toán. Shop sẽ liên hệ xác nhận sớm nhất.", "success");
        } else {
            flash(session, "Không ghi nhận được thanh toán cho đơn #" + order.getId()
                    + ", vui lòng thử lại.", "danger");
        }
        response.sendRedirect(back);
    }

    /** Lấy đơn theo orderId (hoặc id) và kiểm tra thuộc về khách đang đăng nhập; null nếu đã redirect. */
    private Order ownOrder(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = (User) request.getSession().getAttribute("user");
        int id = parseInt(request.getParameter("orderId"));
        if (id <= 0) id = parseInt(request.getParameter("id"));
        Order order = id > 0 ? Database.getOrderDao().find(id) : null;
        if (order == null || user == null || order.getIdUser() != user.getId()) {
            flash(request.getSession(), "Không tìm thấy đơn hàng.", "warning");
            response.sendRedirect(request.getContextPath() + "/account?tab=orders");
            return null;
        }
        return order;
    }

    /** JSON trạng thái thanh toán cho trang QR polling; chỉ chủ đơn xem được. */
    private void showStatus(HttpServletRequest request, HttpServletResponse response) throws IOException {
        User user = (User) request.getSession().getAttribute("user");
        int id = parseInt(request.getParameter("orderId"));
        Order order = id > 0 ? Database.getOrderDao().find(id) : null;
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        try (PrintWriter out = response.getWriter()) {
            if (user == null || order == null || order.getIdUser() != user.getId()) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.print("{\"ok\":false,\"paid\":false}");
            } else {
                out.print("{\"ok\":true,\"paid\":" + order.isPaid()
                        + ",\"cancelled\":" + "cancelled".equals(order.getStatus()) + "}");
            }
        }
    }

    /**
     * Trang xác nhận khi điện thoại quét QR. Không cần đăng nhập nhưng bắt buộc đúng
     * mã bí mật của đơn; sai mã thì không lộ bất kỳ thông tin đơn hàng nào.
     */
    private void showConfirm(HttpServletRequest request, HttpServletResponse response, boolean isPost)
            throws ServletException, IOException {
        int id = parseInt(request.getParameter("orderId"));
        String token = request.getParameter("token");
        Order order = id > 0 ? Database.getOrderDao().find(id) : null;
        boolean valid = order != null && order.isQrPayment()
                && tokenMatches(order.getPaymentToken(), token);
        if (!valid) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            request.setAttribute("state", "invalid");
            request.setAttribute("title", "Xác nhận thanh toán");
            request.getRequestDispatcher("/views/paymentconfirm.jsp").forward(request, response);
            return;
        }
        if (isPost && !order.isPaid() && !"cancelled".equals(order.getStatus())) {
            Database.getOrderDao().markPaidByToken(order.getId(), token);
            order = Database.getOrderDao().find(order.getId()); // đọc lại trạng thái mới nhất
        }
        String state = order.isPaid() ? "paid"
                : "cancelled".equals(order.getStatus()) ? "cancelled" : "confirm";
        request.setAttribute("state", state);
        request.setAttribute("order", order);
        request.setAttribute("token", token);
        request.setAttribute("title", "Xác nhận thanh toán");
        request.getRequestDispatcher("/views/paymentconfirm.jsp").forward(request, response);
    }

    /** So sánh mã bí mật theo kiểu constant-time để tránh dò mã theo thời gian phản hồi. */
    static boolean tokenMatches(String expected, String actual) {
        if (expected == null || expected.isBlank() || actual == null || actual.isBlank()) return false;
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    /** Link tuyệt đối tới trang xác nhận, theo đúng địa chỉ web đang chạy (Render/localhost). */
    private static String confirmUrl(HttpServletRequest request, int orderId, String token) {
        return origin(request) + request.getContextPath()
                + "/payment/confirm?orderId=" + orderId + "&token=" + token;
    }

    private static String origin(HttpServletRequest request) {
        // Sau proxy của Render, địa chỉ thật nằm ở X-Forwarded-Proto / X-Forwarded-Host.
        String proto = firstHeader(request, "X-Forwarded-Proto");
        if (proto == null) proto = request.getScheme();
        String host = firstHeader(request, "X-Forwarded-Host");
        if (host != null) {
            // Proxy (Render) có thể kèm cổng nội bộ (vd :10000) trong X-Forwarded-Host;
            // điện thoại mở https://host:10000 sẽ lỗi "không thể kết nối bảo mật".
            // Địa chỉ công khai luôn dùng cổng chuẩn nên bỏ cổng đi.
            int colon = host.lastIndexOf(':');
            if (colon > 0 && host.substring(colon + 1).matches("[0-9]+")) {
                host = host.substring(0, colon);
            }
            if (host.endsWith(".onrender.com")) proto = "https";
        }
        if (host == null) {
            host = request.getServerName();
            int port = request.getServerPort();
            // Sau proxy Render: proto là https nhưng cổng Tomcat thấy là 80.
            // Ghi https://host:80 vào QR thì điện thoại lỗi kết nối bảo mật.
            boolean standard = ("https".equals(proto) && (port == 443 || port == 80))
                    || ("http".equals(proto) && (port == 80 || port == 443))
                    || host.endsWith(".onrender.com");
            if (!standard && port > 0) host = host + ":" + port;
        }
        return proto + "://" + host;
    }

    private static String firstHeader(HttpServletRequest request, String name) {
        String value = request.getHeader(name);
        if (value == null || value.isBlank()) return null;
        return value.split(",")[0].trim();
    }

    private static void flash(HttpSession session, String message, String type) {
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
}
