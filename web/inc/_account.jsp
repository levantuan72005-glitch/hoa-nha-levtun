<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<c:set var="activeTab" value="${empty tab ? 'info' : tab}"/>
<section class="container fs-inner-page fs-account-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Tài khoản</span>
    </nav>
    <h1 class="fs-account-heading">Tài khoản của bạn</h1>

    <div class="fs-account-layout">
        <aside class="fs-account-sidebar">
            <p class="fs-account-hello">Xin chào, <strong><c:out value="${sessionScope.username}"/></strong></p>
            <a class="fs-account-link ${activeTab == 'info' ? 'active' : ''}" href="${ctx}/account?tab=info">Thông tin tài khoản</a>
            <a class="fs-account-link ${activeTab == 'orders' ? 'active' : ''}" href="${ctx}/account?tab=orders">Đơn hàng của bạn</a>
            <a class="fs-account-link ${activeTab == 'password' ? 'active' : ''}" href="${ctx}/account?tab=password">Đổi mật khẩu</a>
            <a class="fs-account-link ${activeTab == 'addresses' ? 'active' : ''}" href="${ctx}/account?tab=addresses">Sổ địa chỉ</a>
            <a class="fs-account-link" href="${ctx}/wishlist">Danh sách yêu thích</a>
            <c:if test="${sessionScope.user.admin}">
                <a class="fs-account-link" href="${ctx}/admin/products">Quản trị</a>
            </c:if>
            <a class="fs-account-link" href="${ctx}/logout">Đăng xuất</a>
        </aside>

        <div class="fs-account-content">
            <c:choose>
                <%-- ============ Thông tin tài khoản ============ --%>
                <c:when test="${activeTab == 'info'}">
                    <h2 class="fs-account-title">Thông tin tài khoản</h2>
                    <c:if test="${not empty error_profile}">
                        <div class="alert alert-danger"><c:out value="${error_profile}"/></div>
                    </c:if>
                    <form action="${ctx}/account" method="post" class="fs-account-form">
                        <input type="hidden" name="action" value="update-profile"/>
                        <div class="fs-field">
                            <label for="pfEmail">Email (không đổi)</label>
                            <input type="email" id="pfEmail" value="<c:out value="${sessionScope.user.email}"/>" disabled/>
                        </div>
                        <div class="fs-field">
                            <label for="pfName">Họ tên <span aria-hidden="true">*</span></label>
                            <input type="text" id="pfName" name="name" maxlength="100" required
                                   value="<c:out value="${empty pf_name ? sessionScope.user.name : pf_name}"/>"/>
                        </div>
                        <div class="fs-field">
                            <label for="pfPhone">Số điện thoại <span aria-hidden="true">*</span></label>
                            <input type="tel" id="pfPhone" name="phone" maxlength="15" required
                                   value="<c:out value="${empty pf_phone ? sessionScope.user.phone : pf_phone}"/>"/>
                        </div>
                        <button type="submit" class="fs-btn">Lưu thông tin</button>
                    </form>
                </c:when>

                <%-- ============ Đơn hàng ============ --%>
                <c:when test="${activeTab == 'orders'}">
                    <h2 class="fs-account-title">Đơn hàng của bạn</h2>
                    <c:choose>
                        <c:when test="${empty orders}">
                            <div class="fs-empty">
                                <p>Bạn chưa có đơn hàng nào.</p>
                                <a class="fs-btn" href="${ctx}/products">Mua sắm ngay</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="table-responsive">
                                <table class="table fs-orders-table">
                                    <thead>
                                        <tr>
                                            <th>Mã đơn</th><th>Ngày đặt</th><th>Người nhận</th>
                                            <th>Thanh toán</th><th>Tổng tiền</th><th>Trạng thái</th><th></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach items="${orders}" var="o">
                                            <tr>
                                                <td>#${o.id}</td>
                                                <td>${fn:substring(o.createdAt, 0, 16)}</td>
                                                <td>
                                                    <c:out value="${o.receiver}"/>
                                                    <c:if test="${not empty o.phone}"><br/><small><c:out value="${o.phone}"/></small></c:if>
                                                </td>
                                                <td>
                                                    <c:out value="${o.qrPayment ? 'QR (demo)' : 'COD'}"/>
                                                    <br/><span class="badge ${o.paid ? 'bg-success' : 'bg-warning text-dark'}">${o.paymentStatusText}</span>
                                                </td>
                                                <td class="fs-orders-total">${o.totalText}</td>
                                                <td><span class="fs-order-status"><c:out value="${o.statusText}"/></span></td>
                                                <td class="text-end fs-orders-actions">
                                                    <c:if test="${o.qrPayable}">
                                                        <a class="fs-btn fs-btn-small" href="${ctx}/payment/qr?orderId=${o.id}">Thanh toán QR</a>
                                                    </c:if>
                                                    <a class="fs-btn-outline fs-btn-small" href="${ctx}/orders?id=${o.id}">Chi tiết</a>
                                                    <c:if test="${o.cancellable}">
                                                        <form action="${ctx}/orders" method="post" class="d-inline m-0"
                                                              data-confirm="Hủy đơn hàng #${o.id}?">
                                                            <input type="hidden" name="action" value="cancel"/>
                                                            <input type="hidden" name="id" value="${o.id}"/>
                                                            <button type="submit" class="fs-btn-outline fs-btn-small fs-btn-danger">Hủy đơn</button>
                                                        </form>
                                                    </c:if>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </c:when>

                <%-- ============ Đổi mật khẩu ============ --%>
                <c:when test="${activeTab == 'password'}">
                    <h2 class="fs-account-title">Đổi mật khẩu</h2>
                    <c:if test="${not empty error_password}">
                        <div class="alert alert-danger"><c:out value="${error_password}"/></div>
                    </c:if>
                    <form action="${ctx}/account" method="post" class="fs-account-form">
                        <input type="hidden" name="action" value="change-password"/>
                        <div class="fs-field">
                            <label for="oldPassword">Mật khẩu hiện tại <span aria-hidden="true">*</span></label>
                            <input type="password" id="oldPassword" name="oldPassword" required autocomplete="current-password"/>
                        </div>
                        <div class="fs-field">
                            <label for="newPassword">Mật khẩu mới (ít nhất 6 ký tự) <span aria-hidden="true">*</span></label>
                            <input type="password" id="newPassword" name="newPassword" minlength="6" required autocomplete="new-password"/>
                        </div>
                        <div class="fs-field">
                            <label for="confirmPassword">Nhập lại mật khẩu mới <span aria-hidden="true">*</span></label>
                            <input type="password" id="confirmPassword" name="confirmPassword" minlength="6" required autocomplete="new-password"/>
                        </div>
                        <button type="submit" class="fs-btn">Đổi mật khẩu</button>
                    </form>
                </c:when>

                <%-- ============ Sổ địa chỉ ============ --%>
                <c:when test="${activeTab == 'addresses'}">
                    <h2 class="fs-account-title">Sổ địa chỉ</h2>
                    <c:if test="${not empty error_address}">
                        <div class="alert alert-danger"><c:out value="${error_address}"/></div>
                    </c:if>

                    <c:if test="${empty addresses}">
                        <p class="fs-account-note">Bạn chưa lưu địa chỉ nào. Thêm địa chỉ bên dưới để thanh toán nhanh hơn.</p>
                    </c:if>
                    <c:forEach items="${addresses}" var="addr">
                        <div class="fs-address-card ${addr.isDefault ? 'is-default' : ''}">
                            <div class="fs-address-head">
                                <strong><c:out value="${addr.receiver}"/></strong>
                                <c:if test="${addr.isDefault}"><span class="fs-address-badge">Mặc định</span></c:if>
                            </div>
                            <p><c:out value="${addr.phone}"/><br/>
                               <c:out value="${addr.address}"/><c:if test="${not empty addr.province}">, <c:out value="${addr.province}"/></c:if></p>
                            <div class="fs-address-actions">
                                <c:if test="${not addr.isDefault}">
                                    <form action="${ctx}/account" method="post" class="m-0">
                                        <input type="hidden" name="action" value="default-address"/>
                                        <input type="hidden" name="addressId" value="${addr.id}"/>
                                        <button type="submit" class="fs-btn-outline fs-btn-small">Đặt làm mặc định</button>
                                    </form>
                                </c:if>
                                <form action="${ctx}/account" method="post" class="m-0"
                                      data-confirm="Xóa địa chỉ này?">
                                    <input type="hidden" name="action" value="delete-address"/>
                                    <input type="hidden" name="addressId" value="${addr.id}"/>
                                    <button type="submit" class="fs-btn-outline fs-btn-small fs-btn-danger">Xóa</button>
                                </form>
                            </div>
                            <details class="fs-address-edit">
                                <summary>Chỉnh sửa địa chỉ</summary>
                                <form action="${ctx}/account" method="post" class="fs-account-form">
                                    <input type="hidden" name="action" value="update-address"/>
                                    <input type="hidden" name="addressId" value="${addr.id}"/>
                                    <div class="fs-field-row">
                                        <div class="fs-field">
                                            <label for="receiver-${addr.id}">Họ tên người nhận</label>
                                            <input type="text" id="receiver-${addr.id}" name="receiver" maxlength="100" required
                                                   value="<c:out value="${addr.receiver}"/>"/>
                                        </div>
                                        <div class="fs-field">
                                            <label for="phone-${addr.id}">Số điện thoại</label>
                                            <input type="tel" id="phone-${addr.id}" name="phone" pattern="[0-9]{9,11}" maxlength="11" required
                                                   value="<c:out value="${addr.phone}"/>"/>
                                        </div>
                                    </div>
                                    <div class="fs-field">
                                        <label for="address-${addr.id}">Địa chỉ</label>
                                        <input type="text" id="address-${addr.id}" name="address" maxlength="255" required
                                               value="<c:out value="${addr.address}"/>"/>
                                    </div>
                                    <div class="fs-field">
                                        <label for="province-${addr.id}">Tỉnh / thành phố</label>
                                        <input type="text" id="province-${addr.id}" name="province" maxlength="100" required
                                               value="<c:out value="${addr.province}"/>"/>
                                    </div>
                                    <label class="fs-check">
                                        <input type="checkbox" name="isDefault" value="1" ${addr.isDefault ? 'checked' : ''}/>
                                        <span class="fs-check-box" aria-hidden="true"></span>
                                        <span>Đặt làm địa chỉ mặc định</span>
                                    </label>
                                    <button type="submit" class="fs-btn">Lưu địa chỉ</button>
                                </form>
                            </details>
                        </div>
                    </c:forEach>

                    <h3 class="fs-account-subtitle">Thêm địa chỉ mới</h3>
                    <form action="${ctx}/account" method="post" class="fs-account-form">
                        <input type="hidden" name="action" value="add-address"/>
                        <div class="fs-field-row">
                            <div class="fs-field">
                                <label for="newReceiver">Họ tên người nhận <span aria-hidden="true">*</span></label>
                                <input type="text" id="newReceiver" name="receiver" maxlength="100" required/>
                            </div>
                            <div class="fs-field">
                                <label for="newPhone">Số điện thoại <span aria-hidden="true">*</span></label>
                                <input type="tel" id="newPhone" name="phone" pattern="[0-9]{9,11}" maxlength="11" required/>
                            </div>
                        </div>
                        <div class="fs-field">
                            <label for="newAddress">Địa chỉ <span aria-hidden="true">*</span></label>
                            <input type="text" id="newAddress" name="address" maxlength="255" required/>
                        </div>
                        <div class="fs-field">
                            <label for="newProvince">Tỉnh / thành phố <span aria-hidden="true">*</span></label>
                            <input type="text" id="newProvince" name="province" maxlength="100" required/>
                        </div>
                        <label class="fs-check">
                            <input type="checkbox" name="isDefault" value="1"/>
                            <span class="fs-check-box" aria-hidden="true"></span>
                            <span>Đặt làm địa chỉ mặc định</span>
                        </label>
                        <button type="submit" class="fs-btn">Thêm địa chỉ</button>
                    </form>
                </c:when>
            </c:choose>
        </div>
    </div>
</section>
