# Bổ sung báo cáo đồ án đến Ngày 19

## Chương 3 - Thiết kế SubscriptionGuard và đồng bộ hết hạn

Hệ thống không dùng riêng cột `status` để quyết định quyền sử dụng dịch vụ.
`SubscriptionGuard` truy vấn subscription của Member tại từng request yêu cầu
quyền cao cấp và chỉ chấp nhận khi đồng thời thỏa `status = ACTIVE`,
`startDate <= businessDate` và `businessDate < endDate`. Ngày nghiệp vụ được
xác định bằng `Clock` theo `Asia/Ho_Chi_Minh`; vì `endDate` là exclusive, gói có
`endDate = businessDate` đã hết hiệu lực. Khi không có gói hợp lệ, API trả HTTP
403 với mã `SUB-001`. Guard không chặn đăng nhập hoặc đọc lịch sử và luôn phối
hợp với `AccountStatusGuard` để giữ riêng hai khái niệm trạng thái tài khoản và
hiệu lực gói tập.

Scheduled job chạy hằng ngày bằng cron cấu hình qua biến môi trường. Job bulk
update các bản ghi `ACTIVE` có `endDate <= businessDate` sang `EXPIRED`, không
xóa subscription và không thay đổi `users.account_status`. Điều kiện update chỉ
nhắm `ACTIVE` giúp job idempotent; việc phân quyền vẫn do `SubscriptionGuard`
quyết định nên không phụ thuộc thời điểm scheduler chạy.

## Chương 3 - Quan hệ PT-Member và truy vấn cảnh báo

Flyway V11 bổ sung `pt_member_assignments` gồm khóa ngoại tới User PT và Member,
cờ `is_active`, thời điểm phân công và auditing. Hai khóa ngoại dùng
`ON DELETE RESTRICT`; unique theo cặp PT-Member hỗ trợ soft-unassign và tái kích
hoạt mà không tạo dữ liệu trùng. Service xác minh User tồn tại và có đúng
`ROLE_PT`/`ROLE_MEMBER` trước khi lưu.

Admin quản lý assignment qua ba API tạo, ngừng và xem danh sách. PT không truyền
`ptId`; backend lấy ID từ `AuthenticatedUserPrincipal` và join assignment active,
do đó PT không thể xem Member của PT khác. Phạm vi PT hiện tại chỉ là read-only
expiry view, không gồm chat, hồ sơ sức khỏe, duyệt/gia hạn subscription hoặc
điều chỉnh giáo án.

Danh sách cảnh báo chỉ chứa subscription `ACTIVE` có
`1 <= daysRemaining <= 30`, với `daysRemaining = endDate - businessDate`, sắp
xếp tăng dần. Mức cảnh báo gồm `URGENT` (1-5), `EXPIRING_SOON` (6-15) và
`EARLY_WARNING` (16-30). Response dùng họ tên và email hiện có của Member,
không tự tạo dữ liệu số điện thoại.

## Chương 4 - Kết quả hiện thực và kiểm thử Ngày 19

Schema hiện hành có 27 bảng qua Flyway V1–V11. Mô hình ORM đích gồm 17 Entity,
trong đó source đến Ngày 19 đã hiện thực 9 Entity thuộc Auth, Profile, Progress và
Membership; các Entity Exercise/Workout/AI còn lại thuộc kế hoạch sau M3.

- Backend cung cấp `SubscriptionGuard`, scheduler, Flyway V11, assignment API,
  Admin expiry API và PT expiry API; OpenAPI mô tả Bearer authentication cùng
  response/error contract.
- Frontend cung cấp route `/admin/subscriptions/expiring` và
  `/pt/subscriptions/expiring`, redirect theo role, bảng read-only và các trạng
  thái loading/error/empty/data. Member nhận nhắc hạn tại mốc 30/5/1 ngày.
- Backend targeted đạt 22/22 test; Flyway validate 11 migration. Test repository
  trên MySQL xác nhận mốc 1/30 được trả, mốc 0/31 bị loại và PT ownership đúng.
- Frontend targeted đạt 57/57 test trên 13 test files; Vite production build
  thành công. Cảnh báo bundle trên 500 kB không làm thay đổi nghiệp vụ.
- Full regression M1-M3, manual localhost và deploy không thuộc Ngày 19; các
  bước này được giữ cho Local QA Ngày 20 và Deploy Gate 1.
