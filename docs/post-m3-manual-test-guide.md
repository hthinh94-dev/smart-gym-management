# Kịch bản kiểm thử thủ công Backlog sau M3

**Phạm vi:** Postman và giao diện localhost cho contract thời hạn theo tháng,
luồng hủy đăng ký/gia hạn và hardening UI desktop.  
**Không kiểm lại:** Maven/Vitest/Vite tự động; các bước này đã được chạy trước khi
bàn giao kịch bản.  
**Nguyên tắc dữ liệu:** chỉ dùng database local; không hủy gói ACTIVE của tài
khoản sử dụng thật.

## A. Chuẩn bị hệ thống

### A1. Kiểm tra MySQL

Mở MySQL Workbench và chạy:

```sql
USE smart_gym_management;

SELECT version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;
```

Kết quả bắt buộc:

- Có đủ migration `V1` đến `V13` và tất cả `success = 1`.
- `membership_packages` có `duration_months`.
- `member_subscriptions` có `package_duration_months_snapshot`.
- `subscription_renewal_requests` có snapshot tháng, `cancelled_at` và
  `cancelled_by_user_id`.

Kiểm tra nhanh schema:

```sql
SHOW COLUMNS FROM membership_packages;
SHOW COLUMNS FROM member_subscriptions;
SHOW COLUMNS FROM subscription_renewal_requests;
```

### A2. Chạy Backend

Mở PowerShell thứ nhất:

```powershell
cd "F:\DO AN TOT NGHIEP\Smart-gym-management"

Get-Content .env |
  Where-Object { $_ -match '^[A-Za-z_][A-Za-z0-9_]*=' } |
  ForEach-Object {
    $name, $value = $_ -split '=', 2
    [Environment]::SetEnvironmentVariable(
      $name,
      $value.Trim().Trim('"').Trim("'"),
      'Process'
    )
  }

cd backend
.\mvnw.cmd spring-boot:run
```

Chờ log có `Started SmartGymApiApplication`. Kiểm tra:

```powershell
Invoke-RestMethod http://localhost:8080/actuator/health
```

Kết quả phải có `status: UP`.

### A3. Chạy Frontend

Mở PowerShell thứ hai:

```powershell
cd "F:\DO AN TOT NGHIEP\Smart-gym-management\frontend"
npm install
npm run dev
```

Mở `http://localhost:5173`. Tài khoản local lấy từ
`docs/local-test-accounts.md` và không dùng trên staging/production.

### A4. Chuẩn bị ba Member test

Đăng ký ba tài khoản mới bằng UI hoặc `POST /api/v1/auth/register`:

| Tài khoản | Mục đích | Trạng thái gói ban đầu |
|---|---|---|
| Member A | Hủy đăng ký mới PENDING | Không có ACTIVE |
| Member B | Hủy renewal bằng Member/Admin | Cần tạo ACTIVE |
| Member C | Admin hủy subscription ACTIVE | Cần tạo ACTIVE |

Dùng email có timestamp để không trùng, ví dụ
`qa.cancel.a.20260812@smartgym.test`. Mật khẩu phải đúng chính sách Register.

## B. Kiểm thử Postman

### B1. Import và cấu hình

1. Import `postman/Smart-Gym.postman_collection.json`.
2. Mở collection, tab **Variables**, đặt `Current value`:
   - `baseUrl` = `http://localhost:8080/api/v1`
   - `adminEmail`, `adminPassword` = Admin local.
   - `memberEmail`, `memberPassword` = Member đang dùng trong từng kịch bản.
3. Không nhập JWT thủ công lâu dài. Chạy request Login để collection tự lưu
   `adminToken` hoặc `memberToken`.
4. Mở Postman Console để xem request thật khi có lỗi.

### B2. Lấy Admin token

Chạy:

`Day 8 - Admin Account Status / 01 - Admin Login`

Kỳ vọng đúng:

- HTTP `200`, `success = true`.
- `data.user.role = ROLE_ADMIN`.
- Collection variable `adminToken` có giá trị.

Case sai: đổi mật khẩu Admin rồi gửi lại.

- HTTP `401`, `errorCode = ACC-007`.
- Không ghi đè token hợp lệ bằng response lỗi.

### B3. Kiểm tra contract tháng

Chạy:

`Post-M3 - Months and Cancellation / 01 - Packages Use durationMonths`

Kỳ vọng:

- HTTP `200`.
- Mỗi gói có `durationMonths` từ `1` đến `36`.
- Response không có `durationDays`.

Case sai bằng Postman:

```http
POST /api/v1/admin/packages
Authorization: Bearer {{adminToken}}
Content-Type: application/json
```

Body dưới đây phải trả `400 VAL-001`:

```json
{
  "name": "Gói sai 0 tháng",
  "durationMonths": 0,
  "price": 500000,
  "description": "Kiểm tra biên dưới"
}
```

Lặp lại với `durationMonths = 37`. Sau đó thử `1` và `36`; cả hai phải tạo
thành công. Xóa mềm/ngừng bán hai gói test sau khi kiểm tra.

### B4. Member A hủy đăng ký mới PENDING

1. Đặt `memberEmail/memberPassword` thành Member A và Login; lưu access token
   vào collection variable `memberToken`.
2. Chạy `Day 17 / 01 - List Active Packages`; request lưu
   `subscriptionPackageId`.
3. Chạy `Day 17 / 02 - Create New Subscription PENDING`; request lưu
   `subscriptionId`.
4. Chạy `Post-M3 / 02 - Member Cancel New PENDING`.

Kỳ vọng đúng:

- HTTP `200`; trạng thái `CANCELLED`.
- Có `cancelledBy`, `cancelledAt`.
- ID khớp `subscriptionId`; record không bị xóa cứng.

Case sai và bảo vệ dữ liệu:

1. Chạy ngay `Post-M3 / 03 - Member Cancel New Again CON-001`:
   HTTP `409`, `errorCode = CON-001`.
2. Dùng token Member B gọi ID của Member A:
   HTTP `404`, `errorCode = SUB-005`; không lộ ownership.
3. Chạy `Post-M3 / 08 - Cancellation Missing Token ACC-005`:
   HTTP `401`, `errorCode = ACC-005`.
4. Tạo lại một đăng ký mới cho Member A: phải nhận `201 PENDING`, chứng minh
   record CANCELLED cũ không chặn request mới.

### B5. Chuẩn bị Member B có gói ACTIVE

1. Member B Login, lưu `memberToken`.
2. Chạy `Day 17 / 01` và `Day 17 / 02` để tạo PENDING.
3. Admin chạy `Day 18 / 01 - Admin List Pending Requests` để kiểm tra request.
4. Gửi approve:

```http
POST /api/v1/admin/subscriptions/{{subscriptionId}}/approve
Authorization: Bearer {{adminToken}}
Content-Type: application/json

{"requestType":"NEW_SUBSCRIPTION"}
```

5. Member gọi `GET /api/v1/member/subscriptions/current`; lưu
   `data.subscriptionId` vào `activeSubscriptionId` và ghi lại `endDate`.

Kỳ vọng: `startDate` là ngày duyệt; `endDate` đúng phép cộng tháng, không phải
`durationMonths * 30`.

### B6. Member B hủy renewal PENDING

1. Gửi:

```http
POST /api/v1/member/subscriptions/{{activeSubscriptionId}}/renewal-requests
Authorization: Bearer {{memberToken}}
Content-Type: application/json

{"packageId": {{subscriptionPackageId}}}
```

2. Lưu `renewalRequestId`.
3. Chạy `Post-M3 / 04 - Member Cancel Renewal PENDING`.
4. Gọi lại `GET /member/subscriptions/current`.

Kỳ vọng đúng:

