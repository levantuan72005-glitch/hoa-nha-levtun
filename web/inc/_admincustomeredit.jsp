<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">
    <div class="admin-toolbar"><h2>Sửa khách hàng</h2></div>
    <form class="admin-form" method="post" action="${ctx}/admin/customers">
        <input type="hidden" name="action" value="save"/>
        <input type="hidden" name="id" value="${item.id}"/>
        <div class="row">
            <div class="col-md-6 form-group">
                <label for="name">Họ tên *</label>
                <input class="form-control" id="name" name="name" maxlength="100" required value="<c:out value="${item.name}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label>Email</label>
                <input class="form-control" value="<c:out value="${item.email}"/>" disabled/>
            </div>
            <div class="col-md-6 form-group">
                <label for="phone">Số điện thoại *</label>
                <input class="form-control" id="phone" name="phone" maxlength="15" required value="<c:out value="${item.phone}"/>"/>
            </div>
            <div class="col-md-3 form-group">
                <div class="admin-check">
                    <input class="form-check-input" id="status" name="status" type="checkbox" value="1" ${item.active ? 'checked' : ''}/>
                    <label for="status">Tài khoản hoạt động (bỏ chọn để khóa)</label>
                </div>
            </div>
        </div>
        <div class="admin-form-actions">
            <button class="admin-btn" type="submit">Lưu khách hàng</button>
            <a class="admin-btn admin-btn-outline" href="${ctx}/admin/customers">Quay lại</a>
        </div>
    </form>
</section>
