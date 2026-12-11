package controller;

import data.dao.Database;
import data.dao.OrderException;
import data.utils.API;
import data.utils.CartUtils;
import data.utils.Provinces;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;
import model.Address;
import model.CartItem;
import model.User;

/** Đặt hàng: nhập thông tin người nhận -> lưu đơn, trừ tồn kho, xóa giỏ. Cần đăng nhập (AuthFilter). */
@WebServlet(name = "CheckoutServlet", urlPatterns = {"/checkout"})
public class CheckoutServlet extends HttpServlet {

    private static final Pattern PHONE = Pattern.compile("^[0-9]{9,11}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (CartUtils.getCart(request.getSession()).isEmpty()) {
            response.sendRedirect("cart");
            return;
        }
        User user = (User) request.getSession().getAttribute("user");
        Address def = Database.getAddressDao().findDefault(user.getId());
        request.setAttribute("c_email", user.getEmail());
        request.setAttribute("c_receiver", def != null ? def.getReceiver() : user.getName());
        request.setAttribute("c_phone", def != null ? def.getPhone() : user.getPhone());
        request.setAttribute("c_address", def != null ? def.getAddress() : "");
        request.setAttribute("c_province", def != null ? def.getProvince() : "");
        request.setAttribute("c_note", "");
        request.setAttribute("paymentMethod", "COD");
        showForm(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        List<CartItem> cart = CartUtils.getCart(session);
        if (cart.isEmpty()) {
            response.sendRedirect("cart");
            return;
        }
        String email = trim(request.getParameter("email"));
        String receiver = trim(request.getParameter("receiver"));
        String phone = trim(request.getParameter("phone"));
        String address = trim(request.getParameter("address"));
        String province = trim(request.getParameter("province"));
        String note = trim(request.getParameter("note"));
        String rawMethod = trim(request.getParameter("paymentMethod"));
        String paymentMethod = rawMethod.equalsIgnoreCase("QR") || rawMethod.equalsIgnoreCase("VNPAY")
                ? "QR" : "COD";

        String error = null;
        if (!EMAIL.matcher(email).matches() || email.length() > 100) {
            error = "Email không hợp lệ.";
        } else if (receiver.length() < 2 || receiver.length() > 100) {
            error = "Tên người nhận phải từ 2 đến 100 ký tự.";
        } else if (!PHONE.matcher(phone).matches()) {
            error = "Số điện thoại phải gồm 9 - 11 chữ số.";
        } else if (address.length() < 5 || address.length() > 255) {
            error = "Địa chỉ giao hàng phải từ 5 đến 255 ký tự.";
        } else if (province.isEmpty() || province.length() > 100) {
            error = "Vui lòng chọn tỉnh/thành phố.";
        } else if (note.length() > 255) {
            error = "Ghi chú tối đa 255 ký tự.";
        }

        if (error == null) {
            try {
                double subtotal = CartUtils.getCartTotal(session);
                double shippingFee = CartUtils.shippingFee(subtotal);
                int orderId = Database.getOrderDao().create((User) session.getAttribute("user"), cart,
                        email, receiver, phone, address, province, note, paymentMethod, shippingFee);
                cart.clear();
                session.setAttribute("flashType", "success");
                if ("QR".equals(paymentMethod)) {
                    session.setAttribute("flash", "Đặt hàng thành công! Mã đơn hàng của bạn là #" + orderId
                            + ". Quét mã QR demo rồi bấm \"Tôi đã thanh toán\" để hoàn tất thanh toán.");
                    response.sendRedirect(request.getContextPath() + "/payment/qr?orderId=" + orderId);
                } else {
                    session.setAttribute("flash", "Đặt hàng thành công! Mã đơn hàng của bạn là #" + orderId
                            + ". Shop sẽ liên hệ xác nhận sớm nhất.");
                    response.sendRedirect(request.getContextPath()
                            + "/transaction-result?id=" + orderId + "&method=" + paymentMethod);
                }
                return;
            } catch (OrderException ex) {
                error = ex.getMessage();
            }
        }
        request.setAttribute("error_checkout", error);
        request.setAttribute("c_email", email);
        request.setAttribute("c_receiver", receiver);
        request.setAttribute("c_phone", phone);
        request.setAttribute("c_address", address);
        request.setAttribute("c_province", province);
        request.setAttribute("c_note", note);
        request.setAttribute("paymentMethod", paymentMethod);
        showForm(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        double subtotal = CartUtils.getCartTotal(session);
        double shippingFee = CartUtils.shippingFee(subtotal);
        request.setAttribute("title", "Thanh toán");
        request.setAttribute("cart", CartUtils.getCart(session));
        request.setAttribute("cartTotal", subtotal);
        request.setAttribute("cartTotalText", API.vnd(subtotal));
        request.setAttribute("shippingFee", shippingFee);
        request.setAttribute("shippingFeeText", CartUtils.shippingFeeText(subtotal));
        request.setAttribute("grandTotal", subtotal + shippingFee);
        request.setAttribute("grandTotalText", API.vnd(subtotal + shippingFee));
        request.setAttribute("provinces", Provinces.ALL);
        request.setAttribute("addresses", Database.getAddressDao().findByUser(user.getId()));
        request.setAttribute("defaultAddress", Database.getAddressDao().findDefault(user.getId()));
        if (request.getAttribute("paymentMethod") == null) {
            request.setAttribute("paymentMethod", "COD");
        }
        request.getRequestDispatcher("/views/checkout.jsp").forward(request, response);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
