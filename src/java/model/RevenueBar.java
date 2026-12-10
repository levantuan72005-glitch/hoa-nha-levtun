package model;

/** Một cột trong biểu đồ doanh thu ở trang tổng quan quản trị. */
public class RevenueBar {
    private final String label;
    private final double value;
    private final int heightPercent;
    private final String valueText;

    public RevenueBar(String label, double value, int heightPercent, String valueText) {
        this.label = label == null ? "" : label;
        this.value = value;
        this.heightPercent = Math.max(0, Math.min(100, heightPercent));
        this.valueText = valueText == null ? "" : valueText;
    }

    public String getLabel() { return label; }
    public double getValue() { return value; }
    public int getHeightPercent() { return heightPercent; }
    public String getValueText() { return valueText; }
}
