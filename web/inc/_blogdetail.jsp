<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span>
        <a href="${ctx}/blogs">Tin tức</a><span>&gt;</span>
        <span><c:out value="${post.title}"/></span>
    </nav>

    <article class="fs-article">
        <h1><c:out value="${post.title}"/></h1>
        <p class="fs-article-meta">Đăng bởi <c:out value="${post.author}"/> vào lúc <c:out value="${post.createdAt}"/></p>
        <img class="fs-article-img" src="${ctx}/assets/images/<c:out value="${empty post.image ? 'no-image.png' : post.image}"/>"
             onerror="this.onerror=null;this.src='${ctx}/assets/images/no-image.png';"
             alt="<c:out value="${post.title}"/>"/>
        <div class="fs-article-body">
            <c:forEach items="${post.paragraphs}" var="paragraph">
                <p><c:out value="${paragraph}"/></p>
            </c:forEach>
        </div>
        <c:if test="${not empty post.tagList}">
            <p class="fs-tags"><strong>Tags:</strong>
                <c:forEach items="${post.tagList}" var="tag" varStatus="st">
                    <span><c:out value="${tag}"/></span><c:if test="${not st.last}">, </c:if>
                </c:forEach>
            </p>
        </c:if>
        <nav class="fs-post-nav" aria-label="Điều hướng bài viết">
            <span>
                <c:if test="${not empty previousPost}">
                    <a href="${ctx}/blog?id=${previousPost.id}">&larr; Bài trước: <c:out value="${previousPost.title}"/></a>
                </c:if>
            </span>
            <span>
                <c:if test="${not empty nextPost}">
                    <a href="${ctx}/blog?id=${nextPost.id}">Bài tiếp theo: <c:out value="${nextPost.title}"/> &rarr;</a>
                </c:if>
            </span>
        </nav>
    </article>

    <section class="fs-comments" id="binh-luan">
        <h2>Bình luận</h2>
        <c:choose>
            <c:when test="${empty comments}">
                <p class="text-muted">Chưa có bình luận nào. Hãy là người đầu tiên chia sẻ cảm nhận của bạn.</p>
            </c:when>
            <c:otherwise>
                <c:forEach items="${comments}" var="comment">
                    <article class="fs-comment">
                        <div class="fs-comment-head">
                            <strong><c:out value="${comment.name}"/></strong>
                            <span><c:out value="${comment.createdAt}"/></span>
                        </div>
                        <p><c:out value="${comment.content}"/></p>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="fs-comment-form" id="viet-binh-luan">
        <h2>Viết bình luận</h2>
        <form action="${ctx}/blog" method="post">
            <input type="hidden" name="id" value="${post.id}"/>
            <div class="fs-field">
                <label for="commentContent">Nội dung <span>*</span></label>
                <textarea id="commentContent" name="content" rows="5" maxlength="1000" required></textarea>
            </div>
            <div class="row g-3">
                <div class="col-md-6">
                    <div class="fs-field">
                        <label for="commentName">Họ tên <span>*</span></label>
                        <input id="commentName" type="text" name="name" maxlength="100" required autocomplete="name"/>
                    </div>
                </div>
                <div class="col-md-6">
                    <div class="fs-field">
                        <label for="commentEmail">Email <span>*</span></label>
                        <input id="commentEmail" type="email" name="email" maxlength="100" required autocomplete="email"/>
                    </div>
                </div>
            </div>
            <button type="submit" class="fs-btn">Gửi bình luận</button>
        </form>
    </section>
</section>
