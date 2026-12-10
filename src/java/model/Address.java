package model;

/** Địa chỉ giao hàng đã lưu của khách (bảng addresses). */
public class Address {
    private final int id;
    private final int idUser;
    private final String receiver;
    private final String phone;
    private final String address;
    private final String province;
    private final boolean isDefault;

    public Address(int id, int idUser, String receiver, String phone,
                   String address, String province, boolean isDefault) {
        this.id = id;
        this.idUser = idUser;
        this.receiver = receiver == null ? "" : receiver;
        this.phone = phone == null ? "" : phone;
        this.address = address == null ? "" : address;
        this.province = province == null ? "" : province;
        this.isDefault = isDefault;
    }

    public int getId() { return id; }
    public int getIdUser() { return idUser; }
    public String getReceiver() { return receiver; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getProvince() { return province; }
    public boolean isDefault() { return isDefault; }
    public boolean getIsDefault() { return isDefault; }
}
