package model;

/** Nhà cung cấp hoa (bảng suppliers). */
public class Supplier {
    private final int id;
    private final String name;
    private final String phone;
    private final String email;
    private final String address;
    private final boolean status;

    public Supplier(int id, String name, String phone, String email, String address, boolean status) {
        this.id = id;
        this.name = name == null ? "" : name;
        this.phone = phone == null ? "" : phone;
        this.email = email == null ? "" : email;
        this.address = address == null ? "" : address;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public boolean isStatus() { return status; }
    public String getStatusText() { return status ? "Đang hợp tác" : "Đã ẩn"; }
}
