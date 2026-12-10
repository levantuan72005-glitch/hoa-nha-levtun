<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="fs" %>

<%-- Hero trang chủ: banner toàn chiều rộng, chữ dưới-trái, mờ dần xuống nền trắng --%>
<section class="fs-hero" data-hero aria-label="Ảnh hoa nổi bật">
    <div class="fs-hero-viewport">
        <div class="fs-hero-track" data-hero-track>
            <c:choose>
                <c:when test="${not empty sliders}">
                    <c:forEach items="${sliders}" var="slider" varStatus="st">
                        <div class="fs-hero-slide" data-hero-slide>
                            <img src="${ctx}/assets/banners/<c:out value="${slider.image}"/>"
                                 onerror="this.onerror=null;this.src='${ctx}/assets/banners/slide1.jpg';"
                                 alt="<c:out value="${slider.title}"/>"/>
                            <div class="fs-hero-shade" aria-hidden="true"></div>
                            <div class="fs-hero-content">
                                <p class="fs-hero-kicker">Hoa tươi nhập khẩu · Hà Nội</p>
                                <h2 class="fs-hero-title"><c:choose><c:when test="${st.index == 0}">Thiết Kế Theo Yêu Cầu</c:when><c:when test="${st.index == 1}">Hoa Sinh Nhật</c:when><c:when test="${st.index == 2}">Hoa Cưới</c:when><c:otherwise><c:out value="${slider.title}"/></c:otherwise></c:choose></h2>
                                <p class="fs-hero-sub"><c:choose><c:when test="${st.index == 0}">Bó hoa riêng cho bạn — Phong cách Quiet Luxury</c:when><c:when test="${st.index == 1}">Bó hoa rực rỡ gửi trọn lời chúc — Thiết kế theo gu người nhận</c:when><c:when test="${st.index == 2}">Hoa cầm tay tinh khôi — Tôn vẻ đẹp ngày trọng đại</c:when><c:otherwise>Hoa tươi mỗi ngày tại Hoa nhà LevTun</c:otherwise></c:choose></p>
                                <div class="fs-hero-actions">
                                    <a class="fs-hero-btn" href="${ctx}/<c:out value="${empty slider.link ? 'products' : slider.link}"/>">Xem bộ sưu tập</a>
                                    <a class="fs-hero-link" href="${ctx}/contact">Đặt hoa ngay <span aria-hidden="true">→</span></a>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <div class="fs-hero-slide" data-hero-slide>
                        <img src="${ctx}/assets/banners/slide1.jpg" alt="Hoa tươi tại Hoa nhà LevTun"/>
                        <div class="fs-hero-shade" aria-hidden="true"></div>
                        <div class="fs-hero-content">
                            <p class="fs-hero-kicker">Hoa tươi nhập khẩu · Hà Nội</p>
                            <h2 class="fs-hero-title">Thiết Kế Theo Yêu Cầu</h2>
                            <p class="fs-hero-sub">Bó hoa riêng cho bạn — Phong cách Quiet Luxury</p>
                            <div class="fs-hero-actions">
                                <a class="fs-hero-btn" href="${ctx}/products">Xem bộ sưu tập</a>
                                <a class="fs-hero-link" href="${ctx}/contact">Đặt hoa ngay <span aria-hidden="true">→</span></a>
                            </div>
                        </div>
                    </div>
                    <div class="fs-hero-slide" data-hero-slide>
                        <img src="${ctx}/assets/banners/slide2.jpg" alt="Bó hoa thiết kế tại Hoa nhà LevTun"/>
                        <div class="fs-hero-shade" aria-hidden="true"></div>
                        <div class="fs-hero-content">
                            <p class="fs-hero-kicker">Hoa tươi nhập khẩu · Hà Nội</p>
                            <h2 class="fs-hero-title">Hoa Sinh Nhật</h2>
                            <p class="fs-hero-sub">Bó hoa rực rỡ gửi trọn lời chúc — Thiết kế theo gu người nhận</p>
                            <div class="fs-hero-actions">
                                <a class="fs-hero-btn" href="${ctx}/products?category=1">Xem bộ sưu tập</a>
                                <a class="fs-hero-link" href="${ctx}/contact">Đặt hoa ngay <span aria-hidden="true">→</span></a>
                            </div>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
    <button type="button" class="fs-hero-arrow prev" data-hero-prev aria-label="Ảnh trước">&#8249;</button>
    <button type="button" class="fs-hero-arrow next" data-hero-next aria-label="Ảnh tiếp theo">&#8250;</button>
    <div class="fs-hero-dots" data-hero-dots></div>
</section>

