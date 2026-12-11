package model;

import data.utils.API;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

/** Một đơn hàng của khách (bảng orders). total đã gồm phí vận chuyển. */
public class Order {
    private final int id;
    private final int idUser;
    private final String receiver;
    private final String phone;
    private final String address;
    private final String note;
    private final double total;
    private final String status;
    private final Timestamp createdAt;
    private final String email;
    private final String province;
    private final String paymentMethod;
    private final double shippingFee;
    private final int shipperId;       // 0 = chưa gán shipper
    private final String shipperName;
    private final String customerName; // tên tài khoản đặt hàng (trang quản trị)
    private final String paymentStatus; // 'unpaid' = chưa thanh toán, 'paid' = đã thanh toán
    private final Timestamp paidAt;     // thời điểm ghi nhận đã thanh toán (null nếu chưa)
    private final String productSummary; // tóm tắt sản phẩm, ví dụ "Bó hồng x2, Giỏ lan x1"
    private final String paymentToken;   // mã bí mật riêng của đơn QR để điện thoại quét xác nhận (null/rỗng nếu chưa có)

    public Order(int id, int idUser, String receiver, String phone, String address, String note,
                 double total, String status, Timestamp createdAt,
                 String email, String province, String paymentMethod, double shippingFee,
                 int shipperId, String shipperName, String customerName,
                 String paymentStatus, Timestamp paidAt, String productSummary, String paymentToken) {
        this.id = id;
        this.idUser = idUser;
        this.receiver = receiver;
        this.phone = phone;
        this.address = address;
        this.note = note == null ? "" : note;
        this.total = total;
        this.status = status;
        this.createdAt = createdAt;
        this.email = email == null ? "" : email;
        this.province = province == null ? "" : province;
        // Chuẩn hóa phương thức: QR (giá trị VNPAY cũ cũng coi là QR demo), còn lại là COD.
        this.paymentMethod = paymentMethod != null
                && (paymentMethod.equalsIgnoreCase("QR") || paymentMethod.equalsIgnoreCase("VNPAY"))
                ? "QR" : "COD";
        this.shippingFee = shippingFee;
        this.shipperId = shipperId;
        this.shipperName = shipperName == null ? "" : shipperName;
        this.customerName = customerName == null ? "" : customerName;
        this.paymentStatus = "paid".equalsIgnoreCase(paymentStatus) ? "paid" : "unpaid";
        this.paidAt = paidAt;
        this.productSummary = productSummary == null ? "" : productSummary;
        this.paymentToken = paymentToken == null ? "" : paymentToken;
    }

    public Order(int id, int idUser, String receiver, String phone, String address, String note,
                 double total, String status, Timestamp createdAt,
                 String email, String province, String paymentMethod, double shippingFee,
                 int shipperId, String shipperName, String customerName,
                 String paymentStatus, Timestamp paidAt, String productSummary) {
        this(id, idUser, receiver, phone, address, note, total, status, createdAt,
                email, province, paymentMethod, shippingFee, shipperId, shipperName, customerName,
                paymentStatus, paidAt, productSummary, "");
    }

    public Order(int id, int idUser, String receiver, String phone, String address, String note,
                 double total, String status, Timestamp createdAt,
                 String email, String province, String paymentMethod, double shippingFee,
                 int shipperId, String shipperName, String customerName) {
        this(id, idUser, receiver, phone, address, note, total, status, createdAt,
                email, province, paymentMethod, shippingFee, shipperId, shipperName, customerName,
                "unpaid", null, "");
    }

    public Order(int id, int idUser, String receiver, String phone, String address, String note,
                 double total, String status, Timestamp createdAt) {
        this(id, idUser, receiver, phone, address, note, total, status, createdAt,
                "", "", "COD", 0, 0, "", "");
    }

    public int getId() { return id; }
    public int getIdUser() { return idUser; }
    public String getReceiver() { return receiver; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getNote() { return note; }
    public double getTotal() { return total; }
    public String getStatus() { return status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public String getEmail() { return email; }
    public String getProvince() { return province; }
    public String getPaymentMethod() { return paymentMethod; }
    public double getShippingFee() { return shippingFee; }
    public int getShipperId() { return shipperId; }
    public String getShipperName() { return shipperName; }
    public String getCustomerName() { return customerName; }
    public String getPaymentStatus() { return paymentStatus; }
    public Timestamp getPaidAt() { return paidAt; }
    public String getProductSummary() { return productSummary; }
    public String getPaymentToken() { return paymentToken; }

    public boolean isPaid() { return "paid".equals(paymentStatus); }
    public boolean isQrPayment() { return "QR".equals(paymentMethod); }
    /** Khách còn bấm thanh toán QR được: đơn QR, chưa trả, chưa bị hủy. */
    public boolean isQrPayable() { return isQrPayment() && !isPaid() && !"cancelled".equals(status); }
    public String getPaymentStatusText() { return isPaid() ? "Đã thanh toán" : "Chưa thanh toán"; }
    public String getPaidAtText() {
        return paidAt == null ? "" : new SimpleDateFormat("dd/MM/yyyy HH:mm").format(paidAt);
    }

    public double getSubTotal() { return Math.max(0, total - shippingFee); }
    public String getTotalText() { return API.vnd(total); }
    public String getSubTotalText() { return API.vnd(getSubTotal()); }
    public String getShippingFeeText() { return shippingFee <= 0 ? "Miễn phí" : API.vnd(shippingFee); }
    public String getPaymentMethodText() {
        return isQrPayment() ? "Thanh toán QR (demo)" : "Thanh toán khi nhận hàng (COD)";
    }

    /** Nhãn trạng thái tiếng Việt để hiển thị. */
    public String getStatusText() {
        return switch (status == null ? "" : status) {
            case "new" -> "Mới";
            case "confirmed" -> "Đã xác nhận";
            case "shipping" -> "Đang giao";
            case "done" -> "Hoàn thành";
            case "cancelled" -> "Đã hủy";
            default -> status;
        };
    }

    public boolean isCancellable() { return "new".equals(status); }
}
