<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | Hoa nhà LevTun</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Great+Vibes&family=Playfair+Display:wght@500;600&display=swap" rel="stylesheet">
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/favicon.svg">
    <link rel="stylesheet" href="${ctx}/assets/css/bootstrap.min.css?v=20261210-3"/>
    <link rel="stylesheet" href="${ctx}/assets/css/hoa-xinh-20261210.css?v=20261211-2"/>
    <script src="${ctx}/assets/js/bootstrap.bundle.min.js?v=20261210-2" defer></script>
    <style>/* critical: tranh overlay/drawer/mega/icon vo layout khi CSS ngoai bi cache */
    .fs-search-overlay,.fs-drawer-backdrop{visibility:hidden;opacity:0;pointer-events:none}
    .fs-search-overlay.open,.fs-drawer-backdrop.open{visibility:visible;opacity:1;pointer-events:auto}
    .fs-drawer{transform:translateX(-105%)}.fs-drawer.open{transform:translateX(0)}
    .fs-mega,.fs-dropdown-menu{opacity:0;visibility:hidden;pointer-events:none}
    .fs-has-mega:hover .fs-mega,.fs-has-mega.open .fs-mega,.fs-dropdown:hover .fs-dropdown-menu,.fs-dropdown.open .fs-dropdown-menu,.fs-has-dropdown:hover .fs-dropdown-menu,.fs-has-dropdown.open .fs-dropdown-menu{opacity:1;visibility:visible;pointer-events:auto}
    .fs-header svg,.fs-footer svg,.fs-back-top svg{width:20px;height:20px;max-width:20px;max-height:20px}
    .fs-footer-social svg{width:19px;height:19px}
    img{max-width:100%}</style>
</head>
<body>

<%-- Tìm kiếm: panel trượt xuống từ trên + nền mờ xám --%>
<div class="fs-search-overlay" id="fsSearchOverlay" aria-hidden="true">
    <button class="fs-search-backdrop" type="button" data-search-close aria-label="Đóng tìm kiếm"></button>
    <div class="fs-search-panel" role="dialog" aria-modal="true" aria-label="Tìm kiếm sản phẩm">
        <div class="container">
            <form class="fs-search-form" action="${ctx}/search" method="get" role="search">
                <input id="fsSearchInput" type="search" name="q" placeholder="Bạn cần tìm gì hôm nay?"
                       value="<c:out value="${q}"/>" autocomplete="off" required/>
                <button type="submit" aria-label="Tìm kiếm">
                    <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="7"></circle><path d="m16.5 16.5 5 5"></path></svg>
                </button>
                <button type="button" data-search-close aria-label="Đóng tìm kiếm">&times;</button>
            </form>
        </div>
    </div>
</div>

