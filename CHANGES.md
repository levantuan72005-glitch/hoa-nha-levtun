## ChatBot theo từ khóa + gộp bản cập nhật (2026-12-11)

- Nút nổi **ChatBot & shop** ở góc phải dưới có 2 tab: **ChatBot** và **Chat với shop**.
  ChatBot là bot theo từ khóa có sẵn (không dùng AI/API key): trả lời giá, phí giao hàng,
  thanh toán QR/COD, giờ mở cửa, đổi trả, cách đặt hàng; hiểu câu gõ không dấu
  (ví dụ "hoa sinh nhat duoi 500k") và gợi ý tối đa 4 sản phẩm thật trong database kèm
  ảnh, giá và link chi tiết theo dịp (sinh nhật, cưới, tặng mẹ...), loại hoa/màu và ngân sách.
  Có nút gợi ý nhanh; câu bot không hiểu sẽ hướng khách sang tab Chat với shop.
  Khách chưa đăng nhập dùng được ChatBot; chat trực tiếp với admin vẫn cần đăng nhập như cũ.
- Bản patch này gộp cả chat khách <-> admin, ChatBot và thanh toán QR: chỉ cần chạy
  **một** file `database/them-chatbot-qr.sql` cho database đang dùng (không cần chạy riêng
  `them-chat.sql` nữa), giải nén đè patch, push GitHub và deploy lại Render.

## Thanh toán QR demo + admin kiểm tra thanh toán (2026-12-11)

- Trang thanh toán chọn **Thanh toán khi nhận hàng (COD)** hoặc **Thanh toán QR (demo)**
  (thay cho VNPay demo cũ; đơn cũ ghi VNPAY tự hiển thị thành QR demo).
- Đơn QR: đặt hàng xong chuyển tới trang `/payment/qr?orderId=...` hiện mã QR, mã đơn và số tiền,
  kèm ghi chú demo không thanh toán tiền thật. Đơn **chỉ** được ghi nhận đã thanh toán khi khách
  bấm nút **"Tôi đã thanh toán"** (không tự động theo thời gian). Chưa thanh toán thì thanh toán lại
  được từ Đơn hàng của bạn / Tài khoản / Chi tiết đơn; đơn đã hủy không thanh toán được;
  đơn đã thanh toán mở lại trang QR sẽ thấy trạng thái đã thanh toán kèm thời gian.
- Đơn COD giữ trạng thái **Chưa thanh toán** cho tới khi admin xác nhận đã thu tiền.
- Admin > Đơn hàng: thêm lọc **Tất cả thanh toán / Đã thanh toán / Chưa thanh toán** (kết hợp được với
  tìm kiếm + lọc trạng thái + phân trang), cột tóm tắt sản phẩm, phương thức và nhãn Đã/Chưa thanh toán.
  Chi tiết đơn có thông tin thanh toán, thời gian thanh toán và nút **"Xác nhận đã thu tiền"**
  (có cả ở danh sách cho đơn chưa thanh toán, trừ đơn đã hủy). Doanh thu trên dashboard chỉ tính
  đơn đã thanh toán và chưa hủy.
- Database: bảng `orders` thêm `payment_status` (`unpaid`/`paid`, mặc định `unpaid`) và `paid_at`.
  **Cách cập nhật database đang dùng:** chạy `database/them-chatbot-qr.sql` 1 lần (phpMyAdmin cho
  MySQL ở máy; import lên TiDB cho bản online) — file này tạo bảng `chat_messages` nếu chưa có,
  thêm 2 cột trên nếu chưa có và đổi VNPAY cũ thành QR; không mất dữ liệu, chạy lại không lỗi.
  Cài mới hoàn toàn dùng `database/flowershop.sql` như cũ (đã có sẵn các cột/bảng).

## Chat khách hàng <-> admin (2026-12-11)

- Khách đã đăng nhập thấy nút **Chat với shop** ở góc phải dưới mọi trang bán hàng; chưa đăng nhập
  bấm nút sẽ sang trang đăng nhập. Khung chat hiện lịch sử, gửi tin, tự tải tin mới mỗi 3 giây
  và hiện số tin shop trả lời chưa đọc trên nút.
- Admin có thêm mục **Tin nhắn** trong trang quản trị (`/admin/chat`): danh sách khách đã nhắn
  (tên, email, tin cuối, thời gian, số chưa đọc), bấm vào khách để xem và trả lời; tin mới tự hiện
  mỗi 3 giây, mở cuộc trò chuyện là đánh dấu đã đọc. Admin không thấy nút chat ở trang bán hàng.
- Thêm bảng `chat_messages`. **Cách cập nhật database đang dùng:** chạy `database/them-chat.sql`
  1 lần (phpMyAdmin cho MySQL ở máy; import lên TiDB cho bản online) — chỉ tạo thêm bảng, không mất
  dữ liệu, chạy lại không lỗi. Cài mới hoàn toàn dùng `database/flowershop.sql` như cũ (đã có bảng).

## Bản Hoa nhà LevTun v6 (2026-12-11) — thêm 12 sản phẩm, tổng 36

- Thêm 12 sản phẩm mới (id 25–36): sen hồng, hồng trắng, ly vàng, cẩm tú cầu tím, baby sắc màu,
  tulip trắng hồng, mẫu đơn trắng, lan tím, đồng tiền, thạch thảo tím, giỏ hướng dương, giỏ hoa chúc mừng.
  Ảnh thật rõ nét từ Pexels, mỗi mẫu 2 ảnh cùng một mẫu (chính + cận cảnh hover), tên/giá khớp ảnh, giảm 5%.
