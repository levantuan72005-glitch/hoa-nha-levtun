package model;

import data.utils.API;

/** Một dòng chi tiết đơn hàng (bảng order_items). variantId = 0 nghĩa là không có biến thể. */
public class OrderItem {
    private final int id;
    private final int idOrder;
    private final int idProduct;
    private final String name;
    private final double price;
    private final int quantity;
    private final int variantId;
    private final String variantName;
    private final String sku;

    public OrderItem(int id, int idOrder, int idProduct, String name, double price, int quantity,
                     int variantId, String variantName, String sku) {
        this.id = id;
        this.idOrder = idOrder;
        this.idProduct = idProduct;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.variantId = variantId;
        this.variantName = variantName == null ? "" : variantName;
        this.sku = sku == null ? "" : sku;
    }

    public OrderItem(int id, int idOrder, int idProduct, String name, double price, int quantity) {
        this(id, idOrder, idProduct, name, price, quantity, 0, "", "");
    }

    public int getId() { return id; }
    public int getIdOrder() { return idOrder; }
    public int getIdProduct() { return idProduct; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getVariantId() { return variantId; }
    public String getVariantName() { return variantName; }
    public String getSku() { return sku; }

    public double getSubTotal() { return price * quantity; }
    public String getPriceText() { return API.vnd(price); }
    public String getSubTotalText() { return API.vnd(getSubTotal()); }
}
