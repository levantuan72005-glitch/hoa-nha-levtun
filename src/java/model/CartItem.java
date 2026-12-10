package model;

import data.utils.API;

/** Một dòng trong giỏ hàng (lưu trong session). variantId = 0 nghĩa là không chọn biến thể. */
public class CartItem {
    private Product product;
    private int quantity;
    private int variantId;
    private String variantName;
    private String sku;
    private double unitPrice;

    public CartItem(Product product, int quantity) {
        this(product, quantity, 0, "", product == null ? "" : product.getSku(),
                product == null ? 0 : product.getPrice());
    }

    public CartItem(Product product, int quantity, int variantId, String variantName, String sku, double unitPrice) {
        this.product = product;
        this.quantity = quantity;
        this.variantId = variantId;
        this.variantName = variantName == null ? "" : variantName;
        this.sku = sku == null ? "" : sku;
        this.unitPrice = unitPrice;
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public int getVariantId() { return variantId; }
    public String getVariantName() { return variantName; }
    public String getSku() { return sku; }
    public double getUnitPrice() { return unitPrice; }

    public void setProduct(Product product) { this.product = product; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setVariantId(int variantId) { this.variantId = variantId; }
    public void setVariantName(String variantName) { this.variantName = variantName == null ? "" : variantName; }
    public void setSku(String sku) { this.sku = sku == null ? "" : sku; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getSubTotal() { return unitPrice * quantity; }
    public String getUnitPriceText() { return API.vnd(unitPrice); }
    public String getSubTotalText() { return API.vnd(getSubTotal()); }
}
