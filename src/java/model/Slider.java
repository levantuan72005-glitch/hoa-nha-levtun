package model;

/** Banner trang chủ (bảng sliders). image là tên file trong web/assets/banners. */
public class Slider {
    private final int id;
    private final String title;
    private final String image;
    private final String link;
    private final int sortOrder;
    private final boolean status;

    public Slider(int id, String title, String image, String link, int sortOrder, boolean status) {
        this.id = id;
        this.title = title == null ? "" : title;
        this.image = image == null ? "" : image;
        this.link = link == null ? "" : link;
        this.sortOrder = sortOrder;
        this.status = status;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getImage() { return image; }
    public String getLink() { return link; }
    public int getSortOrder() { return sortOrder; }
    public boolean isStatus() { return status; }
    public String getStatusText() { return status ? "Đang hiển thị" : "Đã ẩn"; }
}
