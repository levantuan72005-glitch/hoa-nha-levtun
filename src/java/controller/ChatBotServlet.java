package controller;

import data.dao.Database;
import data.utils.API;
import data.utils.CartUtils;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import model.Product;

/**
 * ChatBot tự động trả lời theo từ khóa: POST /chatbot (GET cũng dùng được), tham số "message".
 * Trả JSON: {"ok":true,"reply":"...","products":[{id,name,price,priceText,image,url},...]}
 *
 * Cách hoạt động (không dùng AI, chỉ luật từ khóa cho dễ giải thích):
 * 1) Chuẩn hóa tin nhắn: bỏ dấu tiếng Việt, viết thường ("Hoa sinh nhật dưới 500k" -> "hoa sinh nhat duoi 500k").
 * 2) Nhận diện ý định theo thứ tự ưu tiên: chào hỏi, giao hàng, thanh toán, giờ mở cửa/liên hệ,
 *    đổi trả, cách đặt hàng, hỏi giá chung, khuyến mãi, rồi mới tới tư vấn chọn hoa.
 * 3) Khi tư vấn: lọc sản phẩm đang bán còn hàng theo dịp (danh mục) + loại hoa/màu + ngân sách,
 *    tối đa 4 mẫu. Nếu không có mẫu khớp hết tiêu chí thì nới lỏng dần và nói rõ trong câu trả lời.
 * Khách cần người thật thì chuyển sang tab "Chat với shop" (ChatServlet) để admin trả lời.
 */
@WebServlet(name = "ChatBotServlet", urlPatterns = {"/chatbot"})
public class ChatBotServlet extends HttpServlet {

    private static final int MAX_PRODUCTS = 4;

    /** Kết quả trả lời của bot: câu chữ + danh sách sản phẩm gợi ý (có thể rỗng). */
    static final class Answer {
        final String reply;
        final List<Product> products;

        Answer(String reply, List<Product> products) {
            this.reply = reply;
            this.products = products;
        }
    }

    /** Ngân sách khách nêu: min/max (0 = không giới hạn phía đó), target = mốc "khoảng" nếu có. */
    static final class Budget {
        double min;
        double max;
        double target;
        String label = "";

        boolean contains(double price) {
            return (min <= 0 || price >= min) && (max <= 0 || price <= max);
        }

        /** Khoảng cách từ giá tới khoảng ngân sách (0 nếu nằm trong khoảng), dùng khi phải gợi ý mẫu gần nhất. */
        double distance(double price) {
            if (target > 0) return Math.abs(price - target);
            if (max > 0 && price > max) return price - max;
            if (min > 0 && price < min) return min - price;
            return 0;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        String message = ChatJson.clean(request.getParameter("message"));
        if (message.length() > ChatJson.MAX_LENGTH) {
            message = message.substring(0, ChatJson.MAX_LENGTH);
        }
        Answer answer;
        try {
            answer = answer(message, loadAvailable());
        } catch (Exception e) {
            // Lỗi bất ngờ vẫn trả JSON thân thiện để khung chat không bị treo.
            getServletContext().log("ChatBotServlet lỗi", e);
            answer = new Answer("Xin lỗi, mình đang gặp trục trặc nhỏ. Bạn thử hỏi lại, "
                    + "hoặc chuyển sang tab Chat với shop để admin hỗ trợ trực tiếp nhé!", List.of());
        }
        writeJson(response, request.getContextPath(), answer);
    }

    /** Sản phẩm đang bán (status) và còn hàng (quantity > 0). Lỗi DB thì coi như chưa có sản phẩm. */
    private List<Product> loadAvailable() {
        List<Product> available = new ArrayList<>();
        try {
            for (Product p : Database.getProductDao().findAll()) {
                if (p.isStatus() && p.getQuantity() > 0) available.add(p);
            }
        } catch (Exception e) {
            getServletContext().log("ChatBotServlet không đọc được sản phẩm", e);
        }
        return available;
    }

