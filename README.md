# Hoa nhà LevTun — Website bán hoa

Website bán hoa xây dựng bằng **Java JSP/Servlet + MySQL**, chạy trên **Apache NetBeans + Tomcat 10.1 + JDK 21**.
Gồm trang chủ, danh sách/chi tiết sản phẩm, giỏ hàng, thanh toán, tài khoản, bài viết và trang quản trị.

## Cách chạy

1. Bật MySQL (XAMPP), mở phpMyAdmin và import file `database/flowershop.sql`.
2. Nếu MySQL root có mật khẩu, sửa `PASS` trong `src/java/data/utils/Constants.java`.
3. Mở thư mục project bằng NetBeans, chọn **Clean and Build** rồi **Run**.
4. Truy cập `http://localhost:8080/flowershop/home`.

Tài khoản mẫu: admin `admin@flowershop.vn` / `admin123`, khách `an@example.com` / `123456`.

## Deploy online

Web là Java JSP/Servlet + MySQL nên không chạy trên Vercel được.
Bản deploy dùng **Render (Docker)** + **MySQL miễn phí TiDB Cloud**,
hướng dẫn từng bước trong [HUONG-DAN-DEPLOY.md](HUONG-DAN-DEPLOY.md).
Code đọc cấu hình database từ biến môi trường `DB_URL` / `DB_USER` / `DB_PASS`,
không đặt thì tự dùng localhost như khi chạy NetBeans.

---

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

# FlowerShop - Website bán hoa (Java Web / Apache NetBeans)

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



Dự án làm theo cấu trúc bài mẫu `shopping` (Servlet + JSP + JSTL + MySQL, Tomcat 10.1, Java 21),
đổi đề tài sang **bán hoa**.

## Giao diện và chức năng dựng theo source Kicap
- Bản này dựng lại theo **source code Kicap** (React/Vite) mà chủ project cung cấp, dịch sang
  Java JSP/Servlet + MySQL chạy NetBeans/Tomcat; thay toàn bộ keycap/bàn phím bằng hoa,
  giữ thương hiệu **Hoa nhà LevTun** và tự viết nội dung tiếng Việt. Không sao chép logo, ảnh,
  font hay thông tin doanh nghiệp của trang mẫu.
