<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${title}"/> | Quản trị Hoa nhà LevTun</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Great+Vibes&family=Playfair+Display:wght@500;600&display=swap" rel="stylesheet">
    <link rel="icon" type="image/svg+xml" href="${ctx}/assets/favicon.svg">
    <link rel="stylesheet" href="${ctx}/assets/css/bootstrap.min.css?v=20261210-3"/>
    <link rel="stylesheet" href="${ctx}/assets/css/admin-hoa-20261210.css?v=20261211-3"/>
</head>
<body class="admin-body">

<aside class="admin-sidebar">
    <a class="admin-brand" href="${ctx}/admin">
        <span class="admin-brand-mark">&#10047;</span>
        <span class="admin-brand-text"><span class="admin-brand-script">Hoa nhà</span> <span class="admin-brand-name">LevTun</span></span>
    </a>
    <ul class="admin-menu">
        <li><a href="${ctx}/admin" class="${activeMenu == 'dashboard' ? 'active' : ''}">
            <span class="admin-menu-icon">&#9638;</span><span class="admin-menu-name">Tổng quan</span></a></li>
        <li><a href="${ctx}/admin/products" class="${activeMenu == 'products' ? 'active' : ''}">
            <span class="admin-menu-icon">&#10047;</span><span class="admin-menu-name">Sản phẩm</span></a></li>
        <li><a href="${ctx}/admin/categories" class="${activeMenu == 'categories' ? 'active' : ''}">
            <span class="admin-menu-icon">&#9776;</span><span class="admin-menu-name">Danh mục sản phẩm</span></a></li>
        <li><a href="${ctx}/admin/sliders" class="${activeMenu == 'sliders' ? 'active' : ''}">
            <span class="admin-menu-icon">&#9646;</span><span class="admin-menu-name">Slides banner</span></a></li>
        <li><a href="${ctx}/admin/suppliers" class="${activeMenu == 'suppliers' ? 'active' : ''}">
            <span class="admin-menu-icon">&#9873;</span><span class="admin-menu-name">Nhà cung cấp</span></a></li>
        <li><a href="${ctx}/admin/shippers" class="${activeMenu == 'shippers' ? 'active' : ''}">
            <span class="admin-menu-icon">&#9992;</span><span class="admin-menu-name">Shipper</span></a></li>
        <li><a href="${ctx}/admin/customers" class="${activeMenu == 'customers' ? 'active' : ''}">
            <span class="admin-menu-icon">&#9786;</span><span class="admin-menu-name">Khách hàng</span></a></li>
        <li><a href="${ctx}/admin/orders" class="${activeMenu == 'orders' ? 'active' : ''}">
            <span class="admin-menu-icon">&#9998;</span><span class="admin-menu-name">Đơn hàng</span></a></li>
        <li><a href="${ctx}/admin/chat" class="${activeMenu == 'chat' ? 'active' : ''}">
            <span class="admin-menu-icon">&#9993;</span><span class="admin-menu-name">Tin nhắn<span class="admin-chat-menu-dot" id="adminChatMenuDot" hidden></span></span></a></li>
        <li class="admin-menu-sep"></li>
        <li><a href="${ctx}/home">
            <span class="admin-menu-icon">&#8962;</span><span class="admin-menu-name">Xem website</span></a></li>
        <li><a href="${ctx}/logout">
            <span class="admin-menu-icon">&#10162;</span><span class="admin-menu-name">Đăng xuất</span></a></li>
    </ul>
</aside>

<header class="admin-header">
    <button type="button" class="admin-toggle" id="adminSidebarToggle" aria-label="Thu gọn menu">&#9776;</button>
    <h1 class="admin-header-title"><c:out value="${title}"/></h1>
    <div class="admin-header-user">
        Xin chào, <c:out value="${sessionScope.user.name}"/>
        &nbsp;|&nbsp; <a href="${ctx}/home">Xem website</a>
        &nbsp;|&nbsp; <a href="${ctx}/logout">Đăng xuất</a>
    </div>
</header>

<main class="admin-main">
    <c:if test="${not empty sessionScope.flash}">
        <div class="alert alert-${empty sessionScope.flashType ? 'info' : sessionScope.flashType}" role="alert">
            <c:out value="${sessionScope.flash}"/>
        </div>
        <c:remove var="flash" scope="session"/>
        <c:remove var="flashType" scope="session"/>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger" role="alert"><c:out value="${error}"/></div>
    </c:if>
