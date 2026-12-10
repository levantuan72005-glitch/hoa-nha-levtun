package model;

/** Danh mục hoa (Hoa sinh nhật, Hoa cưới, ...). */
public class Category {
    private final int id;
    private final String name;
    private final int productCount;

    public Category(int id, String name, int productCount) {
        this.id = id;
        this.name = name;
        this.productCount = productCount;
    }

    public Category(int id, String name) {
        this(id, name, 0);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getProductCount() { return productCount; }
}
