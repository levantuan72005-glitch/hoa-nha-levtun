<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="admin-panel">
    <div class="admin-toolbar"><h2>${product.id > 0 ? 'Sửa sản phẩm' : 'Thêm sản phẩm'}</h2></div>
    <form class="admin-form" method="post" action="${ctx}/admin/products" enctype="multipart/form-data">
        <input type="hidden" name="action" value="save"/>
        <input type="hidden" name="id" value="${product.id}"/>
        <div class="row">
            <div class="col-md-8 form-group">
                <label for="name">Tên sản phẩm *</label>
                <input class="form-control" id="name" name="name" maxlength="200" required
                       value="<c:out value="${product.name}"/>"/>
            </div>
            <div class="col-md-4 form-group">
                <label for="sku">SKU (để trống sẽ tự sinh HX-xxx)</label>
                <input class="form-control" id="sku" name="sku" maxlength="50"
                       value="<c:out value="${product.sku}"/>"/>
            </div>
            <div class="col-md-4 form-group">
                <label for="categoryId">Danh mục *</label>
                <select class="form-select" id="categoryId" name="categoryId" required>
                    <option value="">-- Chọn danh mục --</option>
                    <c:forEach items="${categories}" var="c">
                        <option value="${c.id}" ${c.id == product.idCategory ? 'selected' : ''}><c:out value="${c.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-4 form-group">
                <label for="price">Giá bán (VNĐ) *</label>
                <input class="form-control" id="price" name="price" type="number" min="0" step="1000" required
                       value="${product.price > 0 ? product.price.longValue() : ''}"/>
            </div>
            <div class="col-md-4 form-group">
                <label for="oldPrice">Giá gốc (VNĐ, để trống nếu không giảm)</label>
                <input class="form-control" id="oldPrice" name="oldPrice" type="number" min="0" step="1000"
                       value="${product.oldPrice > 0 ? product.oldPrice.longValue() : ''}"/>
            </div>
            <div class="col-md-4 form-group">
                <label for="quantity">Tồn kho *</label>
                <input class="form-control" id="quantity" name="quantity" type="number" min="0" required
                       value="${product.quantity}"/>
            </div>
            <div class="col-md-4 form-group">
                <div class="admin-check">
                    <input class="form-check-input" id="status" name="status" type="checkbox" value="1"
                           ${product.status ? 'checked' : ''}/>
                    <label for="status">Đang bán</label>
                </div>
            </div>
            <div class="col-12 form-group">
                <label for="description">Mô tả</label>
                <textarea class="form-control" id="description" name="description" rows="4"
                          maxlength="2000"><c:out value="${product.description}"/></textarea>
            </div>
            <div class="col-md-6 form-group">
                <label for="image">Ảnh chính (tải lên mới)</label>
                <input class="form-control" id="image" name="image" type="file" accept="image/*"/>
                <c:if test="${not empty product.image}">
                    <div class="mt-2">
                        <img class="admin-thumb" alt="" src="${ctx}/assets/images/<c:out value="${product.image}"/>"
                             onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"/>
                        <span class="text-muted small"><c:out value="${product.image}"/></span>
                    </div>
                </c:if>
            </div>
            <div class="col-md-6 form-group">
                <label for="imageBack">Ảnh mặt sau (tải lên mới)</label>
                <input class="form-control" id="imageBack" name="imageBack" type="file" accept="image/*"/>
                <c:if test="${not empty product.imageBack}">
                    <div class="mt-2">
                        <img class="admin-thumb" alt="" src="${ctx}/assets/images/<c:out value="${product.imageBack}"/>"
                             onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"/>
                        <span class="text-muted small"><c:out value="${product.imageBack}"/></span>
                    </div>
                </c:if>
            </div>
            <div class="col-md-6 form-group">
                <label for="imageName">Hoặc tên file ảnh chính sẵn có</label>
                <input class="form-control" id="imageName" name="imageName" maxlength="255"
                       value="<c:out value="${product.image}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label for="imageBackName">Hoặc tên file ảnh mặt sau sẵn có</label>
                <input class="form-control" id="imageBackName" name="imageBackName" maxlength="255"
                       value="<c:out value="${product.imageBack}"/>"/>
            </div>
        </div>

        <h3 class="h5 mt-4">Biến thể kích thước (Nhỏ / Vừa / Lớn)</h3>
        <p class="text-muted small">Để trống tên để bỏ qua dòng. Xóa dòng biến thể cũ sẽ xóa biến thể đó khỏi sản phẩm.</p>
        <div class="admin-table-wrap">
            <table class="admin-table">
                <thead>
                <tr><th>Tên biến thể</th><th>SKU</th><th>Giá bán</th><th>Giá gốc</th><th>Tồn kho</th><th></th></tr>
                </thead>
                <tbody id="variantRows">
                <c:forEach items="${variants}" var="v">
                    <tr>
                        <td>
                            <input type="hidden" name="variantId" value="${v.id}"/>
                            <input class="form-control" name="variantName" maxlength="100" value="<c:out value="${v.name}"/>"/>
                        </td>
                        <td><input class="form-control" name="variantSku" maxlength="50" value="<c:out value="${v.sku}"/>"/></td>
                        <td><input class="form-control" name="variantPrice" type="number" min="0" step="1000"
                                   value="${v.price > 0 ? v.price.longValue() : ''}"/></td>
                        <td><input class="form-control" name="variantOldPrice" type="number" min="0" step="1000"
                                   value="${v.oldPrice > 0 ? v.oldPrice.longValue() : ''}"/></td>
                        <td><input class="form-control" name="variantQuantity" type="number" min="0" value="${v.quantity}"/></td>
                        <td class="admin-actions">
                            <button type="button" class="admin-btn admin-btn-danger admin-btn-sm js-remove-variant">Xóa dòng</button>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <template id="variantRowTemplate">
            <tr>
                <td>
                    <input type="hidden" name="variantId" value="0"/>
                    <input class="form-control" name="variantName" maxlength="100" placeholder="Ví dụ: Vừa"/>
                </td>
                <td><input class="form-control" name="variantSku" maxlength="50" placeholder="HX-001-V"/></td>
                <td><input class="form-control" name="variantPrice" type="number" min="0" step="1000"/></td>
                <td><input class="form-control" name="variantOldPrice" type="number" min="0" step="1000"/></td>
                <td><input class="form-control" name="variantQuantity" type="number" min="0" value="0"/></td>
                <td class="admin-actions">
                    <button type="button" class="admin-btn admin-btn-danger admin-btn-sm js-remove-variant">Xóa dòng</button>
                </td>
            </tr>
        </template>
        <button type="button" class="admin-btn admin-btn-outline mt-2" id="addVariantRow">+ Thêm biến thể</button>

        <div class="admin-form-actions">
            <button class="admin-btn" type="submit">Lưu sản phẩm</button>
            <a class="admin-btn admin-btn-outline" href="${ctx}/admin/products">Quay lại</a>
        </div>
    </form>
</section>