- Trang chủ hiển thị nhiều sản phẩm hơn ở mỗi mục nhưng vẫn không trùng sản phẩm giữa các mục;
  giữ nguyên các sửa lỗi v3/v4/v5 (menu Về Hoa, gallery chi tiết chỉ 2 ảnh của chính sản phẩm, ảnh nét, không No Image).
- **Cách cập nhật:** giải nén vào thư mục mới riêng; nếu chưa chạy `cap-nhat-levtun-v4.sql`/`cap-nhat-levtun-v5.sql`
  thì chạy trước, rồi chạy `database/them-san-pham-v6.sql` 1 lần trong phpMyAdmin (thêm 12 sản phẩm,
  chạy lại không lỗi, không mất đơn hàng); mở project trong NetBeans, **Clean and Build** rồi **Run**,
  trình duyệt **Ctrl+F5**. Cài mới hoàn toàn dùng `database/flowershop.sql` (đủ 36 sản phẩm).

## Bản Hoa nhà LevTun v2 (2026-12-10) — đọc trước khi chạy

- Sửa lỗi hover đổi sang hoa khác: 24 sản phẩm đều có ảnh chính + ảnh hover là góc khác/cận cảnh của **cùng một mẫu hoa**.
  12 mẫu dùng ảnh Lê gửi (bình đào đông, giỏ hoa hồng, lẵng mẫu đơn, lan hồ điệp, cây thông Noel, bó hồng phấn lớn,
  bó xanh trắng, bó cánh thiên thần, bó ly hồng giấy xanh, giỏ hoa nhiều màu, bó hồng đỏ giấy đen, bó ly hồng giấy trắng)
  đã cắt bỏ dải thumbnail/icon của ảnh chụp màn hình; 12 mẫu còn lại tìm thêm tương tự (hướng dương, tulip, hoa cưới,
  cẩm chướng, hoa thầy cô, hộp hoa, hồng vàng, hoa baby, hồng tím, cúc họa mi, giỏ tone cam) từ Pexels rõ nét.
- Logo mới đẹp hơn: "Hoa nhà" viết script Great Vibes màu hồng tro, "LevTun" serif Playfair Display giãn chữ,
  biểu tượng hoa SVG nhỏ và dòng phụ FLOWER SHOP; áp dụng header, menu mobile, footer, admin và favicon hoa.
- Tên/giá 24 sản phẩm đặt lại khớp đúng ảnh thật; vẫn có section Giảm giá hôm nay (giảm 5%).
- **Cách cập nhật:** giải nén vào thư mục mới riêng, mở phpMyAdmin chọn database `flowershop`, chạy
  `database/cap-nhat-levtun-v2.sql` 1 lần (chỉ UPDATE, không mất đơn hàng), mở project trong NetBeans,
  **Clean and Build** rồi **Run**, trình duyệt **Ctrl+F5**. Ảnh đổi tên hậu tố `-v2` nên không bị cache ảnh cũ.
- Cài mới hoàn toàn vẫn dùng `database/flowershop.sql`. Mật khẩu mẫu vẫn lưu thuần theo yêu cầu đồ án.

## Bản Hoa nhà LevTun (2026-12-10)

- Thương hiệu đổi thành **Hoa nhà LevTun**; email liên hệ `levtun@example.com`, hotline/địa chỉ giữ nguyên.
- 24 sản phẩm được đặt tên thơ/tên dễ thương, giá khuyến mãi thực tế; trang chủ thêm section **Giảm giá hôm nay** sau hero.
- Ảnh bó/giỏ/kệ hoa thật tải từ Pexels, đổi đuôi .png sang .jpg, script cập nhật tự đổi trong DB; ảnh sản phẩm 1000×1250, banner 1920×840.
- Nếu đã nhập SQL 14 bảng trước đó: giải nén thư mục mới, chạy `database/cap-nhat-levtun.sql` 1 lần trong phpMyAdmin, mở project trong NetBeans, Clean and Build, Run, rồi Ctrl+F5. Không cần nhập lại toàn bộ SQL và không mất đơn hàng.
- Cài mới hoàn toàn vẫn dùng `database/flowershop.sql`. Mật khẩu mẫu vẫn lưu thuần theo yêu cầu đồ án.

# CHANGES.md — Những gì đã bổ sung & chỉnh sửa so với bản gốc

## Bản fixed lỗi giao diện 10/12/2026 (đọc trước khi chạy)

- Nguyên nhân bản trước hiện nền xanh lá/logo serif/menu xổ toàn trang: trình duyệt/Tomcat
  giữ CSS cũ theo cùng URL `assets/css/flower.css`. Bản fixed đổi tên file CSS/JS thành
  `hoa-xinh-20261210.css/js` và `admin-hoa-20261210.css/js`, kèm `?v=20261210-2`, và thêm
  CSS critical ẩn sẵn search overlay/drawer/mega menu/icon.
- **Cách chạy đúng:** giải nén vào **thư mục mới riêng** (không chép đè thư mục project cũ),
  đóng project cũ trong NetBeans, mở đúng thư mục mới, **Clean and Build** rồi **Run**.
  Trên trình duyệt bấm **Ctrl+F5**. Nếu vẫn thấy xanh lá: Stop Tomcat trong NetBeans
  (Services > Servers > Apache Tomcat > Stop) rồi Run lại, và kiểm tra đang mở đúng
  thư mục mới chưa.