- Renewal chuyển `PENDING -> CANCELLED` và có audit người/thời gian hủy.
- Subscription vẫn `ACTIVE`; `endDate` bằng chính giá trị trước khi hủy.
- Có thể tạo một renewal PENDING mới sau đó.

Case sai:

- Hủy lại cùng renewal: HTTP `409 CON-001`.
- Dùng Member A hủy renewal của Member B: HTTP `404 SUB-005`.
- Approve renewal đã CANCELLED: bị từ chối; endDate không thay đổi.

### B7. Admin hủy renewal PENDING

1. Member B tạo thêm renewal PENDING và cập nhật `renewalRequestId`.
2. Chạy `Post-M3 / 07 - Admin Cancel Renewal PENDING`.
3. Gọi lại current subscription bằng Member B.

Kỳ vọng:

- HTTP `200`, renewal `CANCELLED`, `cancelledBy` là Admin.
- Gói ACTIVE và `endDate` không đổi.

Case sai:

- Member gọi endpoint Admin: HTTP `403 AUTH-002`.
- Hủy renewal `PROCESSED`: HTTP `400 VAL-001`.
- Hủy lại renewal CANCELLED: HTTP `409 CON-001`.

### B8. Admin hủy subscription ACTIVE của Member C

Tạo ACTIVE cho Member C như B5. Không dùng gói chính của tài khoản cá nhân.

1. Chạy `Post-M3 / 05 - Admin List ACTIVE Subscriptions`.
2. Xác định ID Member C và đặt vào `activeSubscriptionId`.
3. Chạy `Post-M3 / 06 - Admin Cancel ACTIVE Subscription`.
4. Member C Login lại và gọi `/users/me`.

Kỳ vọng:

- Subscription chuyển `ACTIVE -> CANCELLED`, có `cancelledBy/cancelledAt`.
- `users.account_status` của Member C vẫn `ACTIVE`.
- Member C vẫn Login và gọi `/users/me` được.
- Các tính năng cần gói ACTIVE bị chặn theo `SUB-001`.

Case sai:

- Admin hủy lại ID vừa hủy: HTTP `409 CON-001`.
- Member gọi endpoint hủy của Admin: HTTP `403 AUTH-002`.
- Body `requestType = RENEWAL`: HTTP `400 VAL-001`.

## C. Kiểm thử giao diện localhost

### C1. Landing và danh mục gói

1. Mở `http://localhost:5173` bằng cửa sổ ẩn danh.
2. Kiểm tra mỗi gói hiển thị `n tháng`, giá VND và không có chữ `ngày` cho
   thời hạn package.
3. Nhấn **Chọn gói này** khi chưa Login: phải chuyển tới luồng Login/Register,
   không gọi API Member bằng guest.
4. Tắt Backend rồi bấm **Thử lại**: phải hiện network/error state dễ đọc; bật
   Backend lại và retry phải tải được dữ liệu.

### C2. Admin Packages

1. Login Admin, vào **Quản lý gói tập**.
2. Kiểm tra toàn bộ tiêu đề, cột, nút, trạng thái và dialog đều tiếng Việt.
3. Tạo gói `1 tháng` và `36 tháng`: thành công, bảng/landing hiển thị đúng.
4. Thử `0`, `37`, tên quá ngắn và giá âm: form không submit hoặc API trả
   `VAL-001` với thông báo rõ.
5. Nhấn **Cập nhật**, đổi giá/mô tả, lưu: hàng không nhảy kích thước.
6. Nhấn **Ngừng bán**, chọn Cancel trong confirm: dữ liệu không đổi.
7. Xác nhận ngừng bán: badge đổi thành **Ngừng hoạt động**, gói biến khỏi
   landing nhưng subscription cũ không mất snapshot.

### C3. Member A hủy đăng ký mới