<%-- Menu mobile trượt từ trái + nền mờ --%>
<button class="fs-drawer-backdrop" id="fsDrawerBackdrop" type="button" data-drawer-close aria-label="Đóng menu"></button>
<aside class="fs-drawer" id="fsDrawer" aria-hidden="true" aria-label="Menu">
    <div class="fs-drawer-head">
        <span class="fs-logo-main"><span class="fs-logo-script">Hoa nhà</span><span class="fs-logo-name">LevTun</span><svg class="fs-logo-flower" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3c1.8 2.2 1.8 5 0 7-1.8-2-1.8-4.8 0-7Z"/><path d="M20 8c-.4 2.8-2.2 4.8-4.9 5.3C15.3 10.6 17.3 8.7 20 8Z"/><path d="M4 8c2.7.7 4.7 2.6 4.9 5.3C6.2 12.8 4.4 10.8 4 8Z"/><path d="M12 21c-2.5-1.6-3.6-4.2-3-7 1.9.8 3 2.4 3 4.5 0-2.1 1.1-3.7 3-4.5.6 2.8-.5 5.4-3 7Z"/></svg></span>
        <button type="button" class="fs-drawer-close" data-drawer-close aria-label="Đóng menu">&times;</button>
    </div>
    <nav class="fs-drawer-nav" aria-label="Điều hướng di động">
        <a class="fs-drawer-link ${currentPath == '/home' ? 'active' : ''}" href="${ctx}/home">Trang chủ</a>
        <div class="fs-drawer-item">
            <button type="button" class="fs-drawer-link fs-drawer-toggle ${currentPath == '/products' || currentPath == '/product' ? 'active' : ''}"
                    data-drawer-toggle aria-expanded="false">
                <span>Sản phẩm</span><span class="fs-drawer-caret" aria-hidden="true">+</span>
            </button>
            <div class="fs-drawer-sub">
                <a href="${ctx}/products">Tất cả sản phẩm</a>
                <c:forEach items="${lstCategory}" var="cat">
                    <a href="${ctx}/products?category=${cat.id}"><c:out value="${cat.name}"/></a>
                </c:forEach>
                <a href="${ctx}/products?sale=1">Khuyến mãi</a>
                <a href="${ctx}/products?inStock=1">Hàng có sẵn</a>
            </div>
        </div>
        <a class="fs-drawer-link ${currentPath == '/blogs' || currentPath == '/blog' ? 'active' : ''}" href="${ctx}/blogs">Bài viết</a>
        <div class="fs-drawer-item">
            <button type="button" class="fs-drawer-link fs-drawer-toggle ${currentPath == '/about' || currentPath == '/contact' || currentPath == '/policy' ? 'active' : ''}"
                    data-drawer-toggle aria-expanded="false">
                <span>Về Hoa</span><span class="fs-drawer-caret" aria-hidden="true">+</span>
            </button>
            <div class="fs-drawer-sub">
                <a href="${ctx}/about">Giới thiệu</a>
                <a href="${ctx}/contact">Liên hệ</a>
                <a href="${ctx}/policy?type=doi-tra">Chính sách đổi trả</a>
                <a href="${ctx}/policy?type=van-chuyen">Chính sách vận chuyển</a>
            </div>
        </div>
    </nav>
    <div class="fs-drawer-account">
        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <p class="fs-drawer-hello">Xin chào, <c:out value="${sessionScope.username}"/></p>
                <a href="${ctx}/account?tab=info">Tài khoản</a>
                <a href="${ctx}/account?tab=orders">Đơn hàng của bạn</a>
                <a href="${ctx}/wishlist">Danh sách yêu thích</a>
                <c:if test="${sessionScope.user.admin}">
                    <a href="${ctx}/admin/products">Quản trị</a>
                </c:if>
                <a href="${ctx}/logout">Đăng xuất</a>
            </c:when>
            <c:otherwise>
                <a href="${ctx}/login">Đăng nhập</a>
                <a href="${ctx}/register">Đăng ký</a>
                <a href="${ctx}/wishlist">Danh sách yêu thích</a>
            </c:otherwise>
        </c:choose>
    </div>
    <p class="fs-drawer-hotline">Hotline tư vấn: <strong>0999 000 000</strong></p>
</aside>

<header class="fs-header">
    <div class="container fs-header-grid">
        <div class="fs-header-left">
            <button class="fs-burger" type="button" data-drawer-open aria-label="Mở menu">
                <span></span><span></span><span></span>
            </button>
            <div class="fs-header-hotline">Hotline tư vấn: <strong>0999 000 000</strong></div>
        </div>

        <a class="fs-logo" href="${ctx}/home" aria-label="Hoa nhà LevTun - Trang chủ">
            <span class="fs-logo-main"><span class="fs-logo-script">Hoa nhà</span><span class="fs-logo-name">LevTun</span><svg class="fs-logo-flower" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3c1.8 2.2 1.8 5 0 7-1.8-2-1.8-4.8 0-7Z"/><path d="M20 8c-.4 2.8-2.2 4.8-4.9 5.3C15.3 10.6 17.3 8.7 20 8Z"/><path d="M4 8c2.7.7 4.7 2.6 4.9 5.3C6.2 12.8 4.4 10.8 4 8Z"/><path d="M12 21c-2.5-1.6-3.6-4.2-3-7 1.9.8 3 2.4 3 4.5 0-2.1 1.1-3.7 3-4.5.6 2.8-.5 5.4-3 7Z"/></svg></span><span class="fs-logo-sub"><span class="fs-logo-line"></span>Flower Shop<span class="fs-logo-line"></span></span>
        </a>

        <div class="fs-header-actions">
            <div class="fs-dropdown" data-dropdown>
                <button class="fs-account-btn" type="button" data-dropdown-btn aria-haspopup="true" aria-expanded="false">Tài khoản</button>
                <ul class="fs-dropdown-menu fs-account-menu">
                    <c:choose>
                        <c:when test="${not empty sessionScope.user}">
                            <li class="fs-account-name">Xin chào, <c:out value="${sessionScope.username}"/></li>
                            <li><a href="${ctx}/account?tab=info">Thông tin tài khoản</a></li>
                            <li><a href="${ctx}/account?tab=orders">Đơn hàng của bạn</a></li>
                            <li><a href="${ctx}/account?tab=addresses">Sổ địa chỉ</a></li>
                            <li><a href="${ctx}/wishlist">Danh sách yêu thích</a></li>
                            <c:if test="${sessionScope.user.admin}">
                                <li class="fs-dropdown-sep"></li>
                                <li><a href="${ctx}/addproduct">Thêm sản phẩm</a></li>
                                <li><a href="${ctx}/admin/products">Quản lý sản phẩm</a></li>
                                <li><a href="${ctx}/admin/orders">Quản lý đơn hàng</a></li>
                            </c:if>
                            <li class="fs-dropdown-sep"></li>
                            <li><a href="${ctx}/logout">Đăng xuất</a></li>
                        </c:when>
                        <c:otherwise>
                            <li><a href="${ctx}/login">Đăng nhập</a></li>
                            <li><a href="${ctx}/register">Đăng ký</a></li>
                            <li><a href="${ctx}/wishlist">Danh sách yêu thích</a></li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </div>
            <a class="fs-cart-link" href="${ctx}/cart" aria-label="Giỏ hàng">
                <span class="fs-cart-name">Giỏ hàng</span>
                <span class="fs-cart-icon">
                    <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 8h14l-1.2 12H6.2L5 8Z"></path><path d="M8.5 10V6.5a3.5 3.5 0 0 1 7 0V10"></path></svg>
                    <span class="fs-cart-count">${empty cartCount ? 0 : cartCount}</span>
                </span>
            </a>
            <button class="fs-icon-btn" type="button" data-search-open aria-label="Mở tìm kiếm">
                <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="11" cy="11" r="7"></circle><path d="m16.5 16.5 5 5"></path></svg>
            </button>
        </div>
    </div>