- Đã thay các ảnh sản phẩm sai nội dung (ảnh trừu tượng, cọ trang điểm, cây nha đam,
  ảnh game/bàn phím, lá cây...) bằng ảnh hoa thật sẵn có trong project.
- CSDL: nếu đã nhập SQL 14 bảng của bản trước thì không cần nhập lại; chỉ cần nhập lại
  nếu muốn dữ liệu mẫu mới nhất.



## Cập nhật 10/12/2026 — Dựng lại theo source code Kicap, thay keycap bằng hoa

Theo file source Kicap chủ project tải từ GitHub, bản này dịch cấu trúc component/chức năng
của source (React/Vite) sang Java JSP/Servlet + MySQL, thay keycap/bàn phím bằng hoa và giữ
thương hiệu Hoa nhà LevTun. Không sao chép logo, ảnh keycap, font, thông tin doanh nghiệp hay văn
bản dài của mẫu. Mật khẩu vẫn lưu thuần, so khớp trực tiếp, không băm.

- **Khung chung**: container 1170px, màu #1c1c1c/#c9d6df, mega menu Sản phẩm nhiều cột,
  drawer mobile, search overlay, toast thêm giỏ, footer 4 cột, nút lên đầu trang.
- **Trang chủ**: hero slider autoplay 5 giây → carousel Sản phẩm mới/Hoa sinh nhật/Hoa sự kiện
  → khối Mẫu hoa mới nhất shop-the-look 2 slide → Hoa cảm ơn/Quà tặng & hoa theo dịp →
  Tin tức Hoa nhà LevTun. Carousel desktop 4/tablet 3/mobile 2, nút điều hướng, căn giữa khi ít sản phẩm.
- **Thẻ/chi tiết sản phẩm**: badge `-x%`, ảnh trước/sau hover, nhãn danh mục, nút
  Thêm vào giỏ hàng/Tùy chọn/Hết hàng; chi tiết có gallery thumbnail/zoom, SKU, hộp giá,
  biến thể Nhỏ/Vừa/Lớn với giá/tồn/SKU riêng, chọn số lượng, liên quan carousel.
- **Giỏ/thanh toán**: giỏ lưu biến thể; checkout email/người nhận/điện thoại/địa chỉ/
  tỉnh-thành/ghi chú, phí ship 30.000₫ (miễn phí từ 1.000.000₫), COD/VNPay demo và
  trang kết quả giao dịch ghi rõ demo.
- **Tài khoản**: `/account` tab Thông tin/Đơn hàng/Đổi mật khẩu/Địa chỉ; sổ địa chỉ
  thêm/sửa/xóa/mặc định. Đăng nhập/đăng ký/quên mật khẩu giữ bố cục mẫu; social/email demo.
- **Admin**: layout sidebar tối #363f4d 270px thu gọn, header 50px, dashboard thống kê +
  biểu đồ doanh thu 7 ngày + đơn mới; CRUD sản phẩm/biến thể/ảnh phụ, danh mục, slides banner,
  nhà cung cấp, shipper, khách hàng khóa/mở/xóa có kiểm tra, đơn hàng gán shipper.
- **CSDL mới**: bảng `sliders`, `product_variants`, `addresses`, `suppliers`, `shippers`;
  cột `products.image_back/sku`, `users.status`, `orders.email/province/payment_method/
  shipping_fee/id_shipper`, `order_items.id_variant/variant_name/sku`; seed 3 slider,
  18 biến thể cho 6 sản phẩm, nhà cung cấp/shipper/địa chỉ mẫu. **Bắt buộc chạy lại SQL.**
- **Giới hạn**: chưa chạy thử Tomcat/MySQL thật; mới biên dịch JDK 21 và rà soát JSP/JS/route.
  VNPay/social login/email quên mật khẩu là demo, chưa kết nối dịch vụ thật.

## Cập nhật 10/12/2026 — Làm lại y hệt cấu trúc trang mẫu KICAP, thay keycap bằng hoa

Theo yêu cầu mới nhất, bản này không chỉ lấy phong cách mà bám sát cấu trúc/trang/chức năng
của trang mẫu https://kicapvn.vercel.app/, chỉ thay sản phẩm/hình keycap bằng hoa và giữ
thương hiệu/thông tin Hoa nhà LevTun. Nội dung tiếng Việt tự viết; không sao chép logo, thông tin
doanh nghiệp, hotline, địa chỉ hay văn bản của trang mẫu. Mật khẩu vẫn lưu thuần trong SQL,
code so khớp trực tiếp, không băm.

- **Khung chung**: header hotline trái/logo Hoa nhà LevTun giữa/Tài khoản/Giỏ hàng + badge tròn/
  kính lúp phải; menu 4 mục trải đều Trang chủ | Sản phẩm ∨ | Bài viết | Về Hoa nhà LevTun ∨,
  active/hover xanh xám nhạt, dropdown danh mục hoa thật và Giới thiệu/Liên hệ/Đổi trả/Vận chuyển.
  Họa tiết hoa hai mép ngoài container, ẩn trên màn hình nhỏ. Breadcrumb ở các trang trong.
- **Trang chủ**: bỏ hero/dải dịch vụ/thống kê/bảng giá/đội ngũ/danh mục tile; vào thẳng
  6 section Sản phẩm mới → Hoa sinh nhật → Bộ sưu tập hoa sự kiện → Hoa tươi mới nhất →
  Hoa cảm ơn → Quà tặng & hoa theo dịp, rồi Tin tức Hoa nhà LevTun. Mỗi section có lưới sản phẩm/
  bài viết thật và nút đen “Xem tất cả . …” dẫn tới trang Sản phẩm đã lọc tương ứng.
