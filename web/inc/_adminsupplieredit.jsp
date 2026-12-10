<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">
    <div class="admin-toolbar"><h2>${item.id > 0 ? 'Sửa nhà cung cấp' : 'Thêm nhà cung cấp'}</h2></div>
    <form class="admin-form" method="post" action="${ctx}/admin/suppliers">
        <input type="hidden" name="action" value="save"/>
        <input type="hidden" name="id" value="${item.id}"/>
        <div class="row">
            <div class="col-md-6 form-group">
                <label for="name">Tên nhà cung cấp *</label>
                <input class="form-control" id="name" name="name" maxlength="150" required value="<c:out value="${item.name}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label for="phone">Số điện thoại</label>
                <input class="form-control" id="phone" name="phone" maxlength="15" value="<c:out value="${item.phone}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label for="email">Email</label>
                <input class="form-control" id="email" name="email" type="email" maxlength="100" value="<c:out value="${item.email}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label for="address">Địa chỉ</label>
                <input class="form-control" id="address" name="address" maxlength="255" value="<c:out value="${item.address}"/>"/>
            </div>
            <div class="col-md-3 form-group">
                <div class="admin-check">
                    <input class="form-check-input" id="status" name="status" type="checkbox" value="1" ${item.status ? 'checked' : ''}/>
                    <label for="status">Đang hợp tác</label>
                </div>
            </div>
        </div>
        <div class="admin-form-actions">
            <button class="admin-btn" type="submit">Lưu nhà cung cấp</button>
            <a class="admin-btn admin-btn-outline" href="${ctx}/admin/suppliers">Quay lại</a>
        </div>
    </form>
</section>
