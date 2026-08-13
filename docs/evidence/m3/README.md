# Minh chứng Local QA M3

Ngày 20 đã hoàn tất kiểm thử local M1-M3 và backlog cancellation sau M3. Bộ ảnh
này chỉ ghi nhận kết quả trên `localhost`, không dùng ảnh từ môi trường deploy và
không chứa password, JWT hoặc secret.

## Kết quả tự động

- Backend: `382/382` test pass qua `mvnw.cmd clean verify`.
- Frontend: `165/165` test pass trên 37 test files.
- Vite production build: pass.
- Flyway: validate 13 migration, schema local version 13.
- OpenAPI source: 29 operation.
- Postman collection: 55 request.

## Kết quả thủ công

- Landing Page tải danh mục gói active từ Backend local.
- Member đăng nhập, xem hồ sơ, chỉ số thể trạng và gói tập ACTIVE.
- Admin xem danh mục package, trạng thái yêu cầu và danh sách sắp hết hạn.
- PT chỉ xem dữ liệu expiry của Member được phân công; không có quyền xử lý.
- Các trạng thái data và empty state hiển thị đúng, không có lỗi console.

## Danh mục ảnh

1. [Landing Page local](./01-landing-localhost.png)
2. [Hồ sơ Member](./02-member-profile-localhost.png)
3. [Gói tập hiện hành của Member](./03-member-subscription-localhost.png)
4. [Admin quản lý package](./04-admin-packages-localhost.png)
5. [Admin duyệt yêu cầu - empty state](./05-admin-subscriptions-localhost.png)
6. [Admin theo dõi gói sắp hết hạn](./06-admin-expiry-localhost.png)
7. [PT expiry read-only - empty state](./07-pt-expiry-localhost.png)

## Phạm vi

Các module Exercise/Workout/AI/Notification chưa được triển khai trong snapshot
này. Deploy Gate 1 thuộc Ngày 21 và được theo dõi riêng; ảnh deploy không được dùng
thay thế cho evidence localhost của Ngày 20.