    private void writeJson(HttpServletResponse response, String ctx, Answer answer) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        try (PrintWriter out = response.getWriter()) {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"ok\":true,\"reply\":\"").append(ChatJson.escape(answer.reply))
                    .append("\",\"products\":[");
            for (int i = 0; i < answer.products.size(); i++) {
                Product p = answer.products.get(i);
                if (i > 0) sb.append(',');
                sb.append("{\"id\":").append(p.getId())
                        .append(",\"name\":\"").append(ChatJson.escape(p.getName())).append('"')
                        .append(",\"price\":").append(Math.round(p.getPrice()))
                        .append(",\"priceText\":\"").append(ChatJson.escape(p.getPriceText())).append('"')
                        .append(",\"image\":\"").append(ChatJson.escape(imageUrl(ctx, p.getImage()))).append('"')
                        .append(",\"url\":\"").append(ChatJson.escape(ctx + "/product?id=" + p.getId()))
                        .append("\"}");
            }
            sb.append("]}");
            out.print(sb.toString());
        }
    }

    private static String imageUrl(String ctx, String image) {
        if (image == null || image.isBlank()) return "";
        if (image.startsWith("http://") || image.startsWith("https://")) return image;
        String file = image.startsWith("/") ? image.substring(1) : image;
        return ctx + "/assets/images/" + file;
    }

    // ------------------------------------------------------------------ Nhận diện ý định

    /** Trả lời một tin nhắn. Tách riêng khỏi servlet để dễ kiểm thử logic. */
    static Answer answer(String message, List<Product> available) {
        String text = normalize(message);
        if (text.isEmpty()) {
            return new Answer("Chào bạn! Bạn muốn mình tư vấn hoa cho dịp nào, ngân sách khoảng bao nhiêu? "
                    + "Ví dụ: \"hoa sinh nhật dưới 500k\" hoặc \"tư vấn hoa tặng mẹ khoảng 1 triệu\".", List.of());
        }

        int categoryId = detectCategory(text);
        List<String> keywords = extractKeywords(text);
        Budget budget = parseBudget(text);
        boolean sale = anyPhrase(text, "khuyen mai", "giam gia", "dang giam", "uu dai", "sale");
        boolean hasCriteria = categoryId > 0 || !keywords.isEmpty() || budget != null;

        // Cảm ơn / tạm biệt: chỉ khi không nhắc tới hoa (tránh nhầm với danh mục "Hoa cảm ơn").
        if (containsPhrase(text, "cam on") && !anyPhrase(text, "hoa", "tang", "mau", "bo")) {
            return new Answer("Không có chi ạ! Bạn cần tư vấn thêm mẫu hoa nào cứ nhắn mình nhé.", List.of());
        }
        if (anyPhrase(text, "tam biet", "bye", "hen gap lai")) {
            return new Answer("Tạm biệt bạn! Khi cần hoa cho dịp nào, Hoa nhà LevTun luôn sẵn sàng ạ.", List.of());
        }

        // Chào hỏi thuần túy (không kèm yêu cầu tư vấn) thì chào lại kèm ví dụ.
        if (anyPhrase(text, "xin chao", "chao ban", "chao shop", "hello", "hi", "alo", "chao")
                && !hasCriteria && !sale) {
            return new Answer("Chào bạn, mình là trợ lý tự động của Hoa nhà LevTun! "
                    + "Bạn cứ nhắn dịp tặng và ngân sách, ví dụ \"hoa sinh nhật dưới 500k\", "
                    + "\"hoa tặng mẹ khoảng 1 triệu\", hoặc hỏi \"phí giao hàng\", \"thanh toán QR\".", List.of());
        }

        // Giao hàng / phí ship (lưu ý không dùng riêng chữ "giao" để tránh nhầm "nhà giáo").
        if (anyPhrase(text, "phi giao", "phi van chuyen", "phi ship", "van chuyen", "giao hang",
                "ship", "giao bao lau", "thoi gian giao", "giao trong ngay", "giao nhanh", "giao trong")) {
            return new Answer("Phí giao hàng là " + API.vnd(CartUtils.SHIPPING_FEE)
                    + ", miễn phí khi tiền hàng từ " + API.vnd(CartUtils.FREE_SHIPPING_FROM) + ". "
                    + "Shop giao nhanh trong ngày tại nội thành TP. Hồ Chí Minh; với mẫu có sẵn bạn nên đặt trước "
                    + "ít nhất 2 giờ, shop sẽ gọi xác nhận trước khi giao ạ.", List.of());
        }

        // Thanh toán: COD và QR/chuyển khoản (QR trên web là bản demo).
        if (anyPhrase(text, "thanh toan", "qr", "cod", "chuyen khoan", "quet ma", "tra tien", "vnpay", "momo")) {
            return new Answer("Shop hỗ trợ thanh toán khi nhận hoa (COD) và chuyển khoản/quét mã QR ở bước thanh toán. "
                    + "Lưu ý mã QR trên website hiện là bản demo để minh họa quy trình, chưa trừ tiền thật; "
                    + "nếu đặt hoa thật bạn chọn COD và thanh toán khi nhận hoa là chắc chắn nhất ạ.", List.of());
        }

        // Giờ mở cửa / địa chỉ / liên hệ.
        if (anyPhrase(text, "gio mo cua", "mo cua", "dong cua", "may gio", "dia chi", "o dau",
                "lien he", "hotline", "so dien thoai", "sdt", "email", "cua hang o")) {
            return new Answer("Hoa nhà LevTun mở cửa 7:00-21:00 hằng ngày tại 123 Đường Hoa Hồng, Quận 1, TP. Hồ Chí Minh. "
                    + "Hotline: 0999 000 000, email: levtun@example.com. Bạn cần mình tư vấn mẫu hoa nào không ạ?", List.of());
        }

        // Đổi trả / hoàn tiền.
        if (anyPhrase(text, "doi tra", "hoan tien", "tra hang", "doi mau", "bi hong", "dap nat")) {
            return new Answer("Nếu hoa giao đến bị dập nát, héo rõ rệt, sai mẫu hoặc thiếu thiệp/phụ kiện do lỗi của shop, "
                    + "bạn liên hệ hotline 0999 000 000 trong vòng 2 giờ kèm ảnh chụp tình trạng hoa. "
                    + "Shop sẽ giao lại mẫu tương đương hoặc hoàn lại số tiền đã thanh toán ạ.", List.of());
        }

        // Cách đặt hàng.
        if (anyPhrase(text, "cach dat", "cach mua", "dat hang nhu the nao", "dat hoa nhu the nao",
                "dat hang the nao", "mua hoa the nao", "lam sao de dat", "lam sao de mua",
                "huong dan dat", "quy trinh dat")) {
            return new Answer("Bạn đặt hoa theo các bước: 1) Chọn mẫu hoa và bấm thêm vào giỏ; "
                    + "2) Vào giỏ hàng, bấm thanh toán; 3) Điền thông tin người nhận, địa chỉ và lời nhắn thiệp; "
                    + "4) Chọn COD hoặc QR/chuyển khoản rồi xác nhận đơn. "
                    + "Đăng nhập tài khoản để theo dõi đơn hàng của bạn nhé!", List.of());
        }

        // Khuyến mãi thuần túy (không kèm dịp/loại hoa/ngân sách): đưa mẫu giảm sâu nhất.
        if (sale && !hasCriteria) {
            List<Product> saleProducts = filter(available, 0, List.of(), null, true);
            sortProducts(saleProducts, List.of(), null);
            if (!saleProducts.isEmpty()) {
                return new Answer("Shop đang có các mẫu giảm giá nổi bật này ạ. "
                        + "Bạn bấm vào mẫu để xem chi tiết và đặt hoa nhé!",
                        first(saleProducts));
            }
            return new Answer("Hiện shop chưa có chương trình khuyến mãi nào đang chạy. "
                    + "Bạn cho mình biết dịp tặng và ngân sách, mình gợi ý mẫu phù hợp nhất nhé!", List.of());
        }

        // Hỏi giá chung chung, chưa nêu dịp/loại hoa/ngân sách.
        if (!hasCriteria && anyPhrase(text, "gia", "bao nhieu")) {
            if (available.isEmpty()) {
                return new Answer("Hiện mình chưa lấy được bảng giá. Bạn thử lại sau ít phút, "
                        + "hoặc chuyển sang tab Chat với shop để admin báo giá trực tiếp nhé!", List.of());
            }
            double min = available.stream().mapToDouble(Product::getPrice).min().orElse(0);
            double max = available.stream().mapToDouble(Product::getPrice).max().orElse(0);
            return new Answer("Hoa tại shop có giá từ " + API.vnd(min) + " đến " + API.vnd(max)
                    + " tùy mẫu. Bạn nhắn thêm dịp tặng và ngân sách, ví dụ \"hoa sinh nhật dưới 500k\", "
                    + "mình sẽ lọc đúng các mẫu phù hợp cho bạn.", List.of());
        }

        // Tư vấn chọn hoa: có dịp/loại hoa/màu/ngân sách, hoặc nói rõ muốn được tư vấn.
        boolean wantAdvice = hasCriteria || anyPhrase(text, "tu van", "goi y", "de xuat", "nen mua",
                "nen tang", "muon mua", "can mua", "muon tang", "tim hoa", "cho xem", "xem hoa",
                "chon hoa", "mua hoa", "co hoa nao", "tang");
        if (wantAdvice) {
            return recommend(available, categoryId, keywords, budget, sale);
        }

        // Không hiểu ý: xin lỗi, đưa ví dụ và hướng sang chat với admin.
        return new Answer("Xin lỗi, mình chưa hiểu rõ ý bạn. Mình có thể tư vấn chọn hoa theo dịp và ngân sách, "
                + "ví dụ: \"hoa sinh nhật dưới 500k\", \"tư vấn hoa tặng mẹ khoảng 1 triệu\", "
                + "\"hoa hồng đỏ\", hoặc hỏi \"phí giao hàng\", \"thanh toán QR\", \"giờ mở cửa\". "
                + "Nếu cần người thật hỗ trợ, bạn chuyển sang tab Chat với shop để admin trả lời trực tiếp nhé "
                + "(cần đăng nhập).", List.of());
    }

    // ------------------------------------------------------------------ Tư vấn chọn hoa

    private static Answer recommend(List<Product> available, int categoryId, List<String> keywords,
                                    Budget budget, boolean sale) {
        if (available.isEmpty()) {
            return new Answer("Xin lỗi, hiện shop chưa có mẫu hoa nào đang bán để mình gợi ý. "
                    + "Bạn chuyển sang tab Chat với shop để admin hỗ trợ trực tiếp nhé!", List.of());
        }
        String criteria = describeCriteria(categoryId, keywords, budget, sale);

        // Thử từ chặt tới lỏng: bỏ khuyến mãi trước, rồi bỏ loại hoa/màu (giữ ngân sách),
        // rồi bỏ ngân sách (giữ dịp/loại hoa, lấy mẫu gần ngân sách nhất), cuối cùng là gợi ý chung.
        List<Product> result = filter(available, categoryId, keywords, budget, sale);
        String note = "";
        if (result.isEmpty() && sale) {
            result = filter(available, categoryId, keywords, budget, false);
            note = "Các mẫu đúng yêu cầu hiện không nằm trong chương trình giảm giá, mình gợi ý các mẫu phù hợp nhất: ";
        }
        if (result.isEmpty() && !keywords.isEmpty()) {
            result = filter(available, categoryId, List.of(), budget, false);
            note = "Shop chưa có mẫu " + keywordLabels(keywords) + " khớp đúng yêu cầu, "
                    + "mình gợi ý các mẫu gần nhất: ";
        }
        if (result.isEmpty() && budget != null) {
            result = filter(available, categoryId, keywords, null, false);
            if (!result.isEmpty()) {
                note = "Chưa có mẫu nào đúng ngân sách " + budget.label + ", "
                        + "mình gợi ý các mẫu có giá gần nhất: ";
                sortByBudgetDistance(result, keywords, budget);
                return new Answer(note + criteriaSuffix(criteria), first(result));
            }
            // Danh mục/loại hoa này trống hẳn thì rơi xuống các bước nới lỏng tiếp theo.
        }
        if (result.isEmpty() && categoryId > 0) {
            result = filter(available, 0, keywords, budget, false);
            note = "Danh mục " + categoryLabel(categoryId) + " hiện chưa có mẫu phù hợp, "
                    + "mình gợi ý các mẫu tương tự: ";
        }
        if (result.isEmpty()) {
            result = filter(available, 0, List.of(), budget, false);
        }
        if (result.isEmpty()) {
            result = new ArrayList<>(available);
            note = "Mình chưa tìm được mẫu khớp đúng yêu cầu, bạn tham khảo các mẫu đang được ưa chuộng này nhé: ";
        }

        sortProducts(result, keywords, budget);
        String reply = note.isEmpty()
                ? "Dựa trên yêu cầu của bạn" + (criteria.isEmpty() ? "" : " (" + criteria + ")")
                        + ", mình gợi ý các mẫu đang còn hàng dưới đây. "
                        + "Bạn bấm vào mẫu để xem chi tiết và đặt hoa nhé!"
                : note + criteriaSuffix(criteria);
        if (criteria.isEmpty()) {
            reply += " Bạn cho mình biết thêm dịp tặng và ngân sách (ví dụ: hoa sinh nhật dưới 500k) "
                    + "để mình lọc đúng hơn nhé!";
        }
        return new Answer(reply, first(result));
    }

    private static String criteriaSuffix(String criteria) {
        return criteria.isEmpty() ? "Bạn bấm vào mẫu để xem chi tiết nhé!"
                : "(tiêu chí bạn nêu: " + criteria + "). Bạn bấm vào mẫu để xem chi tiết nhé!";
    }

    /** Lọc sản phẩm theo danh mục (0 = tất cả), từ khóa loại hoa/màu, ngân sách, chỉ hàng giảm giá. */
    private static List<Product> filter(List<Product> available, int categoryId, List<String> keywords,
                                        Budget budget, boolean saleOnly) {
        List<Product> result = new ArrayList<>();
        for (Product p : available) {
            if (categoryId > 0 && p.getIdCategory() != categoryId) continue;
            if (!keywords.isEmpty() && keywordScore(p, keywords) == 0) continue;
            if (budget != null && !budget.contains(p.getPrice())) continue;
            if (saleOnly && !p.isOnSale()) continue;
            result.add(p);
        }
        return result;
    }

    /**
     * Sắp xếp gợi ý: khớp từ khóa nhiều hơn đứng trước; có trần ngân sách thì giá tăng dần,
     * "khoảng X" thì gần X nhất trước; còn lại ưu tiên giảm giá sâu rồi giá thấp.
     */
    private static void sortProducts(List<Product> products, List<String> keywords, Budget budget) {
        Comparator<Product> byScore = Comparator.comparingInt((Product p) -> keywordScore(p, keywords)).reversed();
        Comparator<Product> rest;
        if (budget != null && budget.target > 0) {
            rest = Comparator.comparingDouble(p -> Math.abs(p.getPrice() - budget.target));
        } else if (budget != null && budget.max > 0) {
            rest = Comparator.comparingDouble(Product::getPrice);
        } else {
            rest = Comparator.comparingInt(Product::getDiscountPercent).reversed()
                    .thenComparingDouble(Product::getPrice);
        }
        products.sort(byScore.thenComparing(rest));
    }

    private static void sortByBudgetDistance(List<Product> products, List<String> keywords, Budget budget) {
        products.sort(Comparator.comparingInt((Product p) -> keywordScore(p, keywords)).reversed()
                .thenComparingDouble(p -> budget.distance(p.getPrice()))
                .thenComparingDouble(Product::getPrice));
    }

    private static List<Product> first(List<Product> products) {
        return new ArrayList<>(products.subList(0, Math.min(MAX_PRODUCTS, products.size())));
    }

    /** Điểm khớp từ khóa: xuất hiện trong tên tính 2, trong mô tả/danh mục tính 1. */
    private static int keywordScore(Product p, List<String> keywords) {
        if (keywords.isEmpty()) return 0;
        String name = normalize(p.getName());
        String other = normalize(p.getDescription() + " " + p.getCategoryName());
        int score = 0;
        for (String keyword : keywords) {
            if (containsPhrase(name, keyword)) score += 2;
            else if (containsPhrase(other, keyword)) score += 1;
        }
        return score;
    }

    private static String describeCriteria(int categoryId, List<String> keywords, Budget budget, boolean sale) {
        List<String> parts = new ArrayList<>();
        if (categoryId > 0) parts.add(categoryLabel(categoryId).toLowerCase());
        if (!keywords.isEmpty()) parts.add(keywordLabels(keywords));
        if (budget != null) parts.add(budget.label);
        if (sale) parts.add("đang giảm giá");
        return String.join(", ", parts);
    }

    // ------------------------------------------------------------------ Dịp tặng -> danh mục

    /** Mã danh mục theo dịp tặng (khớp bảng categories); 0 = không nhắc dịp nào. */
    static int detectCategory(String text) {
        // Kiểm tra dịp cụ thể trước dịp chung để tránh nhầm, ví dụ "cảm ơn thầy cô" là nhà giáo.
        if (anyPhrase(text, "nha giao", "thay co", "20/11", "20-11")) return 8;
        if (anyPhrase(text, "sinh nhat", "birthday")) return 1;
        if (anyPhrase(text, "co dau", "dam cuoi", "hoa cuoi", "le cuoi", "cuoi")) return 6;
        // "me" đứng một mình là tặng mẹ; kèm 8/3, 20/10, phụ nữ đều thuộc danh mục ngày phụ nữ.
        if (anyPhrase(text, "phu nu", "tang me", "8/3", "8-3", "20/10", "20-10", "me")) return 7;
        if (anyPhrase(text, "cam on", "tri an")) return 2;
        if (anyPhrase(text, "su kien", "khai truong", "hoi nghi")) return 3;
        if (anyPhrase(text, "qua tang", "tang qua", "hop qua")) return 5;
        if (containsPhrase(text, "hoa tuoi")) return 4;
        return 0;
    }

    private static String categoryLabel(int categoryId) {
        return switch (categoryId) {
            case 1 -> "Hoa sinh nhật";
            case 2 -> "Hoa cảm ơn";
            case 3 -> "Hoa sự kiện";
            case 4 -> "Hoa tươi";
            case 5 -> "Quà tặng";
            case 6 -> "Hoa cô dâu";
            case 7 -> "Hoa ngày phụ nữ";
            case 8 -> "Hoa ngày nhà giáo";
            default -> "";
        };
    }

    // ------------------------------------------------------------------ Loại hoa / màu sắc

    /** Từ khóa loại hoa + màu (dạng đã bỏ dấu) -> tên hiển thị. "hong" vừa là hoa hồng vừa là màu hồng. */
    private static final Map<String, String> FLOWER_KEYWORDS = new LinkedHashMap<>();
    static {
        FLOWER_KEYWORDS.put("cam tu cau", "cẩm tú cầu");
        FLOWER_KEYWORDS.put("huong duong", "hướng dương");
        FLOWER_KEYWORDS.put("thach thao", "thạch thảo");
        FLOWER_KEYWORDS.put("cam chuong", "cẩm chướng");
        FLOWER_KEYWORDS.put("dong tien", "đồng tiền");
        FLOWER_KEYWORDS.put("mau don", "mẫu đơn");
        FLOWER_KEYWORDS.put("tulip", "tulip");
        FLOWER_KEYWORDS.put("baby", "baby");
        FLOWER_KEYWORDS.put("hong", "hồng");
        FLOWER_KEYWORDS.put("lan", "lan");
        FLOWER_KEYWORDS.put("sen", "sen");
        FLOWER_KEYWORDS.put("ly", "ly");
        FLOWER_KEYWORDS.put("trang", "trắng");
        FLOWER_KEYWORDS.put("vang", "vàng");
        FLOWER_KEYWORDS.put("xanh", "xanh");
        FLOWER_KEYWORDS.put("tim", "tím");
        FLOWER_KEYWORDS.put("do", "đỏ");
    }

    static List<String> extractKeywords(String text) {
        // Loại các cụm dễ gây nhầm: "tìm hoa" (tìm = động từ, không phải màu tím), "lần đầu" (không phải hoa lan).
        String cleaned = (" " + text + " ")
                .replace(" tim hoa ", " hoa ")
                .replace(" tim cho ", " ")
                .replace(" tim giup ", " ")
                .replace(" tim minh ", " ")
                .replace(" lan dau ", " ")
                .replace(" mot lan ", " ");
        List<String> found = new ArrayList<>();
        for (String keyword : FLOWER_KEYWORDS.keySet()) {
            if (containsPhrase(cleaned, keyword)) found.add(keyword);
        }
        return found;
    }

    private static String keywordLabels(List<String> keywords) {
        List<String> labels = new ArrayList<>();
        for (String keyword : keywords) labels.add(FLOWER_KEYWORDS.getOrDefault(keyword, keyword));
        return String.join(" ", labels);
    }

    // ------------------------------------------------------------------ Ngân sách

    // Một số tiền: "500", "1.5", "1,5", "500.000" kèm đơn vị tùy chọn k/nghin/ngan/trieu/tr.
    private static final String NUM = "(\\d{1,3}(?:\\.\\d{3})+|\\d+(?:[.,]\\d+)?)";
    private static final String UNIT = "(trieu|nghin|ngan|k|tr)?";
    private static final Pattern RANGE_TU = Pattern.compile(
            "\\btu\\s+" + NUM + "\\s*" + UNIT + "\\s+(?:den|toi)\\s+" + NUM + "\\s*" + UNIT + "\\b");
    private static final Pattern RANGE = Pattern.compile(
            NUM + "\\s*" + UNIT + "\\s*(?:-|den|toi)\\s*" + NUM + "\\s*" + UNIT + "\\b");
    private static final Pattern MAX = Pattern.compile(
            "\\b(?:duoi|toi da|khong qua|nho hon|be hon)\\s+" + NUM + "\\s*" + UNIT + "\\b"
                    + "|" + NUM + "\\s*" + UNIT + "\\s+do lai\\b");
    private static final Pattern APPROX = Pattern.compile(
            "\\b(?:khoang|tam|xap xi|gan)\\s+" + NUM + "\\s*" + UNIT + "\\b");
    private static final Pattern MIN = Pattern.compile(
            "\\b(?:tren|tu|it nhat|lon hon)\\s+" + NUM + "\\s*" + UNIT + "\\b"
                    + "|" + NUM + "\\s*" + UNIT + "\\s+tro len\\b");
    private static final Pattern BARE = Pattern.compile(NUM + "\\s*" + UNIT + "\\b");

    /**
     * Đọc ngân sách từ tin nhắn đã bỏ dấu. Thứ tự: khoảng "từ X đến Y" / "X-Y" trước,
     * rồi "dưới/tối đa X", "khoảng/tầm X" (±30%), "trên/từ X" (chữ "từ" chỉ là mốc dưới
     * khi đứng ngay trước số tiền, nên "tư vấn" không bị nhầm), cuối cùng là số tiền đứng một mình
     * như "500k", "1.5 triệu", "500.000" hiểu là tối đa X. Trả null nếu không nêu tiền.
     */
    static Budget parseBudget(String text) {
        Matcher m = RANGE_TU.matcher(text);
        if (m.find()) {
            Budget b = rangeBudget(m.group(1), m.group(2), m.group(3), m.group(4));
            if (b != null) return b;
        }
        m = RANGE.matcher(text);
        if (m.find()) {
            Budget b = rangeBudget(m.group(1), m.group(2), m.group(3), m.group(4));
            if (b != null) return b;
        }
        m = MAX.matcher(text);
        if (m.find()) {
            double value = amount(firstGroup(m, 1, 3), firstGroup(m, 2, 4), null);
            if (value > 0) {
                Budget b = new Budget();
                b.max = value;
                b.label = "dưới " + API.vnd(value);
                return b;
            }
        }
        m = APPROX.matcher(text);
        if (m.find()) {
            double value = amount(m.group(1), m.group(2), null);
            if (value > 0) {
                Budget b = new Budget();
                b.target = value;
                b.min = value * 0.7;
                b.max = value * 1.3;
                b.label = "khoảng " + API.vnd(value);
                return b;
            }
        }
        m = MIN.matcher(text);
        if (m.find()) {
            double value = amount(firstGroup(m, 1, 3), firstGroup(m, 2, 4), null);
            if (value > 0) {
                Budget b = new Budget();
                b.min = value;
                b.label = "từ " + API.vnd(value) + " trở lên";
                return b;
            }
        }
        m = BARE.matcher(text);
        while (m.find()) {
            double value = amount(m.group(1), m.group(2), null);
            if (value > 0) {
                Budget b = new Budget();
                b.max = value;
                b.label = "tối đa " + API.vnd(value);
                return b;
            }
        }
        return null;
    }

    private static Budget rangeBudget(String num1, String unit1, String num2, String unit2) {
        // "300-500k" / "từ 1 đến 2 triệu": số đầu mượn đơn vị của số sau (và ngược lại).
        double a = amount(num1, unit1, unit2);
        double b = amount(num2, unit2, unit1);
        if (a <= 0 || b <= 0) return null;
        Budget budget = new Budget();
        budget.min = Math.min(a, b);
        budget.max = Math.max(a, b);
        budget.label = "từ " + API.vnd(budget.min) + " đến " + API.vnd(budget.max);
        return budget;
    }

    private static String firstGroup(Matcher m, int first, int second) {
        return m.group(first) != null ? m.group(first) : m.group(second);
    }

    /**
     * Đổi một số tiền thành đồng; trả -1 nếu không hợp lệ.
     * Số không đơn vị chỉ nhận khi đủ lớn ("500000", "500.000") để tránh nhầm ngày "8/3", "20/10"
     * hay số lượng hoa; số quá lớn (như số điện thoại) cũng bị loại.
     */
    private static double amount(String num, String unit, String inheritUnit) {
        if (num == null) return -1;
        String effectiveUnit = unit != null ? unit : inheritUnit;
        double value;
        if (effectiveUnit == null && num.matches("\\d{1,3}(\\.\\d{3})+")) {
            value = Double.parseDouble(num.replace(".", "")); // 500.000 -> 500000
        } else {
            value = Double.parseDouble(num.replace(',', '.')); // 1,5 triệu -> 1.5
            if (effectiveUnit != null) {
                value *= switch (effectiveUnit) {
                    case "trieu", "tr" -> 1_000_000;
                    default -> 1_000; // k, nghin, ngan
                };
            }
        }
        if (value > 100_000_000) return -1;
        if (effectiveUnit == null && value < 10_000) return -1;
        if (effectiveUnit != null && value < 1_000) return -1;
        return value;
    }

    // ------------------------------------------------------------------ Chuẩn hóa văn bản

    /** Bỏ dấu tiếng Việt, viết thường, giữ lại chữ/số và các ký tự cần cho tiền, ngày, khoảng giá. */
    static String normalize(String raw) {
        if (raw == null) return "";
        String s = raw.toLowerCase().replace('đ', 'd');
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        s = s.replaceAll("[^a-z0-9/.,\\-\\s]", " ");
        // Dấu câu dính vào chữ ("chào,", "sinh-nhật") thành khoảng trắng để khớp cụm từ;
        // dấu nằm giữa hai số ("1,5 triệu", "300-500k", "20/11") thì giữ nguyên.
        s = s.replaceAll("(?<!\\d)[.,](?!\\d)", " ")
                .replaceAll("(?<!\\d)-|-(?!\\d)", " ");
        return s.replaceAll("\\s+", " ").trim();
    }

    /** Kiểm tra cụm từ xuất hiện nguyên vẹn (có ranh giới từ), tránh "me" khớp trong "mau"... */
    static boolean containsPhrase(String text, String phrase) {
        return (" " + text + " ").contains(" " + phrase + " ");
    }

    private static boolean anyPhrase(String text, String... phrases) {
        for (String phrase : phrases) {
            if (containsPhrase(text, phrase)) return true;
        }
        return false;
    }
}
