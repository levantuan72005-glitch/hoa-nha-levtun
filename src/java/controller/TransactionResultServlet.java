package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.Order;
import model.User;

/** Kết quả đặt hàng: /transaction-result?id=...&method=COD|QR. Cần đăng nhập (AuthFilter). */
@WebServlet(name = "TransactionResultServlet", urlPatterns = {"/transaction-result"})
public class TransactionResultServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        int id = parseInt(request.getParameter("id"));
        Order order = id > 0 ? Database.getOrderDao().find(id) : null;
        if (order == null || order.getIdUser() != user.getId()) {
            request.getSession().setAttribute("flash", "Không tìm thấy đơn hàng.");
            request.getSession().setAttribute("flashType", "warning");
            response.sendRedirect(request.getContextPath() + "/account?tab=orders");
            return;
        }
        String method = request.getParameter("method");
        if (method == null || method.isBlank()) method = order.getPaymentMethod();
        request.setAttribute("order", order);
        request.setAttribute("items", Database.getOrderDao().findItems(id));
        // Giá trị VNPAY cũ hiển thị như thanh toán QR demo.
        request.setAttribute("paymentMethod",
                method.equalsIgnoreCase("QR") || method.equalsIgnoreCase("VNPAY") ? "QR" : "COD");
        request.setAttribute("title", "Kết quả đặt hàng");
        request.getRequestDispatcher("/views/transactionresult.jsp").forward(request, response);
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
}
