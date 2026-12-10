<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<section class="container fs-inner-page">
    <nav class="fs-breadcrumb" aria-label="Đường dẫn">
        <a href="${ctx}/home">Trang chủ</a><span>&gt;</span><span><c:out value="${policyTitle}"/></span>
    </nav>
    <article class="fs-text-page">
        <h1><c:out value="${policyTitle}"/></h1>
        <c:choose>
            <c:when test="${policyType == 'doi-tra'}">
                <p>Hoa nhà LevTun hỗ trợ đổi mẫu hoặc hoàn tiền khi hoa giao đến bị dập nát, héo rõ rệt, sai mẫu đã đặt hoặc thiếu phụ kiện/thiệp đi kèm do lỗi của cửa hàng.</p>
                <p>Quý khách vui lòng kiểm tra hoa ngay khi nhận và liên hệ hotline 0999 000 000 trong vòng 2 giờ kèm ảnh chụp tình trạng hoa. Sau khi xác nhận, Hoa nhà LevTun sẽ giao lại mẫu tương đương trong thời gian sớm nhất hoặc hoàn lại số tiền đã thanh toán.</p>
                <p>Trường hợp người nhận vắng mặt, địa chỉ giao không chính xác hoặc hoa đã được sử dụng/trưng bày lâu sau khi giao, cửa hàng không áp dụng đổi trả. Với hoa thiết kế riêng theo yêu cầu, Hoa nhà LevTun sẽ trao đổi phương án xử lý phù hợp nhất cho hai bên.</p>
            </c:when>
            <c:when test="${policyType == 'kiem-hang'}">
                <p>Khi nhận hoa, quý khách được kiểm tra mẫu hoa, số lượng, thiệp và phụ kiện đi kèm trước khi thanh toán hoặc ký nhận.</p>
                <p>Nếu phát hiện hoa dập nát, sai mẫu, thiếu thiệp/phụ kiện, quý khách có thể từ chối nhận và liên hệ ngay hotline 0999 000 000 để Hoa nhà LevTun xử lý đổi mẫu hoặc hủy đơn.</p>
                <p>Việc kiểm hàng không bao gồm tháo rời bó hoa, thay đổi thiết kế hoặc sử dụng hoa trước khi quyết định nhận hàng.</p>
            </c:when>
            <c:when test="${policyType == 'thanh-toan'}">
                <p>Hoa nhà LevTun hỗ trợ thanh toán khi nhận hoa (COD), chuyển khoản ngân hàng và các phương thức thanh toán điện tử được thông báo tại thời điểm đặt hàng.</p>
                <p>Với đơn hoa sự kiện, hoa cưới hoặc mẫu thiết kế riêng có giá trị lớn, cửa hàng có thể đề nghị đặt cọc trước để chuẩn bị hoa và lịch giao. Số tiền còn lại được thanh toán khi nhận hoa.</p>
                <p>Quý khách vui lòng kiểm tra tổng tiền, phí giao hàng nếu có và thông tin người nhận trước khi xác nhận đơn. Mọi thắc mắc về thanh toán, vui lòng liên hệ hotline 0999 000 000.</p>
            </c:when>
            <c:when test="${policyType == 'bao-mat'}">
                <p>Hoa nhà LevTun chỉ thu thập thông tin cần thiết để xử lý đơn hàng và liên hệ với khách hàng, gồm họ tên, email, số điện thoại, địa chỉ giao hoa và nội dung thiệp nếu có.</p>
                <p>Thông tin cá nhân không được bán hoặc chia sẻ cho bên thứ ba, trừ đơn vị giao hàng trong phạm vi cần thiết để giao hoa hoặc khi có yêu cầu hợp pháp từ cơ quan chức năng.</p>
                <p>Khách hàng có thể yêu cầu chỉnh sửa hoặc xóa thông tin cá nhân bằng cách liên hệ qua email levtun@example.com hoặc hotline 0999 000 000.</p>
            </c:when>
            <c:when test="${policyType == 'van-chuyen'}">
                <p>Hoa nhà LevTun giao hoa nhanh trong ngày tại khu vực nội thành TP. Hồ Chí Minh, tùy thuộc thời điểm đặt hàng, tình trạng hoa và điều kiện giao thông.</p>
                <p>Quý khách nên đặt trước ít nhất 2 giờ đối với mẫu có sẵn và đặt sớm hơn đối với hoa cưới, kệ hoa sự kiện hoặc mẫu thiết kế riêng. Cửa hàng sẽ gọi xác nhận trước khi giao.</p>
                <p>Nếu người nhận không có mặt, nhân viên giao hàng sẽ liên hệ người đặt để thống nhất thời gian giao lại. Phí giao hàng, nếu có, được thông báo rõ trước khi xác nhận đơn.</p>
            </c:when>
            <c:otherwise>
                <p>Hoa nhà LevTun cam kết sử dụng hoa tươi tuyển chọn trong ngày, cắm hoa thủ công và kiểm tra kỹ trước khi giao để mẫu hoa đến tay người nhận vẫn giữ được form dáng và màu sắc tốt nhất.</p>
                <p>Do hoa là sản phẩm tự nhiên, màu sắc và độ nở có thể chênh lệch nhẹ so với ảnh mẫu theo mùa. Hoa nhà LevTun sẽ thay thế bằng loại hoa tương đương về màu sắc, giá trị và phong cách khi loại hoa trong mẫu tạm hết.</p>
                <p>Nếu hoa bị dập nát hoặc héo rõ rệt ngay khi nhận do lỗi đóng gói/vận chuyển, quý khách vui lòng liên hệ trong vòng 2 giờ để được hỗ trợ đổi mẫu hoặc hoàn tiền theo chính sách đổi trả.</p>
            </c:otherwise>
        </c:choose>
    </article>
</section>
