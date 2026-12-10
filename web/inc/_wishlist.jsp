<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="fs" %>
<section class="container py-4">
    <div class="fs-block-title"><h2>Danh sách yêu thích</h2><a href="${ctx}/products">&lsaquo; Tiếp tục mua sắm</a></div>
    <c:choose>
        <c:when test="${empty wishlistProducts}">
            <div class="fs-panel text-center"><p>Chưa có sản phẩm yêu thích nào. Bấm nút trái tim trên thẻ sản phẩm để thêm.</p></div>
        </c:when>
        <c:otherwise>
            <div class="row g-3">
                <c:forEach items="${wishlistProducts}" var="p">
                    <div class="col-6 col-md-4 col-lg-3">
                        <fs:productCard product="${p}"/>
                        <form action="${ctx}/wishlist" method="post" class="m-0 mt-1">
                            <input type="hidden" name="action" value="remove"/>
                            <input type="hidden" name="productId" value="${p.id}"/>
                            <input type="hidden" name="back" value="wishlist"/>
                            <button type="submit" class="fs-btn fs-btn-outline w-100">Xóa khỏi yêu thích</button>
                        </form>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>
