<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span><span>Giới thiệu</span>
    </nav>
    <article class="fs-text-page">
        <h1>Giới thiệu</h1>
        <img class="fs-text-img" src="${ctx}/assets/images/gio-hoa-cam-tu-cau.jpg" alt="Giỏ hoa cẩm tú cầu tại Hoa nhà LevTun"/>
        <p>Hoa nhà LevTun là cửa hàng hoa tươi dành cho những khoảnh khắc cần được nói bằng hoa: một lời chúc sinh nhật, lời cảm ơn, ngày cưới, buổi khai trương hay đơn giản là một ngày bình thường muốn trở nên dịu dàng hơn.</p>
        <p>Mỗi mẫu hoa tại Hoa nhà LevTun được cắm thủ công từ hoa tươi tuyển chọn trong ngày. Chúng tôi chú trọng sự hài hòa của màu sắc, độ bền của hoa và cảm xúc của người nhận, đồng thời tặng kèm thiệp viết tay theo yêu cầu.</p>

        <h2>Đội ngũ của chúng tôi</h2>
        <div class="row g-4 fs-about-team">
            <div class="col-6 col-md-3">
                <img src="${ctx}/assets/images/team-1.png" alt="Ngọc Anh - Người sáng lập Hoa nhà LevTun" loading="lazy"/>
                <h3>Ngọc Anh</h3><p>Người sáng lập</p>
            </div>
            <div class="col-6 col-md-3">
                <img src="${ctx}/assets/images/team-2.png" alt="Thu Hằng - Nghệ nhân cắm hoa" loading="lazy"/>
                <h3>Thu Hằng</h3><p>Nghệ nhân cắm hoa</p>
            </div>
            <div class="col-6 col-md-3">
                <img src="${ctx}/assets/images/team-3.png" alt="Minh Châu - Nhà thiết kế" loading="lazy"/>
                <h3>Minh Châu</h3><p>Nhà thiết kế</p>
            </div>
            <div class="col-6 col-md-3">
                <img src="${ctx}/assets/images/team-4.png" alt="Phương Linh - Nghệ nhân cắm hoa" loading="lazy"/>
                <h3>Phương Linh</h3><p>Nghệ nhân cắm hoa</p>
            </div>
        </div>

        <h2>Dịch vụ nổi bật</h2>
        <div class="fs-service-table">
            <div><strong>Đám cưới</strong><span>từ 4.900.000₫ / gói</span><a href="${ctx}/products?category=6">Xem hoa cưới</a></div>
            <div><strong>Kỷ niệm</strong><span>từ 2.500.000₫ / gói</span><a href="${ctx}/products?sale=1">Xem ưu đãi</a></div>
            <div><strong>Sinh nhật</strong><span>từ 450.000₫ / gói</span><a href="${ctx}/products?category=1">Xem hoa sinh nhật</a></div>
        </div>
        <p>Hoa nhà LevTun giao hoa nhanh trong ngày tại nội thành, hỗ trợ chọn mẫu theo ngân sách và ghi thiệp miễn phí. Nếu bạn chưa biết chọn mẫu nào, hãy liên hệ hotline 0999 000 000 để được tư vấn.</p>
    </article>
</section>
