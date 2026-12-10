package model;

import data.utils.API;

/** Một sản phẩm hoa. oldPrice = 0 nghĩa là không giảm giá. */
public class Product {
    private final int id;
    private final int idCategory;
    private final String image;
    private final String name;
    private final String description;
    private final double price;
    private final double oldPrice;
    private final int quantity;
    private final boolean status;
    private final String categoryName;
    private final String imageBack;
    private final String sku;
    private final boolean hasVariants;

    public Product(int id, int idCategory, String image, String name, String description,
                   double price, double oldPrice, int quantity, boolean status,
                   String categoryName, String imageBack, String sku, boolean hasVariants) {
        this.id = id;
        this.idCategory = idCategory;
        this.image = image;
        this.name = name;
        this.description = description == null ? "" : description;
        this.price = price;
        this.oldPrice = oldPrice;
        this.quantity = quantity;
        this.status = status;
        this.categoryName = categoryName == null ? "" : categoryName;
        this.imageBack = imageBack == null ? "" : imageBack;
        this.sku = sku == null ? "" : sku;
        this.hasVariants = hasVariants;
    }

    public Product(int id, int idCategory, String image, String name, String description,
                   double price, double oldPrice, int quantity, boolean status) {
        this(id, idCategory, image, name, description, price, oldPrice, quantity, status, "", "", "", false);
    }

    /** Tương thích ngược với code cũ chưa dùng description. */
    public Product(int id, int idCategory, String image, String name,
                   double price, double oldPrice, int quantity, boolean status) {
        this(id, idCategory, image, name, "", price, oldPrice, quantity, status);
    }

    public int getId() { return id; }
    public int getIdCategory() { return idCategory; }
    public String getImage() { return image; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public double getOldPrice() { return oldPrice; }
    public int getQuantity() { return quantity; }
    public boolean isStatus() { return status; }
    public String getCategoryName() { return categoryName; }
    public String getImageBack() { return imageBack; }
    public String getSku() { return sku; }
    public boolean isHasVariants() { return hasVariants; }

    public boolean isOnSale() { return oldPrice > price && price >= 0; }

    public int getDiscountPercent() {
        return isOnSale() ? (int) Math.round((oldPrice - price) * 100 / oldPrice) : 0;
    }

    public String getPriceText() { return API.vnd(price); }
    public String getOldPriceText() { return API.vnd(oldPrice); }
}
