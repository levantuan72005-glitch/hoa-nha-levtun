# Hướng dẫn đưa Hoa nhà LevTun lên mạng (Render + TiDB Cloud)

Web Hoa nhà LevTun là Java JSP/Servlet + MySQL nên không chạy trên Vercel.
Cách miễn phí đang dùng:

- **Render** (render.com): chạy web Java bằng Docker, kết nối repo GitHub.
- **TiDB Cloud** (tidbcloud.com): database tương thích MySQL, gói Starter
  miễn phí ($0/tháng, không cần thẻ).

## Phần 1 — Database trên TiDB Cloud

1. Vào https://tidbcloud.com, đăng ký bằng Google/GitHub.
2. **Create Resource** → chọn gói **Starter** (From $0/month) →
   **MySQL Compatible** → **Create**. Đừng chọn Essential/Premium/Dedicated.
3. Khi instance **Active**, bấm **Connect** → **Generate Password**,
   chép mật khẩu lưu vào nơi an toàn (chỉ hiện một lần).
   Ghi lại HOST, PORT (4000) và USERNAME (dạng `<prefix>.root`).
4. Cho phép Render kết nối: vào **Settings** → phần IP access list /
   Networking, thêm `0.0.0.0/0` (Render dùng IP thay đổi nên cần mở).
5. Import dữ liệu: mở PowerShell trong thư mục chứa `database/flowershop.sql`
   và chạy (thay đường dẫn mysql.exe và thông tin TiDB cho đúng máy của bạn):

```powershell
Get-Content -Raw -Encoding UTF8 ".\database\flowershop.sql" | & "D:\Xamp\mysql\bin\mysql.exe" -h <HOST> -P 4000 -u <USERNAME> -p --ssl=1 --ssl-verify-server-cert=0 --default-character-set=utf8mb4
```

Nhập mật khẩu TiDB khi được hỏi. Không báo lỗi là import xong
(14 bảng, 36 sản phẩm).

---

## Phần 2 — Đẩy code deploy lên GitHub

Trong gói deploy có các file mới/sửa:

- `Dockerfile` (mới)
- `render.yaml` (mới)
- `.dockerignore` (mới)
- `HUONG-DAN-DEPLOY.md` (file này)
- `src/java/data/utils/Constants.java` (đã sửa để đọc biến môi trường)

Cách làm: chép đè các file trên vào thư mục `hoa-nha-levtun` trên máy bạn
(giữ nguyên cấu trúc thư mục), mở PowerShell trong thư mục đó và chạy:

```powershell
git add .
git commit -m "Them cau hinh deploy Render"
git push
```

Chạy local bằng NetBeans vẫn bình thường như cũ, không cần sửa gì thêm:
khi không có biến môi trường, code tự dùng `localhost` / `root` / rỗng.

---

## Phần 3 — Tạo Web Service trên Render

1. Vào https://render.com → **Get Started** → đăng ký/đăng nhập bằng GitHub.
2. Bấm **New +** → **Web Service**.
3. Chọn repository **levantuan72005-glitch/hoa-nha-levtun** → **Connect**.
   (Nếu không thấy repo, bấm Configure account để cấp quyền cho Render.)
4. Điền cấu hình:
   - **Name:** `hoa-nha-levtun` (sẽ thành địa chỉ `hoa-nha-levtun.onrender.com`)
   - **Runtime / Language:** **Docker**
   - **Branch:** `main`
   - **Instance Type / Plan:** **Free**
5. Kéo xuống mục **Environment Variables**, thêm 3 biến sau
   (lấy Host/Port/User/Password từ Phần 1):

   | Key       | Value |
   |-----------|-------|
   | `DB_URL`  | `jdbc:mysql://<HOST>:<PORT>/flowershop?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&sslMode=REQUIRED` |
   | `DB_USER` | USERNAME dạng `<prefix>.root` của TiDB |
   | `DB_PASS` | mật khẩu TiDB của bạn |

   Nhớ thay `<HOST>` và `<PORT>` bằng thông tin thật, giữ nguyên phần
   `sslMode=REQUIRED` ở cuối (thiếu là không kết nối được TiDB).

6. Bấm **Create Web Service**. Render tự build Docker image và deploy,
   lần đầu mất khoảng 3–7 phút. Xem tiến trình ở tab **Logs**.
7. Khi trạng thái hiện **Live**, mở link ở đầu trang Render, thêm `/home`
   ở cuối: `https://hoa-nha-levtun.onrender.com/home`.

Tài khoản mẫu để đăng nhập thử: admin `admin@flowershop.vn` / `admin123`,
khách `an@example.com` / `123456`.

---

## Phần 4 — Lưu ý khi dùng bản miễn phí

- **Web ngủ khi rảnh:** gói Free của Render tự tắt web sau khoảng
  15 phút không có người truy cập. Lần mở tiếp theo phải chờ khoảng
  30–60 giây để web khởi động lại, sau đó chạy bình thường.
  Khi thuyết trình/demo, hãy mở link trước vài phút để "đánh thức" web.
- **Cập nhật code:** sau này sửa code xong chỉ cần
  `git add .` → `git commit` → `git push`, Render tự deploy bản mới.
- **Đổi mật khẩu/database:** sửa 3 biến môi trường trong
  Render → service của bạn → **Environment**, rồi bấm **Save Changes**,
  web sẽ tự khởi động lại.
- **Xem lỗi:** nếu web trắng trang hoặc lỗi 500, vào tab **Logs** trên
  Render xem dòng lỗi cuối cùng. Lỗi hay gặp nhất là sai `DB_URL`
  (thiếu `sslMode=REQUIRED`, sai host/port) hoặc chưa import SQL ở Phần 1.
- Ảnh sản phẩm và toàn bộ giao diện nằm trong code nên deploy lên là có đủ,
  không cần tải thêm gì.
