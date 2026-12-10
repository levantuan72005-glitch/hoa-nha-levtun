<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="fs" %>
<section class="container fs-products-page">
    <%-- Banner trượt đầu trang sản phẩm --%>
    <div class="fs-hero fs-products-banner" data-hero aria-label="Ảnh hoa nổi bật">
        <div class="fs-hero-viewport">
            <div class="fs-hero-track" data-hero-track>
                <c:choose>
                    <c:when test="${not empty sliders}">
                        <c:forEach items="${sliders}" var="slider">
                            <div class="fs-hero-slide" data-hero-slide>
                                <img src="${ctx}/assets/banners/<c:out value="${slider.image}"/>"
                                     onerror="this.onerror=null;this.src='${ctx}/assets/banners/wide1.jpg';"
                                     alt="<c:out value="${slider.title}"/>"/>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="fs-hero-slide" data-hero-slide>
                            <img src="${ctx}/assets/banners/wide1.jpg" alt="Hoa tươi tại Hoa nhà LevTun"/>
                        </div>
                        <div class="fs-hero-slide" data-hero-slide>
                            <img src="${ctx}/assets/banners/wide2.jpg" alt="Bó hoa thiết kế tại Hoa nhà LevTun"/>
                        </div>
                        <div class="fs-hero-slide" data-hero-slide>
                            <img src="${ctx}/assets/banners/slide1.jpg" alt="Hoa cho mọi dịp tại Hoa nhà LevTun"/>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <button type="button" class="fs-hero-arrow prev" data-hero-prev aria-label="Ảnh trước">&#8249;</button>
        <button type="button" class="fs-hero-arrow next" data-hero-next aria-label="Ảnh tiếp theo">&#8250;</button>
        <div class="fs-hero-dots" data-hero-dots></div>
    </div>

    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span aria-hidden="true">&#8250;</span>
        <span class="current">Sản phẩm</span>
    </nav>
    <div class="fs-page-head">
        <h1>Sản phẩm</h1>
        <p>Những mẫu hoa tươi được thiết kế cho từng khoảnh khắc của bạn.</p>
    </div>

    <div class="fs-products-layout">
        <aside class="fs-products-sidebar">
            <div class="fs-sidebar-block">
                <h2>Danh mục</h2>
                <nav class="fs-tree" aria-label="Danh mục điều hướng">
                    <a href="${ctx}/home">Trang chủ</a>
                    <a class="active" href="${ctx}/products">Sản phẩm</a>
                    <div class="fs-tree-children">
                        <c:forEach items="${lstCategory}" var="cat">
                            <a class="${selectedCategories.contains(cat.id) ? 'active' : ''}"
                               href="${ctx}/products?category=${cat.id}"><c:out value="${cat.name}"/></a>
                        </c:forEach>
                    </div>
                    <a href="${ctx}/blogs">Bài viết</a>
                    <a href="${ctx}/about">Về Hoa nhà LevTun</a>
                    <div class="fs-tree-children">
                        <a href="${ctx}/about">Giới thiệu</a>
                        <a href="${ctx}/contact">Liên hệ</a>
                        <a href="${ctx}/policy?type=doi-tra">Chính sách đổi trả</a>
                        <a href="${ctx}/policy?type=van-chuyen">Chính sách vận chuyển</a>
                    </div>
                </nav>
            </div>

            <form action="${ctx}/products" method="get" class="fs-filter-form">
                <input type="hidden" name="sort" value="<c:out value="${sort}"/>"/>

                <div class="fs-sidebar-block fs-filter-block">
                    <h2>Tìm theo</h2>
                    <label class="fs-check">
                        <input type="checkbox" name="inStock" value="1" ${inStock ? 'checked' : ''}/>
                        <span class="fs-check-box" aria-hidden="true"></span>
                        <span>Hàng có sẵn</span>
                    </label>
                    <label class="fs-check">
                        <input type="checkbox" name="sale" value="1" ${sale ? 'checked' : ''}/>
                        <span class="fs-check-box" aria-hidden="true"></span>
                        <span>Khuyến mãi</span>
                    </label>
                </div>

                <div class="fs-sidebar-block fs-filter-block">
                    <h2>Danh mục hoa</h2>
                    <c:forEach items="${lstCategory}" var="cat">
                        <label class="fs-check">
                            <input type="checkbox" name="category" value="${cat.id}"
                                   ${selectedCategories.contains(cat.id) ? 'checked' : ''}/>
                            <span class="fs-check-box" aria-hidden="true"></span>
                            <span><c:out value="${cat.name}"/></span>
                        </label>
                    </c:forEach>
                </div>

                <div class="fs-sidebar-block fs-filter-block">
                    <h2>Giá</h2>
                    <label class="fs-check">
                        <input type="checkbox" name="price" value="under-300" ${selectedPrices.contains('under-300') ? 'checked' : ''}/>
                        <span class="fs-check-box" aria-hidden="true"></span>
                        <span>Dưới 300.000₫</span>
                    </label>
                    <label class="fs-check">
                        <input type="checkbox" name="price" value="300-500" ${selectedPrices.contains('300-500') ? 'checked' : ''}/>
                        <span class="fs-check-box" aria-hidden="true"></span>
                        <span>300.000₫ – 500.000₫</span>
                    </label>
                    <label class="fs-check">
                        <input type="checkbox" name="price" value="500-800" ${selectedPrices.contains('500-800') ? 'checked' : ''}/>
                        <span class="fs-check-box" aria-hidden="true"></span>
                        <span>500.000₫ – 800.000₫</span>
                    </label>
                    <label class="fs-check">
                        <input type="checkbox" name="price" value="over-800" ${selectedPrices.contains('over-800') ? 'checked' : ''}/>
                        <span class="fs-check-box" aria-hidden="true"></span>
                        <span>Trên 800.000₫</span>
                    </label>
                </div>

                <button type="submit" class="fs-btn w-100">Lọc sản phẩm</button>
                <a class="fs-clear-filter" href="${ctx}/products">Xóa bộ lọc</a>
            </form>
        </aside>

        <div class="fs-products-main">
            <form action="${ctx}/products" method="get" class="fs-sort-bar">
                <c:forEach items="${selectedCategories}" var="categoryId">
                    <input type="hidden" name="category" value="${categoryId}"/>
                </c:forEach>
                <c:forEach items="${selectedPrices}" var="priceRange">
                    <input type="hidden" name="price" value="<c:out value="${priceRange}"/>"/>
                </c:forEach>
                <c:if test="${inStock}"><input type="hidden" name="inStock" value="1"/></c:if>
                <c:if test="${sale}"><input type="hidden" name="sale" value="1"/></c:if>
                <h3>Sắp xếp theo:</h3>
                <label class="fs-sort-item ${sort == 'newest' ? 'active' : ''}">
                    <input type="radio" name="sort" value="newest" ${sort == 'newest' ? 'checked' : ''} onchange="this.form.submit()"/>
                    <i aria-hidden="true"></i>Hàng mới
                </label>
                <label class="fs-sort-item ${sort == 'name-asc' ? 'active' : ''}">
                    <input type="radio" name="sort" value="name-asc" ${sort == 'name-asc' ? 'checked' : ''} onchange="this.form.submit()"/>
                    <i aria-hidden="true"></i>Tên A-Z
                </label>
                <label class="fs-sort-item ${sort == 'name-desc' ? 'active' : ''}">
                    <input type="radio" name="sort" value="name-desc" ${sort == 'name-desc' ? 'checked' : ''} onchange="this.form.submit()"/>
                    <i aria-hidden="true"></i>Tên Z-A
                </label>
                <label class="fs-sort-item ${sort == 'price-asc' ? 'active' : ''}">
                    <input type="radio" name="sort" value="price-asc" ${sort == 'price-asc' ? 'checked' : ''} onchange="this.form.submit()"/>
                    <i aria-hidden="true"></i>Giá thấp đến cao
                </label>
                <label class="fs-sort-item ${sort == 'price-desc' ? 'active' : ''}">
                    <input type="radio" name="sort" value="price-desc" ${sort == 'price-desc' ? 'checked' : ''} onchange="this.form.submit()"/>
                    <i aria-hidden="true"></i>Giá cao đến thấp
                </label>
            </form>

            <p class="fs-result-count">${totalCount} sản phẩm</p>
            <c:choose>
                <c:when test="${empty lstProduct}">
                    <div class="fs-empty">
                        <p>Không tìm thấy sản phẩm phù hợp.</p>
                        <a class="fs-btn" href="${ctx}/products">Xem tất cả sản phẩm</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="fs-products-grid">
                        <c:forEach items="${lstProduct}" var="p">
                            <fs:productCard product="${p}"/>
                        </c:forEach>
                    </div>
                    <c:if test="${totalPages > 1}">
                        <nav class="fs-pagination" aria-label="Phân trang sản phẩm">
                            <c:choose>
                                <c:when test="${page > 1}">
                                    <a class="fs-page-btn" href="${ctx}/<c:out value="${paginationBase}"/>page=${page - 1}" aria-label="Trang trước">&#8249;</a>
                                </c:when>
                                <c:otherwise><span class="fs-page-btn disabled" aria-hidden="true">&#8249;</span></c:otherwise>
                            </c:choose>
                            <c:forEach begin="1" end="${totalPages}" var="i">
                                <c:choose>
                                    <c:when test="${i == page}">
                                        <span class="fs-page-btn selected" aria-current="page">${i}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <a class="fs-page-btn" href="${ctx}/<c:out value="${paginationBase}"/>page=${i}">${i}</a>
                                    </c:otherwise>
                                </c:choose>
                            </c:forEach>
                            <c:choose>
                                <c:when test="${page < totalPages}">
                                    <a class="fs-page-btn" href="${ctx}/<c:out value="${paginationBase}"/>page=${page + 1}" aria-label="Trang sau">&#8250;</a>
                                </c:when>
                                <c:otherwise><span class="fs-page-btn disabled" aria-hidden="true">&#8250;</span></c:otherwise>
                            </c:choose>
                        </nav>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</section>
