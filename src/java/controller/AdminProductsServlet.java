package controller;

import data.dao.Database;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import model.Category;
import model.Product;
import model.ProductVariant;

/**
 * Admin quản lý sản phẩm: /admin/products — danh sách + tìm kiếm + phân trang,
 * thêm/sửa (?action=add|edit&id=) kèm ảnh mặt sau, SKU và các dòng biến thể, xóa/ẩn/hiện. Chỉ admin.
 */
@WebServlet(name = "AdminProductsServlet", urlPatterns = {"/admin/products"})
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 8 * 1024 * 1024)
public class AdminProductsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = AdminSupport.trim(request.getParameter("action"));
        int editId = AdminSupport.parseInt(request.getParameter("edit"), -1); // link cũ ?edit=id
        if ("add".equals(action) || "edit".equals(action) || editId > 0) {
            int id = "edit".equals(action) ? AdminSupport.parseInt(request.getParameter("id"), -1) : editId;
            Product product = new Product(0, 0, "", "", "", 0, 0, 0, true);
            List<ProductVariant> variants = List.of();
            if (id > 0) {
                product = Database.getProductDao().find(id);
                if (product == null) {
                    AdminSupport.flash(request.getSession(), "Không tìm thấy sản phẩm.", "warning");
                    response.sendRedirect(request.getContextPath() + "/admin/products");
                    return;
                }
                variants = Database.getVariantDao().findAllByProduct(id);
            }
            showForm(request, response, product, variants, null);
            return;
        }
        String q = AdminSupport.trim(request.getParameter("q"));
        String needle = q.toLowerCase(Locale.ROOT);
        List<Product> all = Database.getProductDao().findAll().stream()
                .filter(p -> needle.isEmpty() || AdminSupport.contains(p.getName(), needle)
                        || AdminSupport.contains(p.getSku(), needle)
                        || AdminSupport.contains(p.getCategoryName(), needle))
                .toList();
        request.setAttribute("products", AdminSupport.paginate(request, all));
        request.setAttribute("q", q);
        request.setAttribute("activeMenu", "products");
        request.setAttribute("title", "Sản phẩm");
        request.getRequestDispatcher("/views/adminproducts.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        String action = AdminSupport.trim(request.getParameter("action"));
        int id = AdminSupport.parseInt(request.getParameter("id"), -1);
        Product existing = id > 0 ? Database.getProductDao().find(id) : null;

        if ("delete".equals(action) || "hide".equals(action) || "show".equals(action)
                || "toggle-status".equals(action)) {
            if (existing == null) {
                AdminSupport.flash(session, "Không tìm thấy sản phẩm.", "danger");
            } else if ("delete".equals(action)) {
                if (Database.getProductDao().delete(id)) {
                    AdminSupport.flash(session, "Đã xóa sản phẩm \"" + existing.getName() + "\".", "success");
                } else {
                    // Thường do sản phẩm đã có trong đơn hàng (khóa ngoại) -> ẩn thay thế
                    Database.getProductDao().setStatus(id, false);
                    AdminSupport.flash(session, "Sản phẩm đã có trong đơn hàng nên không xóa hẳn được"
                            + " — đã ẩn khỏi cửa hàng thay thế.", "warning");
                }
            } else {
                boolean show = "show".equals(action) || ("toggle-status".equals(action) && !existing.isStatus());
                Database.getProductDao().setStatus(id, show);
                AdminSupport.flash(session, show ? "Đã hiện sản phẩm." : "Đã ẩn sản phẩm khỏi cửa hàng.", "success");
            }
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }

        save(request, response, session, id, existing);
    }

    private void save(HttpServletRequest request, HttpServletResponse response,
                      HttpSession session, int id, Product existing) throws ServletException, IOException {
        String name = AdminSupport.trim(request.getParameter("name"));
        String description = AdminSupport.trim(request.getParameter("description"));
        String sku = AdminSupport.trim(request.getParameter("sku")).toUpperCase(Locale.ROOT);
        int idCategory = AdminSupport.parseInt(firstParam(request, "categoryId", "id_category", "category"), -1);
        double price = AdminSupport.parseDouble(request.getParameter("price"), -1);
        String oldPriceStr = AdminSupport.trim(firstParam(request, "oldPrice", "old_price"));
        double oldPrice = oldPriceStr.isEmpty() ? 0 : AdminSupport.parseDouble(oldPriceStr, -1);
        int quantity = AdminSupport.parseInt(request.getParameter("quantity"), -1);
        boolean status = AdminSupport.checked(request, "status");

        List<ProductVariant> variants = parseVariants(request, Math.max(0, id));
        String error = validateVariants(variants);

        String image = existing == null ? "" : existing.getImage();
        String imageBack = existing == null ? "" : existing.getImageBack();
        String imageNameInput = AdminSupport.trim(request.getParameter("imageName"));
        if (!imageNameInput.isEmpty()) image = fileNameOnly(imageNameInput);
        String imageBackInput = AdminSupport.trim(request.getParameter("imageBackName"));
        if (!imageBackInput.isEmpty()) imageBack = fileNameOnly(imageBackInput);

        if (error == null) {
            try {
                Part imagePart = request.getPart("image");
                if (imagePart != null && imagePart.getSize() > 0) {
                    String saved = AdminSupport.saveImage(getServletContext(), imagePart, "images");
                    if (saved == null) error = "Ảnh chính phải là file png, jpg, gif hoặc webp.";
                    else image = saved;
                }
                if (error == null) {
                    Part backPart = request.getPart("imageBack");
                    if (backPart != null && backPart.getSize() > 0) {
                        String saved = AdminSupport.saveImage(getServletContext(), backPart, "images");
                        if (saved == null) error = "Ảnh mặt sau phải là file png, jpg, gif hoặc webp.";
                        else imageBack = saved;
                    }
                }
            } catch (IllegalStateException ex) {
                error = "Ảnh quá lớn (tối đa 5 MB).";
            }
        }

        if (error == null) {
            if (name.length() < 2 || name.length() > 200) error = "Tên sản phẩm phải từ 2 đến 200 ký tự.";
            else if (!categoryExists(idCategory)) error = "Vui lòng chọn danh mục.";
            else if (sku.length() > 50) error = "SKU tối đa 50 ký tự.";
            else if (price < 0 || price > 1_000_000_000d) error = "Giá bán phải là số không âm.";
            else if (oldPrice < 0 || (oldPrice > 0 && oldPrice <= price)) {
                error = "Giá gốc phải lớn hơn giá bán (hoặc để trống nếu không giảm giá).";
            } else if (quantity < 0 || quantity > 1_000_000) error = "Số lượng phải là số nguyên không âm.";
            else if (description.length() > 2000) error = "Mô tả tối đa 2000 ký tự.";
            else if (image.isEmpty()) error = "Vui lòng chọn ảnh sản phẩm.";
            else if (id > 0 && existing == null) error = "Không tìm thấy sản phẩm.";
        }

        int savedId = id;
        if (error == null) {
            if (id > 0) {
                if (!Database.getProductDao().updateFull(id, idCategory, image, imageBack, sku,
                        name, description, price, oldPrice, quantity, status)) {
                    error = "Không lưu được sản phẩm (SKU có thể đã trùng với sản phẩm khác).";
                }
            } else {
                savedId = Database.getProductDao().insertFull(idCategory, image, imageBack, sku,
                        name, description, price, oldPrice, quantity, status);
                if (savedId <= 0) error = "Không lưu được sản phẩm (SKU có thể đã trùng với sản phẩm khác).";
            }
        }
        if (error == null && !Database.getVariantDao().replaceForProduct(savedId, variants)) {
            error = "Sản phẩm đã lưu nhưng biến thể chưa lưu được (SKU biến thể có thể đã trùng).";
            Product saved = Database.getProductDao().find(savedId);
            showForm(request, response, saved != null ? saved
                    : new Product(savedId, idCategory, image, name, description, price, oldPrice, quantity, status,
                            "", imageBack, sku, !variants.isEmpty()), variants, error);
            return;
        }
        if (error != null) {
            showForm(request, response,
                    new Product(Math.max(0, id), Math.max(0, idCategory), image, name, description,
                            Math.max(0, price), Math.max(0, oldPrice), Math.max(0, quantity), status,
                            "", imageBack, sku, !variants.isEmpty()),
                    variants, error);
            return;
        }
        AdminSupport.flash(session, id > 0 ? "Đã cập nhật sản phẩm \"" + name + "\"."
                : "Đã thêm sản phẩm \"" + name + "\".", "success");
        response.sendRedirect(request.getContextPath() + "/admin/products");
    }

    /** Đọc các dòng biến thể từ form; dòng bỏ trống tên sẽ bị bỏ qua (xóa biến thể cũ tương ứng). */
    private List<ProductVariant> parseVariants(HttpServletRequest request, int productId) {
        String[] ids = paramValues(request, "variantId");
        String[] names = paramValues(request, "variantName");
        String[] skus = paramValues(request, "variantSku");
        String[] prices = paramValues(request, "variantPrice");
        String[] oldPrices = paramValues(request, "variantOldPrice");
        String[] quantities = paramValues(request, "variantQuantity");
        List<ProductVariant> list = new ArrayList<>();
        if (names == null) return list;
        for (int i = 0; i < names.length; i++) {
            String vName = AdminSupport.trim(names[i]);
            if (vName.isEmpty()) continue;
            int vId = ids != null && i < ids.length ? AdminSupport.parseInt(ids[i], 0) : 0;
            String vSku = skus != null && i < skus.length
                    ? AdminSupport.trim(skus[i]).toUpperCase(Locale.ROOT) : "";
            double vPrice = prices != null && i < prices.length
                    ? AdminSupport.parseDouble(prices[i], -1) : -1;
            String vOldStr = oldPrices != null && i < oldPrices.length ? AdminSupport.trim(oldPrices[i]) : "";
            double vOld = vOldStr.isEmpty() ? 0 : AdminSupport.parseDouble(vOldStr, -1);
            int vQty = quantities != null && i < quantities.length
                    ? AdminSupport.parseInt(quantities[i], -1) : -1;
            list.add(new ProductVariant(Math.max(0, vId), productId, vName, vSku, vPrice, vOld, vQty, true));
        }
        return list;
    }

    private String validateVariants(List<ProductVariant> variants) {
        Set<String> seenSku = new HashSet<>();
        for (ProductVariant v : variants) {
            if (v.getName().length() > 100) return "Tên biến thể tối đa 100 ký tự.";
            if (v.getSku().isEmpty() || v.getSku().length() > 50) {
                return "Biến thể \"" + v.getName() + "\" cần SKU (tối đa 50 ký tự).";
            }
            if (!seenSku.add(v.getSku())) return "SKU biến thể \"" + v.getSku() + "\" bị trùng trong form.";
            if (v.getPrice() < 0) return "Giá biến thể \"" + v.getName() + "\" phải là số không âm.";
            if (v.getOldPrice() < 0 || (v.getOldPrice() > 0 && v.getOldPrice() <= v.getPrice())) {
                return "Giá gốc biến thể \"" + v.getName() + "\" phải lớn hơn giá bán hoặc để trống.";
            }
            if (v.getQuantity() < 0) return "Tồn kho biến thể \"" + v.getName() + "\" phải là số nguyên không âm.";
        }
        return null;
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response,
                          Product product, List<ProductVariant> variants, String error)
            throws ServletException, IOException {
        request.setAttribute("product", product);
        request.setAttribute("variants", variants);
        request.setAttribute("categories", Database.getCategoryDao().findAll());
        if (error != null) {
            request.setAttribute("error", error);
            request.setAttribute("error_product", error);
        }
        // Thuộc tính p_* giữ tương thích với form cũ
        request.setAttribute("p_id", product.getId());
        request.setAttribute("p_name", product.getName());
        request.setAttribute("p_description", product.getDescription());
        request.setAttribute("p_category", product.getIdCategory());
        request.setAttribute("p_price", product.getPrice() > 0 ? String.valueOf((long) product.getPrice()) : "");
        request.setAttribute("p_old_price", product.getOldPrice() > 0 ? String.valueOf((long) product.getOldPrice()) : "");
        request.setAttribute("p_quantity", product.getQuantity());
        request.setAttribute("p_status", product.isStatus());
        request.setAttribute("p_image", product.getImage());
        request.setAttribute("activeMenu", "products");
        request.setAttribute("title", product.getId() > 0 ? "Sửa sản phẩm" : "Thêm sản phẩm");
        request.getRequestDispatcher("/views/adminproductedit.jsp").forward(request, response);
    }

    private boolean categoryExists(int id) {
        for (Category c : Database.getCategoryDao().findAll()) if (c.getId() == id) return true;
        return false;
    }

    /** Chấp nhận cả name="variantId" lẫn name="variantId[]" trong form. */
    private static String[] paramValues(HttpServletRequest request, String name) {
        String[] values = request.getParameterValues(name);
        return values != null ? values : request.getParameterValues(name + "[]");
    }

    private static String firstParam(HttpServletRequest request, String... names) {
        for (String name : names) {
            String v = request.getParameter(name);
            if (v != null && !v.isBlank()) return v;
        }
        return "";
    }

    private static String fileNameOnly(String value) {
        String v = value.replace('\\', '/');
        return v.contains("/") ? v.substring(v.lastIndexOf('/') + 1) : v;
    }
}
