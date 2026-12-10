package model;

/** Nhân viên giao hoa (bảng shippers). */
public class Shipper {
    private final int id;
    private final String name;
    private final String phone;
    private final String area;
    private final boolean status;

    public Shipper(int id, String name, String phone, String area, boolean status) {
        this.id = id;
        this.name = name == null ? "" : name;
        this.phone = phone == null ? "" : phone;
        this.area = area == null ? "" : area;
        this.status = status;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getArea() { return area; }
    public boolean isStatus() { return status; }
    public String getStatusText() { return status ? "Đang nhận giao" : "Đang nghỉ"; }
}
