<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="fs" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span><span>Kết quả tìm kiếm</span>
    </nav>
    <div class="fs-page-head">
        <h1>Kết quả tìm kiếm</h1>
        <c:if test="${not empty q}"><p>Từ khóa: <strong><c:out value="${q}"/></strong> &mdash; ${totalCount} sản phẩm</p></c:if>
    </div>
    <c:choose>
        <c:when test="${empty lstProduct}">
            <div class="fs-empty">
                <p>Không tìm thấy sản phẩm nào với từ khóa trên.</p>
                <a class="fs-btn" href="${ctx}/products">Xem tất cả sản phẩm</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach items="${lstProduct}" var="p">
                    <div class="col-6 col-md-4 col-xl-3"><fs:productCard product="${p}"/></div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>
