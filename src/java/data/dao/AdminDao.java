package data.dao;

import java.util.List;
import model.RevenueBar;

/** Số liệu tổng quan cho trang quản trị. Doanh thu tính trên đơn không bị hủy. */
public interface AdminDao {
    int countProducts();

    int countOrders();

    int countCustomers();

    double totalRevenue();

    /** Doanh thu 7 ngày gần nhất (kể cả hôm nay), mỗi ngày một cột. */
    List<RevenueBar> revenueLast7Days();
}
