package data.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Các hàm tiện ích dùng chung. */
public class API {

    /** Lấy tên (từ cuối) trong họ tên đầy đủ: "Nguyễn Văn An" -> "An". */
    public static String getName(String fullName) {
        String[] a = fullName.trim().split("\\s+");
        return a[a.length - 1];
    }

    /** Định dạng tiền Việt: 399000 -> "399.000₫". */
    public static String vnd(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator('.');
        return new DecimalFormat("#,##0", symbols).format(Math.round(amount)) + "₫";
    }

}
