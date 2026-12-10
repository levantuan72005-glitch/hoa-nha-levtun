package model;

public class User {
    private final int id;
    private final String name, email, phone, role;
    private final int status;      // 1 = hoạt động, 0 = bị khóa
    private final int orderCount;  // chỉ dùng ở trang quản trị khách hàng

    public User(int id, String name, String email, String phone, String role, int status, int orderCount) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.status = status;
        this.orderCount = orderCount;
    }

    public User(int id, String name, String email, String phone, String role, int status) {
        this(id, name, email, phone, role, status, 0);
    }

    public User(int id, String name, String email, String phone, String role) {
        this(id, name, email, phone, role, 1, 0);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
    public int getStatus() { return status; }
    public int getOrderCount() { return orderCount; }
    public boolean isAdmin() { return "admin".equals(role); }
    public boolean isActive() { return status != 0; }
    public String getStatusText() { return isActive() ? "Hoạt động" : "Đã khóa"; }
}
