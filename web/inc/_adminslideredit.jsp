<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">
    <div class="admin-toolbar"><h2>${item.id > 0 ? 'Sửa banner' : 'Thêm banner'}</h2></div>
    <form class="admin-form" method="post" action="${ctx}/admin/sliders" enctype="multipart/form-data">
        <input type="hidden" name="action" value="save"/>
        <input type="hidden" name="id" value="${item.id}"/>
        <div class="row">
            <div class="col-md-6 form-group">
                <label for="title">Tiêu đề *</label>
                <input class="form-control" id="title" name="title" maxlength="200" required
                       value="<c:out value="${item.title}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label for="link">Đường dẫn khi bấm (ví dụ: products?category=1)</label>
                <input class="form-control" id="link" name="link" maxlength="255"
                       value="<c:out value="${item.link}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label for="imageFile">Ảnh banner (tải lên mới)</label>
                <input class="form-control" id="imageFile" name="imageFile" type="file" accept="image/*"/>
                <c:if test="${not empty item.image}">
                    <div class="mt-2"><img class="admin-thumb-wide" alt=""
                         src="${ctx}/assets/banners/<c:out value="${item.image}"/>"
                         onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"/></div>
                </c:if>
            </div>
            <div class="col-md-6 form-group">
                <label for="imageName">Hoặc tên file ảnh sẵn có trong assets/banners</label>
                <input class="form-control" id="imageName" name="imageName" maxlength="255"
                       value="<c:out value="${item.image}"/>"/>
            </div>
            <div class="col-md-3 form-group">
                <label for="sortOrder">Thứ tự hiển thị</label>
                <input class="form-control" id="sortOrder" name="sortOrder" type="number" value="${item.sortOrder}"/>
            </div>
            <div class="col-md-3 form-group">
                <div class="admin-check">
                    <input class="form-check-input" id="status" name="status" type="checkbox" value="1"
                           ${item.status ? 'checked' : ''}/>
                    <label for="status">Đang hiển thị</label>
                </div>
            </div>
        </div>
        <div class="admin-form-actions">
            <button class="admin-btn" type="submit">Lưu banner</button>
            <a class="admin-btn admin-btn-outline" href="${ctx}/admin/sliders">Quay lại</a>
        </div>
    </form>
</section>
