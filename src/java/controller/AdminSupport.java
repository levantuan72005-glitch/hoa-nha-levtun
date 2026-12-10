package controller;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

/** Hàm dùng chung cho các servlet quản trị: flash, phân trang, đọc tham số, lưu ảnh upload. */
final class AdminSupport {

    static final int PAGE_SIZE = 10;
    private static final List<String> EXTENSIONS = List.of("png", "jpg", "jpeg", "gif", "webp");

    private AdminSupport() { }

    static void flash(HttpSession session, String message, String type) {
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
    }

    static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    static int parseInt(String s, int def) {
        try {
            return Integer.parseInt(trim(s));
        } catch (Exception e) {
            return def;
        }
    }

    static double parseDouble(String s, double def) {
        try {
            double d = Double.parseDouble(trim(s).replace(".", "").replace(",", "."));
            return Double.isNaN(d) || Double.isInfinite(d) ? def : d;
        } catch (Exception e) {
            return def;
        }
    }

    static boolean checked(HttpServletRequest request, String name) {
        String v = request.getParameter(name);
        return v != null && (v.equals("1") || v.equalsIgnoreCase("on") || v.equalsIgnoreCase("true"));
    }

    static boolean contains(String haystack, String needleLower) {
        return haystack != null && haystack.toLowerCase(Locale.ROOT).contains(needleLower);
    }

    /** Cắt danh sách theo trang hiện tại và gắn page/totalPages/totalCount vào request. */
    static <T> List<T> paginate(HttpServletRequest request, List<T> all) {
        int total = all.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE));
        int page = parseInt(request.getParameter("page"), 1);
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int from = (page - 1) * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, total);
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalCount", total);
        return all.subList(from, to);
    }

    /**
     * Lưu ảnh upload vào /assets/&lt;subdir&gt; (đồng thời chép về thư mục nguồn khi chạy từ NetBeans),
     * trả về tên file đã lưu hoặc null nếu file không hợp lệ / không lưu được.
     */
    static String saveImage(ServletContext context, Part part, String subdir) {
        if (part == null || part.getSize() == 0) return null;
        String submitted = part.getSubmittedFileName();
        if (submitted == null) return null;
        String base = submitted.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1);
        int dot = base.lastIndexOf('.');
        if (dot <= 0) return null;
        String ext = base.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!EXTENSIONS.contains(ext)) return null;
        String stem = base.substring(0, dot).replaceAll("[^A-Za-z0-9._-]", "_");
        if (stem.isEmpty()) stem = "image";

        String dirPath = context.getRealPath("/assets/" + subdir);
        if (dirPath == null) return null;
        File dir = new File(dirPath);
        if (!dir.isDirectory() && !dir.mkdirs()) return null;
        File sourceDir = findSourceDir(dir, subdir);

        String fileName = stem + "." + ext;
        if (new File(dir, fileName).exists() || (sourceDir != null && new File(sourceDir, fileName).exists())) {
            fileName = stem + "_" + System.currentTimeMillis() + "." + ext; // không ghi đè ảnh cũ
        }
        File target = new File(dir, fileName);
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            System.getLogger(AdminSupport.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            return null;
        }
        if (sourceDir != null) { // chép thêm vào thư mục nguồn để Clean & Build không làm mất ảnh
            try {
                Files.copy(target.toPath(), new File(sourceDir, fileName).toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                System.getLogger(AdminSupport.class.getName()).log(System.Logger.Level.WARNING, (String) null, ex);
            }
        }
        return fileName;
    }

    /** Khi chạy từ NetBeans (&lt;project&gt;/build/web/assets/...) trả về &lt;project&gt;/web/assets/&lt;subdir&gt;. */
    private static File findSourceDir(File deployedDir, String subdir) {
        File assetsDir = deployedDir.getParentFile();
        File webDir = assetsDir == null ? null : assetsDir.getParentFile();
        if (webDir == null || !"web".equals(webDir.getName()) || webDir.getParentFile() == null
                || !"build".equals(webDir.getParentFile().getName())) {
            return null;
        }
        File projectDir = webDir.getParentFile().getParentFile();
        if (projectDir == null) return null;
        File src = new File(projectDir, "web/assets/" + subdir);
        return src.isDirectory() ? src : null;
    }
}