- **Trang Sản phẩm `/products`** (mới): carousel ảnh hoa 3 chấm, tiêu đề + dòng phụ,
  sidebar cây danh mục và khối Tìm theo (Hàng có sẵn, checkbox 8 danh mục hoa,
  checkbox giá Dưới 300.000₫ / 300.000–500.000₫ / 500.000–800.000₫ / Trên 800.000₫),
  radio sắp xếp Hàng mới/Tên A-Z/Tên Z-A/Giá thấp đến cao/Giá cao đến thấp,
  lọc/sắp xếp/phân trang 12 sản phẩm/trang bằng GET và giữ trạng thái đã chọn.
  Link cũ `/home?id_category=...`, `/home?sale=1`, `/home?q=...` tự chuyển sang
  `/products` hoặc `/search`.
- **Tìm kiếm**: kính lúp mở thanh trắng trượt xuống phủ trên cùng, nền sau phủ xám,
  placeholder “Bạn cần tìm gì hôm nay?”, nút tìm và X đóng; trang `/search` có breadcrumb,
  lưới kết quả và thông báo “Không tìm thấy sản phẩm nào với từ khóa trên.” khi rỗng.
- **Tài khoản**: đăng nhập/đăng ký breadcrumb + form căn giữa 480px; đăng ký Họ*/Tên*/
  Email*/Số điện thoại*/Mật khẩu* (gộp Họ + Tên vào cột `users.name`), quên mật khẩu ở
  `/forgot-password`. Nút Facebook/Google hiển thị như mẫu nhưng bấm vào hiện thông báo
  demo chưa kết nối. Quên mật khẩu kiểm tra email tồn tại và hiện thông báo đã gửi hướng dẫn,
  nhưng **chưa gửi email thật**.
- **Bài viết**: `/blogs` lưới 3 cột, `/blog?id=...` breadcrumb, H1 in hoa căn giữa,
  meta đăng bởi/ngày, nội dung 1 cột, Tags, bài trước/bài tiếp theo, bình luận và form
  viết bình luận lưu thật vào CSDL. Seed 4 bài về chăm sóc hoa, ý nghĩa hoa,
  chọn hoa sinh nhật và hoa cưới cầm tay.
- **Về Hoa nhà LevTun/chính sách**: `/about` gồm giới thiệu, đội ngũ và dịch vụ nổi bật dạng tối giản;
  `/contact` form căn giữa lưu thật vào CSDL; 6 trang `/policy?type=...` gồm đổi trả hoàn tiền,
  kiểm hàng, thanh toán, bảo mật, vận chuyển và cam kết chất lượng hoa.
- **Footer 4 cột**: thương hiệu/liên hệ Hoa nhà LevTun; Chính sách khách hàng 6 link;
  Đăng ký nhận tin lưu thật vào CSDL, chống trùng email, kèm nhãn COD/Visa/Mastercard/PayPal;
  Liên kết mạng xã hội Facebook/YouTube/Shopee dạng SVG. Có copyright căn giữa và nút Lên đầu trang.
- **CSDL mới**: thêm `blog_posts`, `blog_comments`, `contact_messages`,
  `newsletter_subscribers` (utf8mb4, khóa ngoại bình luận → bài viết ON DELETE CASCADE).
  Giữ nguyên bảng/dữ liệu cũ: 24 sản phẩm, 8 danh mục, tài khoản mẫu và mật khẩu plaintext.
  **Bắt buộc chạy lại toàn bộ `database/flowershop.sql`.**
- **Java mới**: `ProductsServlet`, `SearchServlet`, `BlogServlet`, `PageServlet`,
  `ForgotPasswordServlet`, `NewsletterServlet`, `ContentDao/ContentImpl`,
  model `BlogPost/BlogComment`; `ProductDao.filterProducts` cho lọc nhiều danh mục/giá;
  `AuthFilter` gắn danh mục/giỏ hàng cho trang công khai mới, vẫn chặn cart/checkout/admin.
- **Giới hạn**: chưa chạy thử Tomcat/MySQL thật; mới biên dịch và rà soát code/JSP.
  Social login và email quên mật khẩu là demo như ghi ở trên.

## Cập nhật 10/12/2026 — Giao diện tối giản trắng – đen (tham khảo bố cục KICAP)

Theo yêu cầu của chủ project, giao diện được chuyển từ phong cách Rosebud sang phong cách
tối giản trắng – đen – xám tham khảo bố cục trang mẫu KICAP (chỉ lấy bố cục/phong cách,
không sao chép thương hiệu hay nội dung của trang mẫu). **Chỉ sửa JSP/CSS và tài liệu —
không sửa bất kỳ file Java/SQL nào, giữ nguyên 100% chức năng/route hiện có và cơ chế
mật khẩu lưu thuần (plaintext), so khớp trực tiếp, không băm.**

- **`web/assets/css/flower.css`** — viết lại toàn bộ: nền trắng, chữ đen/xám, sans-serif hệ thống
  (bỏ Google Fonts), tiêu đề/menu/nút in hoa giãn chữ, nút đen hình chữ nhật chữ trắng,
  viền mảnh `#e5e5e5`, bo góc tối thiểu, rất ít bóng đổ. Giữ nguyên tên lớp `.fs-*` và ánh xạ
  các biến CSS cũ sang tông đen/xám để mọi trang (chi tiết, giỏ hàng, thanh toán,
  đăng nhập/đăng ký, hồ sơ, đơn hàng, wishlist, admin, bảng/form) đồng bộ.
