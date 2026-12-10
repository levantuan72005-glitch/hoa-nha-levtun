package controller;

import data.dao.Database;
import data.utils.API;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.User;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getSession().getAttribute("user") != null) {
            response.sendRedirect("home");
            return;
        }
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("social".equals(request.getParameter("action"))) {
            String provider = "google".equals(request.getParameter("provider")) ? "Google" : "Facebook";
            request.setAttribute("error_login",
                    "Đăng nhập bằng " + provider + " chưa được kết nối trong bản demo. Vui lòng đăng nhập bằng email.");
            showForm(request, response);
            return;
        }
        String emailphone = request.getParameter("emailphone") == null ? "" : request.getParameter("emailphone").trim();
        String password = request.getParameter("password") == null ? "" : request.getParameter("password");
        User user = emailphone.isEmpty() ? null : Database.getUserDao().findUser(emailphone, password);
        if (user == null) {
            request.setAttribute("error_login", "Email hoặc mật khẩu không đúng!");
            request.setAttribute("emailphone", emailphone);
            showForm(request, response);
            return;
        }
        if (!user.isActive()) {
            request.setAttribute("error_login",
                    "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ Hoa nhà LevTun để được hỗ trợ.");
            request.setAttribute("emailphone", emailphone);
            showForm(request, response);
            return;
        }
        request.changeSessionId(); // chống session fixation
        request.getSession().setAttribute("user", user);
        request.getSession().setAttribute("username", API.getName(user.getName()));
        response.sendRedirect("home");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("title", "Đăng nhập");
        request.getRequestDispatcher("/views/login.jsp").forward(request, response);
    }
}
