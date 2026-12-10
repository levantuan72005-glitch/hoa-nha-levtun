package model;

import data.utils.API;

/** Biến thể kích thước của sản phẩm (Nhỏ/Vừa/Lớn) với giá, tồn kho và SKU riêng. */
public class ProductVariant {
    private final int id;
    private final int idProduct;
    private final String name;
    private final String sku;
    private final double price;
    private final double oldPrice;
    private final int quantity;
    private final boolean status;

    public ProductVariant(int id, int idProduct, String name, String sku,
                          double price, double oldPrice, int quantity, boolean status) {
        this.id = id;
        this.idProduct = idProduct;
        this.name = name == null ? "" : name;
        this.sku = sku == null ? "" : sku;
        this.price = price;
        this.oldPrice = oldPrice;
        this.quantity = quantity;
        this.status = status;
    }

    public int getId() { return id; }
    public int getIdProduct() { return idProduct; }
    public String getName() { return name; }
    public String getSku() { return sku; }
    public double getPrice() { return price; }
    public double getOldPrice() { return oldPrice; }
    public int getQuantity() { return quantity; }
    public boolean isStatus() { return status; }
    public boolean isOnSale() { return oldPrice > price && price >= 0; }
    public String getPriceText() { return API.vnd(price); }
    public String getOldPriceText() { return API.vnd(oldPrice); }
}