- **`web/inc/header.jsp`** — header kiểu mẫu: hotline bên trái, logo chữ **Hoa nhà LevTun** căn giữa,
  bên phải là Tài khoản (dropdown: hồ sơ, đơn hàng, yêu thích; thêm/sửa sản phẩm và quản lý
  đơn khi là admin; đăng nhập/đăng ký khi chưa đăng nhập), Giỏ hàng kèm badge số lượng và
  nút tìm kiếm xổ xuống (giữ nguyên form GET `/home` với `id_category` + `q`). Menu chính căn giữa
  4 mục in hoa: Trang chủ | Sản phẩm (dropdown danh mục thật từ CSDL) | Khuyến mãi |
  Về Hoa nhà LevTun (Giới thiệu/Đội ngũ/Bảng giá/Liên hệ).
- **`web/inc/_hero.jsp`** — bỏ slider hero lớn, thay bằng dải dịch vụ mảnh 3 mục
  (giao trong ngày / thiệp miễn phí / thanh toán khi nhận hoa) để sản phẩm xuất hiện sớm.
- **`web/inc/_home.jsp`** — trang chủ xếp section dọc kiểu mẫu: Sản phẩm mới (8 sản phẩm) →
  Hoa sinh nhật → Hoa sự kiện → Khuyến mãi hot → Danh mục hoa (8 danh mục thật) → Giới thiệu
  (`id="gioi-thieu"`) → thống kê nền đen → Bảng giá dịch vụ (`id="bang-gia"`, 3 gói giữ nguyên
  giá và link) → Đội ngũ (`id="doi-ngu"`, ảnh chuyển đen trắng, rê chuột hiện màu).
  Tiêu đề section căn giữa in hoa với một phần in đậm; mỗi section sản phẩm có nút đen
  "Xem tất cả . [tên section]" dẫn đúng filter/danh mục hiện có.
- **`web/WEB-INF/tags/productCard.tag`** — thẻ sản phẩm tối giản: ảnh dọc 4:5, nhãn đen
  "Giảm x%" (tiếng Việt), tên in hoa, giá đen/giá cũ xám, nút đen "Thêm vào giỏ",
  nút yêu thích viền đen, trạng thái "Hết hàng"; giữ nguyên form giỏ hàng/wishlist và link chi tiết.
- **`web/inc/footer.jsp`** — footer 4 cột nền xám nhạt: thương hiệu + liên hệ thật sẵn có,
  Hỗ trợ khách hàng, Danh mục hoa, Dịch vụ & thanh toán (COD/giao trong ngày/thiệp miễn phí,
  không có form giả); giữ nguyên neo `id="lien-he"`.
- Chỉnh nhỏ đồng bộ: nút Hủy đơn/Xóa sản phẩm bỏ nền đỏ nội tuyến, dùng lớp `fs-btn-danger`
  trắng viền đen; nhãn giảm giá ở trang chi tiết đổi sang "Giảm x%"; bỏ biểu tượng hoa ở
  tiêu đề đăng nhập/đăng ký.
- **Kiểm chứng**: biên dịch sạch 35 file Java → 36 file class, 0 lỗi (Temurin JDK 21);
  rà soát cân bằng thẻ JSTL toàn bộ JSP/tag không lỗi; đối chiếu 23 form trước/sau —
  action/method/tên input giống hệt nhau; không file Java/SQL nào bị thay đổi.
  Giới hạn: chưa chạy thử Tomcat/MySQL thật; cần chạy lại `database/flowershop.sql`,
  kiểm tra `PASS` root trong `Constants.java` nếu MySQL có mật khẩu, rồi Run bằng NetBeans.

Ngày thực hiện: 04/12/2026. Project gốc: `flowershop` (Java JSP/Servlet, NetBeans, Tomcat 10.1, MySQL).
## Cập nhật 04/12/2026 — Làm lại giao diện theo phong cách Rosebud (tiếng Việt)

Theo yêu cầu của chủ project, toàn bộ giao diện được làm lại theo mẫu theme bán hoa "Rosebud"
(chỉ thay phần hiển thị — **không sửa file Java/SQL, giữ nguyên 100% chức năng hiện có**):

- **`web/assets/css/flower.css`** — viết lại hoàn toàn theo phong cách mới: nền kem/hồng phấn
  `#fdf3ec`/`#fbf1ea`, chữ đen mực `#2f2a26`, điểm nhấn hồng đất `#b76e79`; font Playfair Display
  (tiêu đề), Great Vibes (viết tay), Jost (nội dung). **Giữ nguyên mọi tên lớp `.fs-*`** và các biến
  CSS cũ (`--fs-green*`, `--fs-price` được ánh xạ sang tông mới) để không vỡ bất kỳ trang nào,
  đồng thời bổ sung lớp mới cho hero/pricing/stats/team.
- **`web/inc/header.jsp`** — header kiểu mẫu: thanh tài khoản mảnh, logo viết tay "Hoa nhà LevTun",
  menu chữ HOA cách chữ rộng gồm Trang chủ, **Trang ▾** (Giới thiệu / Đội ngũ / Bảng giá / Liên hệ —
  trỏ neo trên trang chủ), **Danh mục ▾** (danh mục thật từ CSDL), Khuyến mãi, Sản phẩm, Yêu thích,
  giỏ hàng có badge số lượng. Form tìm kiếm được giữ nguyên chức năng (GET `/home` với
  `id_category` + `q`) và chuyển thành một hàng mảnh dưới header. Nạp Google Fonts
  (Playfair Display, Great Vibes, Jost) kèm font dự phòng Georgia/serif.
