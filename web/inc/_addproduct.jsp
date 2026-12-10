<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container py-4" style="max-width:720px">
    <div class="fs-block-title">
        <h2>Thêm sản phẩm hoa</h2>
        <a href="${ctx}/products">&lsaquo; Về cửa hàng</a>
    </div>
    <div class="fs-panel">
        <c:if test="${not empty error_product}">
            <div class="alert alert-danger"><c:out value="${error_product}"/></div>
        </c:if>
        <form action="${ctx}/addproduct" method="post" enctype="multipart/form-data">
            <div class="mb-3">
                <label class="form-label" for="name">Tên sản phẩm</label>
                <input type="text" class="form-control" id="name" name="name" maxlength="200" required value="<c:out value="${p_name}"/>"/>
            </div>
            <div class="mb-3">
                <label class="form-label" for="description">Mô tả</label>
                <textarea class="form-control" id="description" name="description" rows="3" maxlength="2000" placeholder="Mô tả ngắn về sản phẩm..."><c:out value="${p_description}"/></textarea>
            </div>
            <div class="mb-3">
                <label class="form-label" for="id_category">Danh mục</label>
                <select class="form-select" id="id_category" name="id_category" required>
                    <option value="">-- Chọn danh mục --</option>
                    <c:forEach items="${lstCategory}" var="cat">
                        <option value="${cat.id}" ${p_category == cat.id ? "selected" : ""}><c:out value="${cat.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="row">
                <div class="col-md-4 mb-3">
                    <label class="form-label" for="price">Giá bán (₫)</label>
                    <input type="number" class="form-control" id="price" name="price" min="0" step="1000" required value="<c:out value="${p_price}"/>"/>
                </div>
                <div class="col-md-4 mb-3">
                    <label class="form-label" for="old_price">Giá gốc (nếu giảm giá)</label>
                    <input type="number" class="form-control" id="old_price" name="old_price" min="0" step="1000" value="<c:out value="${p_old_price}"/>"/>
                </div>
                <div class="col-md-4 mb-3">
                    <label class="form-label" for="quantity">Số lượng</label>
                    <input type="number" class="form-control" id="quantity" name="quantity" min="0" step="1" required value="<c:out value="${p_quantity}"/>"/>
                </div>
            </div>
            <div class="mb-3">
                <label class="form-label" for="image">Ảnh (png, jpg, gif, webp - tối đa 5 MB)</label>
                <input type="file" class="form-control" id="image" name="image" accept=".png,.jpg,.jpeg,.gif,.webp,image/*" required/>
                <img id="preview" alt="Xem trước" class="mt-2 border rounded" style="display:none;max-width:200px;max-height:200px;object-fit:contain"/>
            </div>
            <div class="form-check mb-4">
                <input class="form-check-input" type="checkbox" id="status" name="status" ${empty error_product or p_status ? "checked" : ""}/>
                <label class="form-check-label" for="status">Đang bán (hiển thị trên cửa hàng)</label>
            </div>
            <button type="submit" class="fs-btn px-4 py-2">Thêm sản phẩm</button>
        </form>
    </div>
</section>
<script>
    document.getElementById("image").addEventListener("change", function () {
        var img = document.getElementById("preview");
        var file = this.files && this.files[0];
        if (file && file.type.indexOf("image/") === 0) {
            img.src = URL.createObjectURL(file);
            img.style.display = "block";
        } else {
            img.removeAttribute("src");
            img.style.display = "none";
        }
    });
</script>
