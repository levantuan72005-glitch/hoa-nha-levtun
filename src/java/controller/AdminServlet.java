package controller;

import data.dao.AdminDao;
import data.dao.Database;
import data.utils.API;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import model.Order;

/** Trang tổng quan quản trị: /admin. Chỉ admin (xem filter.AuthFilter). */
@WebServlet(name = "AdminServlet", urlPatterns = {"/admin"})
public class AdminServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AdminDao dao = Database.getAdminDao();
        List<Order> orders = Database.getOrderDao().findAll();
        request.setAttribute("statProducts", dao.countProducts());
        request.setAttribute("statOrders", dao.countOrders());
        request.setAttribute("statCustomers", dao.countCustomers());
        request.setAttribute("statRevenue", dao.totalRevenue());
        request.setAttribute("statRevenueText", API.vnd(dao.totalRevenue()));
        request.setAttribute("revenueBars", dao.revenueLast7Days());
        request.setAttribute("recentOrders", orders.subList(0, Math.min(8, orders.size())));
        request.setAttribute("activeMenu", "dashboard");
        request.setAttribute("title", "Tổng quan");
        request.getRequestDispatcher("/views/admindashboard.jsp").forward(request, response);
    }
}
