<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<section class="admin-panel">
    <div class="admin-toolbar"><h2>${item.id > 0 ? 'Sửa shipper' : 'Thêm shipper'}</h2></div>
    <form class="admin-form" method="post" action="${ctx}/admin/shippers">
        <input type="hidden" name="action" value="save"/>
        <input type="hidden" name="id" value="${item.id}"/>
        <div class="row">
            <div class="col-md-6 form-group">
                <label for="name">Tên shipper *</label>
                <input class="form-control" id="name" name="name" maxlength="100" required value="<c:out value="${item.name}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label for="phone">Số điện thoại *</label>
                <input class="form-control" id="phone" name="phone" maxlength="15" required value="<c:out value="${item.phone}"/>"/>
            </div>
            <div class="col-md-6 form-group">
                <label for="area">Khu vực giao hàng</label>
                <input class="form-control" id="area" name="area" maxlength="150" value="<c:out value="${item.area}"/>"/>
            </div>
            <div class="col-md-3 form-group">
                <div class="admin-check">
                    <input class="form-check-input" id="status" name="status" type="checkbox" value="1" ${item.status ? 'checked' : ''}/>
                    <label for="status">Đang nhận giao</label>
                </div>
            </div>
        </div>
        <div class="admin-form-actions">
            <button class="admin-btn" type="submit">Lưu shipper</button>
            <a class="admin-btn admin-btn-outline" href="${ctx}/admin/shippers">Quay lại</a>
        </div>
    </form>
</section>