</header>

<nav class="fs-nav" aria-label="Điều hướng chính">
    <div class="container fs-nav-inner">
        <ul class="fs-menu">
            <li><a class="${currentPath == '/home' ? 'active' : ''}" href="${ctx}/home">Trang chủ</a></li>
            <li class="fs-has-mega" data-dropdown>
                <button class="fs-catbtn ${currentPath == '/products' || currentPath == '/product' ? 'active' : ''}"
                        type="button" data-dropdown-btn aria-haspopup="true" aria-expanded="false">Sản phẩm</button>
                <div class="fs-mega">
                    <div class="fs-mega-col">
                        <a class="fs-mega-title" href="${ctx}/products">Tất cả sản phẩm</a>
                        <ul>
                            <li><a href="${ctx}/products?sort=newest">Hàng mới về</a></li>
                            <li><a href="${ctx}/products?sale=1">Khuyến mãi</a></li>
                            <li><a href="${ctx}/products?inStock=1">Hàng có sẵn</a></li>
                        </ul>
                    </div>
                    <c:forEach items="${lstCategory}" var="cat">
                        <div class="fs-mega-col">
                            <a class="fs-mega-title" href="${ctx}/products?category=${cat.id}"><c:out value="${cat.name}"/></a>
                            <ul>
                                <li><a href="${ctx}/products?category=${cat.id}">Tất cả <c:out value="${cat.name}"/></a></li>
                                <li><a href="${ctx}/products?category=${cat.id}&amp;inStock=1">Còn hàng</a></li>
                                <li><a href="${ctx}/products?category=${cat.id}&amp;sale=1">Khuyến mãi</a></li>
                            </ul>
                        </div>
                    </c:forEach>
                </div>
            </li>
            <li><a class="${currentPath == '/blogs' || currentPath == '/blog' ? 'active' : ''}" href="${ctx}/blogs">Bài viết</a></li>
            <li class="fs-has-dropdown" data-dropdown>
                <button class="fs-catbtn ${currentPath == '/about' || currentPath == '/contact' || currentPath == '/policy' ? 'active' : ''}"
                        type="button" data-dropdown-btn aria-haspopup="true" aria-expanded="false">Về Hoa</button>
                <ul class="fs-dropdown-menu fs-nav-dropdown">
                    <li><a href="${ctx}/about">Giới thiệu</a></li>
                    <li><a href="${ctx}/contact">Liên hệ</a></li>
                    <li><a href="${ctx}/policy?type=doi-tra">Chính sách đổi trả</a></li>
                    <li><a href="${ctx}/policy?type=van-chuyen">Chính sách vận chuyển</a></li>
                    <li><a href="${ctx}/policy?type=thanh-toan">Chính sách thanh toán</a></li>
                </ul>
            </li>
        </ul>
    </div>
</nav>
<jsp:include page="_flash.jsp"/>