<%-- Giảm giá hôm nay --%>
<c:if test="${not empty saleProducts}">
<section class="container fs-section fs-home-first">
    <div class="fs-sec-head">
        <h2 class="fs-sec-title"><a href="${ctx}/products?sale=1">Giảm giá <strong>hôm nay</strong></a></h2>
    </div>
    <div class="fs-carousel" data-carousel>
        <button type="button" class="fs-carousel-btn prev" data-carousel-prev aria-label="Xem sản phẩm trước">&#8249;</button>
        <div class="fs-carousel-viewport" data-carousel-viewport>
            <c:forEach items="${saleProducts}" var="p">
                <div class="fs-carousel-item" data-carousel-item><fs:productCard product="${p}"/></div>
            </c:forEach>
        </div>
        <button type="button" class="fs-carousel-btn next" data-carousel-next aria-label="Xem sản phẩm tiếp theo">&#8250;</button>
    </div>
    <div class="fs-view-all"><a class="fs-btn" href="${ctx}/products?sale=1">Xem tất cả . Giảm giá hôm nay</a></div>
</section>
</c:if>

<%-- Sản phẩm mới --%>
<c:if test="${not empty newProducts}">
<section class="container fs-section fs-home-first">
    <div class="fs-sec-head">
        <h2 class="fs-sec-title"><a href="${ctx}/products?sort=newest">Sản phẩm <strong>mới</strong></a></h2>
    </div>
    <div class="fs-carousel" data-carousel>
        <button type="button" class="fs-carousel-btn prev" data-carousel-prev aria-label="Xem sản phẩm trước">&#8249;</button>
        <div class="fs-carousel-viewport" data-carousel-viewport>
            <c:forEach items="${newProducts}" var="p">
                <div class="fs-carousel-item" data-carousel-item><fs:productCard product="${p}"/></div>
            </c:forEach>
        </div>
        <button type="button" class="fs-carousel-btn next" data-carousel-next aria-label="Xem sản phẩm tiếp theo">&#8250;</button>
    </div>
    <div class="fs-view-all"><a class="fs-btn" href="${ctx}/products?sort=newest">Xem tất cả . Sản phẩm mới</a></div>
</section>
</c:if>

<%-- Hoa sinh nhật --%>
<c:if test="${not empty birthdayProducts}">
<section class="container fs-section">
    <div class="fs-sec-head">
        <h2 class="fs-sec-title"><a href="${ctx}/products?category=1">Hoa <strong>sinh nhật</strong></a></h2>
    </div>
    <div class="fs-carousel" data-carousel>
        <button type="button" class="fs-carousel-btn prev" data-carousel-prev aria-label="Xem sản phẩm trước">&#8249;</button>
        <div class="fs-carousel-viewport" data-carousel-viewport>
            <c:forEach items="${birthdayProducts}" var="p">
                <div class="fs-carousel-item" data-carousel-item><fs:productCard product="${p}"/></div>
            </c:forEach>
        </div>
        <button type="button" class="fs-carousel-btn next" data-carousel-next aria-label="Xem sản phẩm tiếp theo">&#8250;</button>
    </div>
    <div class="fs-view-all"><a class="fs-btn" href="${ctx}/products?category=1">Xem tất cả . Hoa sinh nhật</a></div>
</section>
</c:if>

<%-- Bộ sưu tập hoa sự kiện --%>
<c:if test="${not empty eventProducts}">
<section class="container fs-section">
    <div class="fs-sec-head">
        <h2 class="fs-sec-title"><a href="${ctx}/products?category=3">Bộ sưu tập <strong>hoa sự kiện</strong></a></h2>
    </div>
    <div class="fs-carousel" data-carousel>
        <button type="button" class="fs-carousel-btn prev" data-carousel-prev aria-label="Xem sản phẩm trước">&#8249;</button>
        <div class="fs-carousel-viewport" data-carousel-viewport>
            <c:forEach items="${eventProducts}" var="p">
                <div class="fs-carousel-item" data-carousel-item><fs:productCard product="${p}"/></div>
            </c:forEach>
        </div>
        <button type="button" class="fs-carousel-btn next" data-carousel-next aria-label="Xem sản phẩm tiếp theo">&#8250;</button>
    </div>
    <div class="fs-view-all"><a class="fs-btn" href="${ctx}/products?category=3">Xem tất cả . Hoa sự kiện</a></div>
</section>
</c:if>