- **`web/inc/_hero.jsp`** — slider toàn chiều ngang dùng ảnh `banners/slide1.jpg`, `slide2.jpg`:
  ảnh hoa lớn làm tối, dòng viết tay trắng + tiêu đề serif chữ HOA + nút viền trắng "Xem thêm",
  mũi tên chuyển slide hai bên (Bootstrap carousel).
- **`web/inc/_home.jsp`** — khi không lọc, hiển thị lần lượt: hero → **Giới thiệu**
  (`id="gioi-thieu"`, 2 cột + họa tiết hoa mờ nền) → **Bảng giá dịch vụ** (`id="bang-gia"`, 3 thẻ:
  Đám cưới 4.900.000₫ → danh mục Hoa cô dâu; Kỷ niệm 2.500.000₫ → trang khuyến mãi;
  Sinh nhật 450.000₫ → danh mục Hoa sinh nhật) → **dải thống kê** nền ảnh hoa hồng
  (24+ mẫu hoa / 8 danh mục / 350+ đơn đã giao / 98% hài lòng) → section sản phẩm với kicker +
  tiêu đề "Những mẫu hoa tuyệt vời" (giữ nguyên tab lọc danh mục + lưới sản phẩm cũ) →
  khuyến mãi hot + 2 banner ngang (giữ nguyên) → **Đội ngũ** (`id="doi-ngu"`). Khi đang lọc/tìm kiếm,
  trang vẫn chỉ hiển thị danh sách + phân trang như cũ (`_listing.jsp`).
- **`web/inc/footer.jsp`** — footer tối màu 4 cột (thương hiệu, danh mục, khám phá, liên hệ),
  giữ nguyên neo `id="lien-he"`.
- **`web/WEB-INF/tags/productCard.tag`** — nhãn giảm giá đổi thành "Sale −x%" ở góc ảnh kiểu mẫu;
  giữ nguyên form thêm giỏ, link chi tiết, nút yêu thích và xử lý hết hàng.
- **Ảnh đội ngũ mới** `web/assets/images/team-1.png` … `team-4.png`: 4 ảnh chân dung phụ nữ tải từ
  Unsplash (photo-1494790108377-be9c29b29330, photo-1438761681033-6461ffad8d80,
  photo-1544005313-94ddf0286df2, photo-1531123897727-8f129e1688ce), kiểm chứng ảnh thật > 30 KB,
  crop vuông 800×800 bằng Pillow. Thành viên: Ngọc Anh (Người sáng lập), Thu Hằng (Nghệ nhân cắm hoa),
  Minh Châu (Nhà thiết kế), Phương Linh (Nghệ nhân cắm hoa).
- Mọi chữ mới hiển thị đều là **tiếng Việt có dấu**; rà soát các trang inc còn lại — không còn nhãn
  tiếng Anh (chỉ giữ chữ "Sale" trên nhãn giảm giá như mẫu và tên thương hiệu).
- Kiểm chứng: rà soát thủ công cân bằng thẻ JSTL trong các file đã sửa, đối chiếu attribute với
  servlet (không attribute nào bị mất), biên dịch lại toàn bộ 35 file Java bằng JDK 21 — **sạch, 0 lỗi**.
  Giới hạn: máy không có Tomcat/MySQL nên chưa chạy server thật; cần mở project bằng NetBeans và Run
  để kiểm thử giao diện thực tế.

## Cập nhật 04/12/2026 (bản zip trước) — Lưu mật khẩu thuần, không băm

Theo yêu cầu của chủ project, toàn bộ cơ chế mật khẩu đã đổi sang **lưu văn bản thuần (plaintext)**:

- `database/flowershop.sql`: cột `users.password` đổi thành `VARCHAR(100)`; tài khoản mẫu lưu thẳng `admin123` / `123456` (bỏ `SHA2(...)`).
- `UserImpl.findUser`: so khớp trực tiếp `password = ?` với mật khẩu người dùng nhập.
- `UserImpl.insert` (đăng ký): lưu thẳng mật khẩu, bỏ `SHA2(?,256)`.
- `UserImpl.changePassword` (đổi mật khẩu ở `/profile`): kiểm tra và lưu mật khẩu thuần.
- Nhờ vậy file SQL, đăng ký, đăng nhập và đổi mật khẩu nay **nhất quán một cơ chế** (bản gốc vốn lệch nhau: code so mật khẩu thuần nhưng dữ liệu mẫu trong SQL lại băm SHA2, khiến tài khoản mẫu không đăng nhập được).
- Đồng thời sửa một lỗi nghiêm trọng trong bản zip trước: câu SQL đăng nhập/đổi mật khẩu trong `UserImpl` bị hỏng chuỗi so khớp mật khẩu — bản zip này đã sửa và kiểm chứng lại từng ký tự trong file.

Lưu ý: lưu mật khẩu thuần chỉ phù hợp cho bài tập/demo học tập, không dùng cho hệ thống thật.


File zip mới chứa đúng 1 thư mục gốc `flowershop/`, đã loại `build/` và `dist/` (NetBeans tự build lại khi Run).

---

## 1. Hình ảnh thật (thay toàn bộ tranh minh họa)

