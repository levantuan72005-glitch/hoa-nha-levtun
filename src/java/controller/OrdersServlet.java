package controller;

import data.dao.Database;
import data.dao.OrderDao;
import data.dao.OrderException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.Order;
import model.User;

/** Lịch sử đơn hàng của khách: /orders (xem danh sách + chi tiết ?id=, hủy đơn POST). Cần đăng nhập. */
@WebServlet(name = "OrdersServlet", urlPatterns = {"/orders"})
public class OrdersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        OrderDao dao = Database.getOrderDao();
        String idStr = request.getParameter("id");
        if (idStr != null) {
            int id = parseInt(idStr);
            Order order = id > 0 ? dao.find(id) : null;
            if (order == null || order.getIdUser() != user.getId()) {
                flash(request.getSession(), "Không tìm thấy đơn hàng.", "warning");
                response.sendRedirect(request.getContextPath() + "/account?tab=orders");
                return;
            }
            request.setAttribute("order", order);
            request.setAttribute("items", dao.findItems(id));
            request.setAttribute("title", "Chi tiết đơn #" + id);
            request.getRequestDispatcher("/views/orderdetail.jsp").forward(request, response);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/account?tab=orders");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        HttpSession session = request.getSession();
        if ("cancel".equals(request.getParameter("action"))) {
            int id = parseInt(request.getParameter("id"));
            try {
                Database.getOrderDao().cancel(id, user.getId());
                flash(session, "Đã hủy đơn hàng #" + id + " và hoàn lại tồn kho.", "success");
            } catch (OrderException ex) {
                flash(session, ex.getMessage(), "danger");
            }
        }
        response.sendRedirect(request.getContextPath() + "/account?tab=orders");
    }

    private static void flash(HttpSession s, String msg, String type) {
        s.setAttribute("flash", msg);
        s.setAttribute("flashType", type);
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (Exception e) { return 0; }
    }
}
