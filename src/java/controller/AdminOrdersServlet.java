package controller;

import data.dao.Database;
import data.dao.OrderException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import model.Order;

/**
 * Admin quản lý đơn hàng: /admin/orders — danh sách + tìm kiếm + lọc trạng thái/thanh toán + phân trang,
 * chi tiết ?id= (hoặc ?action=detail&id=), đổi trạng thái, gán shipper và xác nhận đã thu tiền
 * (action=confirm-payment). Chỉ admin (AuthFilter).
 */
@WebServlet(name = "AdminOrdersServlet", urlPatterns = {"/admin/orders"})
public class AdminOrdersServlet extends HttpServlet {

    private static final Set<String> STATUSES = Set.of("new", "confirmed", "shipping", "done", "cancelled");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr != null) {
            int id = AdminSupport.parseInt(idStr, -1);
            Order order = id > 0 ? Database.getOrderDao().find(id) : null;
            if (order == null) {
                AdminSupport.flash(request.getSession(), "Không tìm thấy đơn hàng.", "warning");
                response.sendRedirect(request.getContextPath() + "/admin/orders");
                return;
            }
            request.setAttribute("order", order);
            request.setAttribute("items", Database.getOrderDao().findItems(id));
            request.setAttribute("buyer", Database.getUserDao().findById(order.getIdUser()));
            request.setAttribute("shippers", Database.getShipperDao().findActive());
            request.setAttribute("activeMenu", "orders");
            request.setAttribute("title", "Quản lý đơn #" + id);
            request.getRequestDispatcher("/views/adminorderdetail.jsp").forward(request, response);
            return;
        }
        String q = AdminSupport.trim(request.getParameter("q"));
        String needle = q.toLowerCase(Locale.ROOT);
        String status = AdminSupport.trim(request.getParameter("status"));
        if (!STATUSES.contains(status)) status = "";
        String statusFilter = status;
        String payment = AdminSupport.trim(request.getParameter("payment"));
        if (!payment.equals("paid") && !payment.equals("unpaid")) payment = "";
        String paymentFilter = payment;
        List<Order> all = Database.getOrderDao().findAll().stream()
                .filter(o -> statusFilter.isEmpty() || statusFilter.equals(o.getStatus()))
                .filter(o -> paymentFilter.isEmpty() || paymentFilter.equals(o.getPaymentStatus()))
                .filter(o -> needle.isEmpty()
                        || String.valueOf(o.getId()).contains(needle)
                        || AdminSupport.contains(o.getReceiver(), needle)
                        || AdminSupport.contains(o.getCustomerName(), needle)
                        || AdminSupport.contains(o.getPhone(), needle)
                        || AdminSupport.contains(o.getEmail(), needle)
                        || AdminSupport.contains(o.getProductSummary(), needle))
                .toList();
        request.setAttribute("orders", AdminSupport.paginate(request, all));
        request.setAttribute("q", q);
        request.setAttribute("status", status);
        request.setAttribute("payment", payment);
        request.setAttribute("activeMenu", "orders");
        request.setAttribute("title", "Đơn hàng");
        request.getRequestDispatcher("/views/adminorders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        int id = AdminSupport.parseInt(request.getParameter("id"), -1);
        String action = AdminSupport.trim(request.getParameter("action"));

        if ("confirm-payment".equals(action)) {
            Order order = id > 0 ? Database.getOrderDao().find(id) : null;
            if (order == null) {
                AdminSupport.flash(session, "Không tìm thấy đơn hàng.", "warning");
            } else if ("cancelled".equals(order.getStatus())) {
                AdminSupport.flash(session,
                        "Đơn #" + id + " đã hủy, không xác nhận thanh toán được.", "danger");
            } else if (order.isPaid()) {
                AdminSupport.flash(session, "Đơn #" + id + " đã được ghi nhận thanh toán rồi.", "success");
            } else if (Database.getOrderDao().confirmPaidByAdmin(id)) {
                AdminSupport.flash(session, "Đã xác nhận thanh toán cho đơn #" + id + ".", "success");
            } else {
                AdminSupport.flash(session, "Không xác nhận được thanh toán cho đơn #" + id + ".", "danger");
            }
        } else if ("assign-shipper".equals(action)) {
            int shipperId = AdminSupport.parseInt(
                    firstParam(request, "shipperId", "id_shipper", "shipper"), 0);
            boolean ok = id > 0 && Database.getOrderDao().assignShipper(id, Math.max(0, shipperId));
            AdminSupport.flash(session, ok
                    ? (shipperId > 0 ? "Đã gán shipper cho đơn #" + id + "." : "Đã bỏ gán shipper cho đơn #" + id + ".")
                    : "Không gán được shipper cho đơn hàng.", ok ? "success" : "danger");
        } else {
            // action=update-status hoặc form cũ chỉ gửi status
            String status = AdminSupport.trim(request.getParameter("status"));
            try {
                Database.getOrderDao().updateStatus(id, status);
                AdminSupport.flash(session, "Đã cập nhật trạng thái đơn #" + id + ".", "success");
            } catch (OrderException ex) {
                AdminSupport.flash(session, ex.getMessage(), "danger");
            }
        }
        String back = request.getParameter("back");
        if ("detail".equals(back)) {
            response.sendRedirect(request.getContextPath() + "/admin/orders?id=" + id);
        } else {
            // Quay lại danh sách, giữ nguyên tìm kiếm/lọc/phân trang nếu form gửi kèm.
            StringBuilder url = new StringBuilder(request.getContextPath()).append("/admin/orders");
            String sep = "?";
            for (String name : new String[]{"q", "status", "payment", "page"}) {
                String v = AdminSupport.trim(request.getParameter(name));
                if (!v.isEmpty()) {
                    url.append(sep).append(name).append('=')
                            .append(URLEncoder.encode(v, StandardCharsets.UTF_8));
                    sep = "&";
                }
            }
            response.sendRedirect(url.toString());
        }
    }

    private static String firstParam(HttpServletRequest request, String... names) {
        for (String name : names) {
            String v = request.getParameter(name);
            if (v != null && !v.isBlank()) return v;
        }
        return "";
    }
}