- **Đã thay 16/16 ảnh sản phẩm cũ + 7/7 banner** bằng ẢNH HOA THẬT tải từ Unsplash
  (`images.unsplash.com`, Unsplash License — miễn phí sử dụng), giữ nguyên tên file `.png` cũ
  để không phải sửa dữ liệu. Ảnh sản phẩm xử lý bằng Pillow về **900×900**; banner đúng kích thước hiển thị:
  slide 920×500, small 460×230, tall 420×760, wide 900×340. Mọi file đều được kiểm chứng bằng lệnh `file`
  (là ảnh thật) và dung lượng sau xử lý đều > 130 KB (trừ ảnh placeholder).
  Chi tiết nguồn từng ảnh: xem bảng trong quá trình bàn giao (mục "Nguồn ảnh" cuối file này).
- **Thêm 8 sản phẩm mới** (có ảnh thật riêng 900×900): Đồng tiền hồng rực rỡ, Bó hoa vàng nắng mai,
  Cát tường tím mộng mơ, Thạch thảo tím thủy chung, Lan trắng tinh khôi, Tulip đỏ tình yêu,
  Cúc họa mi trắng trong trẻo, Mẫu đơn hồng cao cấp — rải ở các danh mục 1, 2, 3, 4, 5.
- **Thêm `web/assets/images/no-image.png`** (placeholder tự tạo bằng Pillow) và sửa
  `productCard.tag`, trang chi tiết, trang quản lý sản phẩm để tự dùng ảnh này khi ảnh trống/lỗi tải (`onerror`).
- Lưu ý về độ khớp chủ đề: một số ảnh là "gần đúng" vì không có ảnh miễn phí đúng chủ đề Việt Nam
  (lẵng/kệ hoa khai trương dùng ảnh bó hoa chúc mừng nhiều màu; hoa baby trắng dùng ảnh hoa trắng nhỏ;
  "Bó hoa vàng nắng mai" dùng ảnh hoa vàng họ hướng dương). Tất cả đều là ảnh hoa thật, không còn tranh vẽ.
  Riêng `tulip-do-tinh-yeu.jpg` dùng cùng ảnh gốc tulip với `tulip-cam-on-thay-co.jpg` nhưng crop khác vùng
  (bản đầu bị trùng 100% với ảnh 20/11, đã sửa).

## 2. Chức năng mới

| # | Chức năng | Đường dẫn | Ghi chú |
|---|-----------|-----------|---------|
| 1 | Mô tả sản phẩm | — | Cột `description` mới (xem mục 3), hiển thị ở trang chi tiết, nhập được khi thêm/sửa sản phẩm |
| 2 | Trang chi tiết sản phẩm | `/product?id=` | Ảnh lớn, giá/% giảm, mô tả, tồn kho, chọn số lượng thêm vào giỏ, sản phẩm liên quan cùng danh mục. Bấm ảnh/tên trong thẻ sản phẩm là mở được |
| 3 | Admin quản lý sản phẩm | `/admin/products` | Danh sách tất cả (kể cả đã ẩn), sửa (kèm upload ảnh mới tùy chọn, sửa mô tả/trạng thái), ẩn/hiện, xóa (nếu sản phẩm đã có trong đơn hàng thì tự ẩn thay vì xóa hẳn để không vỡ khóa ngoại) |
| 4 | Lịch sử đơn hàng của khách | `/orders` | Danh sách đơn + trang chi tiết đơn; **hủy đơn** khi trạng thái = Mới, hoàn tồn kho trong transaction. Trạng thái dịch tiếng Việt: Mới / Đã xác nhận / Đang giao / Hoàn thành / Đã hủy |
| 5 | Admin quản lý đơn hàng | `/admin/orders` | Xem mọi đơn + chi tiết, đổi trạng thái (hủy sẽ hoàn tồn kho; mở lại đơn đã hủy sẽ trừ lại) |
| 6 | Hồ sơ cá nhân | `/profile` | Sửa họ tên + số điện thoại (chặn trùng số với tài khoản khác), đổi mật khẩu (kiểm tra mật khẩu cũ, băm SHA-256 trong SQL như cơ chế đăng nhập sẵn có) |
| 7 | Sắp xếp + phân trang + lọc giá | `/home` | `sort=newest\|price-asc\|price-desc\|best-discount`, lọc `min`/`max`, phân trang **12 sản phẩm/trang** giữ nguyên bộ lọc. `search()` cũ giữ nguyên để tương thích ngược |
| 8 | Danh sách yêu thích | `/wishlist` | Lưu trong session, thêm từ thẻ sản phẩm/trang chi tiết, trang xem + xóa |

Kỹ thuật đi kèm: thêm model `Order`, `OrderItem`; `ProductDao` thêm `update/delete/findRelated/search` nâng cao;
`OrderDao` thêm `findByUser/findAll/find/findItems/cancel/updateStatus`; `UserDao` thêm `findById/updateProfile/changePassword`;
đăng ký mọi path mới vào `AuthFilter` (cần đăng nhập: `/orders`, `/profile`; chỉ admin: `/admin/products`, `/admin/orders`);
thêm link điều hướng trong `header.jsp` (Hồ sơ, Đơn hàng của tôi, Yêu thích, Quản lý sản phẩm, Quản lý đơn hàng).

**Sửa thêm 1 lỗi của bản gốc:** `UserImpl.insert` lưu mật khẩu thô trong khi `findUser` so sánh với `SHA2(?,256)`
→ tài khoản mới đăng ký xong sẽ không đăng nhập được. Đã sửa insert thành `SHA2(?,256)`.

