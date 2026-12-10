<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">
    <div class="admin-toolbar"><h2>${item.id > 0 ? 'Sửa danh mục' : 'Thêm danh mục'}</h2></div>
    <form class="admin-form" method="post" action="${ctx}/admin/categories">
        <input type="hidden" name="action" value="save"/>
        <input type="hidden" name="id" value="${item.id}"/>
        <div class="row">
            <div class="col-md-6 form-group">
                <label for="name">Tên danh mục *</label>
                <input class="form-control" id="name" name="name" maxlength="100" required
                       value="<c:out value="${item.name}"/>"/>
            </div>
        </div>
        <div class="admin-form-actions">
            <button class="admin-btn" type="submit">Lưu danh mục</button>
            <a class="admin-btn admin-btn-outline" href="${ctx}/admin/categories">Quay lại</a>
        </div>
    </form>
</section>