1. Login Member A, vào **Gói tập**.
2. Chọn gói và gửi đăng ký; UI phải hiện trạng thái đang chờ.
3. Nhấn **Hủy yêu cầu đăng ký**, đóng dialog: không có request được gửi.
4. Mở lại và xác nhận: nút giữ nguyên kích thước khi loading, không bấm lặp;
   success state xuất hiện và dữ liệu được refresh.
5. Sau hủy, Member có thể tạo yêu cầu mới.

### C4. Member B hủy renewal

1. Login Member B có ACTIVE, ghi lại ngày kết thúc.
2. Gửi gia hạn; UI phải phân biệt rõ **Gửi yêu cầu gia hạn** và trạng thái
   **Đang chờ duyệt**.
3. Hủy dialog lần đầu rồi xác nhận lần hai.
4. Sau thành công, gói vẫn ACTIVE và ngày kết thúc không đổi.
5. Mở hai tab cùng Member, hủy ở tab thứ nhất rồi hủy ở tab thứ hai: tab thứ
   hai phải hiện `CON-001` và cho tải lại trạng thái, không báo thành công giả.

### C5. Admin Subscriptions

1. Login Admin, vào **Duyệt yêu cầu gói tập**.
2. Ở trạng thái **Đang chờ xử lý**, lọc **Đăng ký mới/Gia hạn**; số đếm và
   bảng phải khớp.
3. Hủy một renewal PENDING: dialog danger, loading, success message ghi đúng
   **Đã hủy yêu cầu gia hạn**.
4. Chuyển trạng thái **Đang hoạt động**:
   - Nhãn số đếm đổi thành **Gói đang hoạt động**.
   - Bộ lọc loại yêu cầu bị khóa vì ACTIVE không phải renewal request.
   - Hủy gói Member C phải báo **Đã hủy gói đang hoạt động**.
5. Reload trang: record đã hủy không còn trong danh sách ACTIVE.

### C6. Kiểm tra role và account guard

- Member truy cập trực tiếp `/admin/packages` hoặc `/admin/subscriptions`:
  chuyển về khu vực Member/Forbidden; API tương ứng trả `AUTH-002`.
- Guest truy cập route Member/Admin: chuyển Login; API trả `ACC-005`.
- Tài khoản LOCKED dùng token cũ: `ACC-004`; DISABLED: `ACC-006`.
- Hủy subscription ACTIVE không được làm tài khoản Member thành LOCKED hay
  DISABLED.

### C7. Kiểm tra desktop/laptop

Mở DevTools, bật Responsive và kiểm lần lượt:

- `1366 x 768`
- `1440 x 900`
- `1920 x 1080`

Tại Landing, Login, Register, Member Subscription, Admin Packages và Admin
Subscriptions xác nhận:

- Không có thanh cuộn ngang toàn trang, chữ chồng/cắt hoặc bảng vượt khung.
- Nội dung thường tối thiểu khoảng 15-16px; nhãn/cột tối thiểu 14-15px.
- Nút thao tác chính có chiều cao khoảng 44px; icon button ít nhất 40x40px.
- Hover, keyboard focus, disabled và loading nhìn khác nhau.
- Loading/error/empty/success không làm thay đổi cấu trúc trang bất hợp lý.

## D. Kết quả nghiệm thu cần lưu

Lưu ảnh hoặc Postman test result cho các mốc:

1. Package `durationMonths = 1` và `36`; `0/37` bị từ chối.
2. Member hủy đăng ký PENDING và hủy lặp nhận `CON-001`.
3. Member/Admin hủy renewal nhưng `endDate` ACTIVE không đổi.
4. Admin hủy ACTIVE nhưng account vẫn `ACTIVE` và Login được.
5. Member/Guest bị chặn khỏi Admin.
6. Ba viewport không tràn và button có kích thước ổn định.

Chỉ nghiệm thu thủ công khi toàn bộ case trên đạt. Nếu một case thất bại, lưu
request URL, HTTP status, response JSON, tài khoản test, ID record và ảnh UI;
không sửa trực tiếp trạng thái database trước khi xác định nguyên nhân.