- Khung chung: container 1170px, trắng–đen (#1c1c1c) với màu nhấn #c9d6df; header hotline/
  logo giữa/tài khoản/giỏ hàng/tìm kiếm overlay; menu 4 mục có **mega menu Sản phẩm**,
  dropdown Về Hoa nhà LevTun và drawer mobile.
- Trang chủ đúng thứ tự source: **Hero slider** (autoplay 5 giây, chấm điều hướng) →
  carousel Sản phẩm mới → Hoa sinh nhật → Hoa sự kiện → khối **Mẫu hoa mới nhất**
  (shop-the-look) → Hoa cảm ơn → Quà tặng & hoa theo dịp → Tin tức Hoa nhà LevTun.
  Thẻ sản phẩm có badge `-x%`, 2 ảnh đổi khi hover, nhãn danh mục, nút Thêm vào giỏ hàng/
  Tùy chọn/Hết hàng và toast khi thêm giỏ thành công.
- Trang `/products`: banner slider, sidebar cây danh mục + lọc còn hàng/danh mục/khoảng giá,
  radio sắp xếp, phân trang 12/trang. Chi tiết sản phẩm có gallery/thumbnail/zoom, SKU,
  hộp giá/tiết kiệm, **biến thể kích thước** (giá/tồn kho/SKU riêng), chọn số lượng và
  carousel sản phẩm liên quan.
- Giỏ hàng lưu biến thể; thanh toán gồm email, người nhận, điện thoại, địa chỉ, tỉnh/thành,
  ghi chú, phí vận chuyển (30.000₫, miễn phí từ 1.000.000₫), COD hoặc **VNPay demo**
  (chưa kết nối cổng thật, trang kết quả ghi rõ demo).
- Tài khoản `/account` dạng tab: Thông tin, Đơn hàng, Đổi mật khẩu, Sổ địa chỉ
  (thêm/sửa/xóa/mặc định). Bài viết/bình luận, liên hệ, giới thiệu, 6 chính sách,
  đăng ký nhận tin giữ nguyên và lưu thật vào CSDL.
- **Admin** `/admin`: sidebar tối 270px thu gọn được, dashboard thống kê + biểu đồ doanh thu
  7 ngày + đơn mới; quản lý Sản phẩm (kèm ảnh phụ/biến thể), Danh mục, Slides banner,
  Nhà cung cấp, Shipper, Khách hàng (khóa/mở), Đơn hàng (đổi trạng thái, gán shipper).
- Giới hạn demo: VNPay, đăng nhập Facebook/Google và gửi email quên mật khẩu chưa kết nối
  dịch vụ thật; các nút/trang liên quan đều ghi rõ demo.

## Cách chạy
1. **Tạo CSDL**: mở phpMyAdmin / MySQL Workbench, chạy toàn bộ file `database/flowershop.sql`. Bắt buộc chạy lại bản SQL này vì có thêm bảng/cột mới (sliders, product_variants, addresses, suppliers, shippers, ảnh phụ/SKU sản phẩm, thanh toán/vận chuyển/shipper của đơn hàng); code mới sẽ lỗi nếu dùng CSDL cũ.
2. **Mở dự án**: NetBeans -> File -> Open Project -> chọn thư mục `flowershop`.
   (Nếu NetBeans hỏi tạo lại `build-impl.xml` thì chọn đồng ý.)
3. **Kiểm tra thư viện** (chuột phải Libraries): cần 3 file jar giống bài mẫu
   `jakarta.servlet.jsp.jstl-api-3.0.1.jar`, `jakarta.servlet.jsp.jstl-3.0.1.jar`, `mysql-connector-j-8.4.0.jar`.
   Nếu đường dẫn `D:\APP\JavaNC\jar\...` không đúng trên máy bạn thì Add JAR lại.
4. **Sửa mật khẩu MySQL** (nếu có) trong `src/java/data/utils/Constants.java`: code đang để user `root`, mật khẩu trống (`PASS = ""`); nếu MySQL trên máy bạn đặt mật khẩu cho root thì sửa `PASS` cho khớp rồi Clean & Build lại (lỗi `Access denied for user 'root'` là do chỗ này).
5. Bật MySQL, chuột phải dự án -> **Run**. Mở: http://localhost:8080/flowershop/

## Tài khoản mẫu
| Vai trò | Đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị (được thêm sản phẩm) | admin@flowershop.vn | admin123 |
| Khách hàng | an@example.com | 123456 |

## Chức năng
- Trang chủ hero slider + carousel section sản phẩm + khối mẫu hoa nổi bật + tin tức;
  trang Sản phẩm lọc/sắp xếp/phân trang; mega menu, drawer mobile, tìm kiếm overlay
- **Trang chi tiết sản phẩm** (`/product?id=`): gallery/zoom, SKU, biến thể kích thước,
  hộp giá/tiết kiệm, tồn kho, chọn số lượng, sản phẩm liên quan carousel
- Đăng ký / đăng nhập / đăng xuất / quên mật khẩu demo
  (mật khẩu lưu trực tiếp trong CSDL, không băm — theo yêu cầu bài làm)
- Giỏ hàng theo biến thể và **thanh toán** COD/VNPay demo (lưu `orders`, `order_items`,
  phí vận chuyển, tự trừ tồn kho sản phẩm/biến thể)
- **Tài khoản** (`/account`): thông tin, đơn hàng (chi tiết, hủy đơn hoàn tồn kho),
  đổi mật khẩu, sổ địa chỉ
- **Danh sách yêu thích** (`/wishlist`): lưu trong session, thêm từ thẻ sản phẩm / trang chi tiết
- Bài viết + bình luận, giới thiệu, liên hệ, 6 chính sách, đăng ký nhận tin ở footer
- **Admin** (`/admin`): dashboard doanh thu; CRUD sản phẩm/biến thể, danh mục, slides banner,
  nhà cung cấp, shipper, khách hàng; đơn hàng đổi trạng thái và gán shipper

## Cấu trúc
```
src/java/model        Category, Product, User, CartItem, Order, OrderItem, BlogPost, BlogComment
src/java/data/dao     interface DAO (gồm ContentDao) + Database (factory)
src/java/data/impl    CategoryImpl, ProductImpl, UserImpl, OrderImpl, ContentImpl (JDBC)
src/java/data/utils   Constants (cấu hình DB), API (định dạng tiền), CartUtils, WishlistUtils
src/java/controller   Home, Products, Search, Blog, Page, ForgotPassword, Newsletter,
                      Login, Logout, Register, Cart, Checkout, AddProduct, ProductDetail,
                      Orders, AdminOrders, AdminProducts, Profile, Wishlist
src/java/filter       AuthFilter (UTF-8, yêu cầu đăng nhập, phân quyền admin)
web/views             các trang (ghép từ web/inc)
web/inc               header, footer, các khối giao diện
web/WEB-INF/tags      productCard.tag (thẻ sản phẩm dùng chung)
web/assets            css, js, images (ảnh sản phẩm), banners
```
Ảnh trong `web/assets/images` và `web/assets/banners` là **ảnh hoa thật** tải từ Unsplash/Pexels
(bản quyền miễn phí, giữ nguyên tên file gốc) — xem `CHANGES.md` để biết nguồn từng ảnh và mọi thay đổi
so với bản gốc. Sản phẩm thiếu ảnh sẽ tự hiển thị `web/assets/images/no-image.png`.
