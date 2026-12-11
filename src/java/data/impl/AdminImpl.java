package data.impl;

import data.dao.AdminDao;
import data.driver.MySQLDriver;
import data.utils.API;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.RevenueBar;

public class AdminImpl implements AdminDao {

    @Override
    public int countProducts() {
        return (int) scalar("select count(*) from products");
    }

    @Override
    public int countOrders() {
        return (int) scalar("select count(*) from orders");
    }

    @Override
    public int countCustomers() {
        return (int) scalar("select count(*) from users where role='user'");
    }

    @Override
    public double totalRevenue() {
        // Doanh thu chỉ tính đơn đã thanh toán (QR đã bấm xác nhận / COD admin đã xác nhận thu tiền).
        return scalar("select coalesce(sum(total),0) from orders "
                + "where status <> 'cancelled' and payment_status = 'paid'");
    }

    @Override
    public List<RevenueBar> revenueLast7Days() {
        Map<LocalDate, Double> byDay = new HashMap<>();
        String sql = "select date(created_at) as day, coalesce(sum(total),0) as revenue from orders "
                + "where status <> 'cancelled' and payment_status = 'paid' "
                + "and created_at >= curdate() - interval 6 day "
                + "group by date(created_at)";
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                java.sql.Date day = rs.getDate("day");
                if (day != null) byDay.put(day.toLocalDate(), rs.getDouble("revenue"));
            }
        } catch (SQLException ex) {
            System.getLogger(AdminImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        LocalDate today = LocalDate.now();
        double max = 0;
        for (int i = 6; i >= 0; i--) {
            max = Math.max(max, byDay.getOrDefault(today.minusDays(i), 0d));
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
        List<RevenueBar> bars = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            double value = byDay.getOrDefault(day, 0d);
            int height = max <= 0 ? 0 : (int) Math.round(value * 100 / max);
            if (value > 0 && height < 4) height = 4; // cột nhỏ vẫn nhìn thấy
            bars.add(new RevenueBar(day.format(fmt), value, height, API.vnd(value)));
        }
        return bars;
    }

    private double scalar(String sql) {
        try (Connection con = MySQLDriver.getConnection();
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException ex) {
            System.getLogger(AdminImpl.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return 0;
    }
}
