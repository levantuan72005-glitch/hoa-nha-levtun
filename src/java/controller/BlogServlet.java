package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;
import model.BlogPost;

/** Danh sách bài viết, chi tiết bài viết và bình luận lưu vào CSDL. */
@WebServlet(name = "BlogServlet", urlPatterns = {"/blogs", "/blog"})
public class BlogServlet extends HttpServlet {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/blogs".equals(request.getServletPath())) {
            request.setAttribute("posts", Database.getContentDao().findPosts(100));
            request.setAttribute("title", "Tin tức");
            request.getRequestDispatcher("/views/blogs.jsp").forward(request, response);
            return;
        }

        int id = parseInt(request.getParameter("id"));
        BlogPost post = id > 0 ? Database.getContentDao().findPost(id) : null;
        if (post == null) {
            response.sendRedirect(request.getContextPath() + "/blogs");
            return;
        }
        List<BlogPost> posts = Database.getContentDao().findPosts(100);
        int index = -1;
        for (int i = 0; i < posts.size(); i++) {
            if (posts.get(i).getId() == id) index = i;
        }
        // Danh sách sắp xếp mới nhất trước: bài tiếp theo là bài mới hơn, bài trước là bài cũ hơn.
        request.setAttribute("nextPost", index > 0 ? posts.get(index - 1) : null);
        request.setAttribute("previousPost", index >= 0 && index + 1 < posts.size() ? posts.get(index + 1) : null);
        request.setAttribute("post", post);
        request.setAttribute("comments", Database.getContentDao().findComments(id));
        request.setAttribute("title", post.getTitle());
        request.getRequestDispatcher("/views/blogdetail.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int id = parseInt(request.getParameter("id"));
        String name = trim(request.getParameter("name"));
        String email = trim(request.getParameter("email"));
        String content = trim(request.getParameter("content"));
        BlogPost post = id > 0 ? Database.getContentDao().findPost(id) : null;

        String error = null;
        if (post == null) {
            error = "Bài viết không tồn tại.";
        } else if (content.length() < 2 || content.length() > 1000) {
            error = "Nội dung bình luận phải từ 2 đến 1000 ký tự.";
        } else if (name.length() < 2 || name.length() > 100) {
            error = "Họ tên phải từ 2 đến 100 ký tự.";
        } else if (!EMAIL.matcher(email).matches() || email.length() > 100) {
            error = "Email không hợp lệ.";
        } else if (!Database.getContentDao().insertComment(id, name, email, content)) {
            error = "Gửi bình luận thất bại, vui lòng thử lại.";
        }

        if (error != null) {
            request.getSession().setAttribute("flash", error);
            request.getSession().setAttribute("flashType", "danger");
            response.sendRedirect(request.getContextPath() + (post == null ? "/blogs" : "/blog?id=" + id + "#viet-binh-luan"));
            return;
        }
        request.getSession().setAttribute("flash", "Cảm ơn bạn đã bình luận.");
        request.getSession().setAttribute("flashType", "success");
        response.sendRedirect(request.getContextPath() + "/blog?id=" + id + "#binh-luan");
    }

    private static int parseInt(String value) {
        try { return Integer.parseInt(value); } catch (Exception e) { return 0; }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