## 3. Thay đổi cơ sở dữ liệu (`database/flowershop.sql`)

- Bảng `products` thêm cột **`description TEXT NULL`**.
- Seed: bổ sung mô tả 1–2 câu cho **toàn bộ 16 sản phẩm cũ** và **8 sản phẩm mới** (tổng 24 sản phẩm).
- Tài khoản mẫu giữ nguyên: admin `admin@flowershop.vn / admin123`, khách `an@example.com / 123456`.
- Chạy lại toàn bộ file SQL này để tạo CSDL mới (file có sẵn DROP TABLE nên chạy lại là sạch).

## 4. Kiểm chứng biên dịch (BẮT BUỘC — đã làm)

- Máy không có Java sẵn → đã tải **Temurin JDK 21.0.13.1 (tar.gz)** về `tools/` và dùng `javac` của nó.
- Tải từ Maven Central: `jakarta.servlet-api-6.0.0.jar`, `jakarta.servlet.jsp-api-3.1.1.jar`,
  `jakarta.servlet.jsp.jstl-api-3.0.1.jar`; cộng các jar sẵn có trong `web/WEB-INF/lib`
  (jstl impl 3.0.1, mysql-connector-j 8.4.0).
- Lệnh biên dịch (chạy tại thư mục chứa project):

```
javac -encoding UTF-8 \
  -cp tools/jakarta.servlet-api-6.0.0.jar:tools/jakarta.servlet.jsp-api-3.1.1.jar:tools/jakarta.servlet.jsp.jstl-api-3.0.1.jar:project/web/WEB-INF/lib/jakarta.servlet.jsp.jstl-3.0.1.jar:project/web/WEB-INF/lib/mysql-connector-j-8.4.0.jar \
  -d /tmp/fs_classes @sources.txt   # sources.txt = toàn bộ 35 file .java trong src/java
```

- **Kết quả: biên dịch SẠCH, 0 lỗi, 0 cảnh báo — 35 file nguồn → 36 file .class**
  (26 file gốc + 9 file mới: ProductDetailServlet, OrdersServlet, AdminOrdersServlet, AdminProductsServlet,
  ProfileServlet, WishlistServlet, model Order, model OrderItem, WishlistUtils).
- JSP: đã kiểm tra thủ công tính nhất quán (cân bằng thẻ JSTL, tên attribute khớp giữa servlet và JSP,
  mọi forward đều có file view + inc tương ứng) và sửa 1 lỗi logic phát hiện khi rà soát
  (nút thêm giỏ ở trang chi tiết quay về sai trang → đã nới validation tham số `back` trong CartServlet).

## 5. Chưa làm được / giới hạn

- **Chưa chạy thử bằng Tomcat + MySQL thật** trên máy này (máy không có Tomcat/MySQL) — mới dừng ở mức
  biên dịch sạch + rà soát code/JSP. Cần chạy file SQL, mở project bằng NetBeans và Run để kiểm thử thực tế;
  nếu có lỗi runtime ở trang nào, gửi lại thông báo lỗi để sửa tiếp.
- Ảnh: một số ảnh "gần đúng chủ đề" như đã ghi ở mục 1; muốn đúng tuyệt đối (lẵng/kệ hoa khai trương kiểu Việt Nam)
  thì nên tự chụp hoặc mua ảnh stock có bản quyền.
- Chưa có: thanh toán online, gửi email xác nhận đơn, quên mật khẩu, đánh giá/bình luận sản phẩm, thống kê doanh thu cho admin.

## 6. Nguồn ảnh (Unsplash, `images.unsplash.com/photo-<id>`)

Sản phẩm cũ: rose-pastel `1508610048659-a06b669e3321`, hướng dương `1597848212624-a19eb35e2651`,
lẵng khai trương `1526047932273-341f2a7631f9`, cẩm tú cầu `1591886960571-74d43a9d4166`,
tulip cảm ơn `1582794543139-8ac9cb0f7b11`, hoa tặng mẹ `1490750967868-88aa4486c946`,
hồng đỏ `1518895949257-7621c3c786d7`, ly trắng `1509423350716-97f9360b4e09`,
hoa cưới `1454262041357-5d96f50a2f27`, kệ hoa `1494972308805-463bc619d34e`,
hộp hoa 8/3 `1526045478516-99145907023c`, hoa 20/10 `1487530811176-3780de880c2d`,
hoa 20/11 `1520763185298-1b434c919102`, baby trắng `1522383225653-ed111181a951`,
cẩm chướng `1536882240095-0379873feb4e`, lan hồ điệp `1496857239036-1fb137683000`.
Banner: slide1 `1561181286-d3fee7d55364`, slide2 `1519378058457-4c29a0a2efac`, small1 `1567095761054-7a02e69e5c43`,
small2 `1496062031456-07b8f162a322`, tall `1465146344425-f00d5f5c8f07`, wide1 `1457089328109-e5d9bd499191`,
wide2 `1470509037663-253afd7f0f51`.
Sản phẩm mới: đồng tiền `1562690868-60bbe7293e94`, hoa vàng nắng mai `1502977249166-824b3a8a4d6d`,
cát tường `1462275646964-a0e3386b89fa`, thạch thảo `1522748906645-95d8adfd52c7`,
lan trắng `1525310072745-f49212b5ac6d`, tulip đỏ `1582794543139-8ac9cb0f7b11` (crop khác),
cúc họa mi `1589241062272-c0a000072dfa`, mẫu đơn `1567095761054-7a02e69e5c43` (crop 900×900 khác banner small1).
