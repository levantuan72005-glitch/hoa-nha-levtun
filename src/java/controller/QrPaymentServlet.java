package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.Order;
import model.User;

/**
 * Thanh toán QR demo: /payment/qr?orderId=... Chỉ chủ đơn xem được (cần đăng nhập, AuthFilter).
 * GET hiện mã QR + số tiền; đơn chỉ được ghi nhận đã thanh toán khi khách bấm
 * "Tôi đã thanh toán" (POST) — không tự động theo thời gian. Đơn đã hủy không thanh toán được,
 * đơn đã thanh toán hiện trạng thái đã thanh toán. Đây là demo cho đồ án, không có tiền thật.
 */
@WebServlet(name = "QrPaymentServlet", urlPatterns = {"/payment/qr"})
public class QrPaymentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Order order = ownOrder(request, response);
        if (order == null) return;
        if (!order.isQrPayment()) {
            flash(request.getSession(),
                    "Đơn #" + order.getId() + " thanh toán khi nhận hàng (COD), không cần quét mã QR.",
                    "warning");
            response.sendRedirect(request.getContextPath() + "/orders?id=" + order.getId());
            return;
        }
        request.setAttribute("order", order);
        request.setAttribute("items", Database.getOrderDao().findItems(order.getId()));
        request.setAttribute("qrPayload", payload(order));
        request.setAttribute("title", "Thanh toán QR (demo)");
        request.getRequestDispatcher("/views/qrpayment.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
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

    /** Nội dung mã QR (ASCII, ghi rõ là demo để không ai quét trả tiền thật). */
    private static String payload(Order order) {
        return "HOA NHA LEVTUN|DON #" + order.getId()
                + "|SO TIEN " + Math.round(order.getTotal()) + " VND"
                + "|DEMO - KHONG THANH TOAN THAT";
    }

    private static void flash(HttpSession session, String message, String type) {
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
    }
}
