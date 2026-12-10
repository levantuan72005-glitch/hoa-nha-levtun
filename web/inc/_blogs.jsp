<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span><span>Tin tức</span>
    </nav>
    <div class="fs-page-head">
        <h1>Tin tức</h1>
        <p>Câu chuyện về hoa, cách chăm sóc và gợi ý chọn hoa cho từng dịp.</p>
    </div>
    <div class="row g-4">
        <c:forEach items="${posts}" var="post">
            <div class="col-sm-6 col-lg-4">
                <article class="fs-news-card">
                    <a class="fs-news-img" href="${ctx}/blog?id=${post.id}">
                        <img src="${ctx}/assets/images/<c:out value="${empty post.image ? 'no-image.png' : post.image}"/>"
                             onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
                             alt="<c:out value="${post.title}"/>" loading="lazy"/>
                    </a>
                    <h2><a href="${ctx}/blog?id=${post.id}"><c:out value="${post.title}"/></a></h2>
                    <p><c:out value="${post.summary}"/></p>
                </article>
            </div>
        </c:forEach>
    </div>
</section>