<%-- Mẫu hoa mới nhất: ảnh lớn + thẻ sản phẩm (shop-the-look) --%>
<c:if test="${not empty featureProducts}">
<section class="fs-feature" data-feature>
    <div class="container">
        <div class="fs-sec-head">
            <h2 class="fs-sec-title"><a href="${ctx}/products?sort=newest">Mẫu hoa <strong>mới nhất</strong></a></h2>
        </div>
        <div class="fs-feature-slides">
            <c:forEach items="${featureProducts}" var="p" varStatus="st">
                <div class="fs-feature-slide ${st.first ? 'active' : ''}" data-feature-slide>
                    <a class="fs-feature-look" href="${ctx}/product?id=${p.id}"
                       aria-label="Xem mẫu hoa <c:out value="${p.name}"/>">
                        <img src="${ctx}/assets/images/<c:out value="${empty p.imageBack ? (empty p.image ? 'no-image.png' : p.image) : p.imageBack}"/>"
                             onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                             alt="<c:out value="${p.name}"/>" loading="lazy"/>
                    </a>
                    <div class="fs-feature-card"><fs:productCard product="${p}"/></div>
                </div>
            </c:forEach>
        </div>
        <div class="fs-hero-dots fs-feature-dots" data-feature-dots></div>
    </div>
</section>
</c:if>

<%-- Hoa cảm ơn --%>
<c:if test="${not empty thankProducts}">
<section class="container fs-section">
    <div class="fs-sec-head">
        <h2 class="fs-sec-title"><a href="${ctx}/products?category=2">Hoa <strong>cảm ơn</strong></a></h2>
    </div>
    <div class="fs-carousel" data-carousel>
        <button type="button" class="fs-carousel-btn prev" data-carousel-prev aria-label="Xem sản phẩm trước">&#8249;</button>
        <div class="fs-carousel-viewport" data-carousel-viewport>
            <c:forEach items="${thankProducts}" var="p">
                <div class="fs-carousel-item" data-carousel-item><fs:productCard product="${p}"/></div>
            </c:forEach>
        </div>
        <button type="button" class="fs-carousel-btn next" data-carousel-next aria-label="Xem sản phẩm tiếp theo">&#8250;</button>
    </div>
    <div class="fs-view-all"><a class="fs-btn" href="${ctx}/products?category=2">Xem tất cả . Hoa cảm ơn</a></div>
</section>
</c:if>

<%-- Quà tặng & hoa theo dịp --%>
<c:if test="${not empty occasionProducts}">
<section class="container fs-section">
    <div class="fs-sec-head">
        <h2 class="fs-sec-title"><a href="${ctx}/products?category=5&amp;category=6&amp;category=7&amp;category=8">Quà tặng &amp; <strong>hoa theo dịp</strong></a></h2>
    </div>
    <div class="fs-carousel" data-carousel>
        <button type="button" class="fs-carousel-btn prev" data-carousel-prev aria-label="Xem sản phẩm trước">&#8249;</button>
        <div class="fs-carousel-viewport" data-carousel-viewport>
            <c:forEach items="${occasionProducts}" var="p">
                <div class="fs-carousel-item" data-carousel-item><fs:productCard product="${p}"/></div>
            </c:forEach>
        </div>
        <button type="button" class="fs-carousel-btn next" data-carousel-next aria-label="Xem sản phẩm tiếp theo">&#8250;</button>
    </div>
    <div class="fs-view-all">
        <a class="fs-btn" href="${ctx}/products?category=5&amp;category=6&amp;category=7&amp;category=8">Xem tất cả . Quà tặng &amp; hoa theo dịp</a>
    </div>
</section>
</c:if>

<%-- Tin tức Hoa nhà LevTun --%>
<c:if test="${not empty latestPosts}">
<section class="container fs-section fs-home-news">
    <div class="fs-sec-head">
        <h2 class="fs-sec-title"><a href="${ctx}/blogs">Tin tức <strong>Hoa nhà LevTun</strong></a></h2>
    </div>
    <div class="fs-news-grid">
        <c:forEach items="${latestPosts}" var="post">
            <article class="fs-news-card">
                <a class="fs-news-img" href="${ctx}/blog?id=${post.id}">
                    <img src="${ctx}/assets/images/<c:out value="${empty post.image ? 'no-image.png' : post.image}"/>"
                         onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                         alt="<c:out value="${post.title}"/>" loading="lazy"/>
                </a>
                <div class="fs-news-main">
                    <h3><a href="${ctx}/blog?id=${post.id}"><c:out value="${post.title}"/></a></h3>
                    <p><c:out value="${post.summary}"/></p>
                </div>
            </article>
        </c:forEach>
    </div>
    <div class="fs-view-all"><a class="fs-btn" href="${ctx}/blogs">Xem tất cả</a></div>
</section>
</c:if>
