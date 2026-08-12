# Minh chứng Local QA M3

Ngày 20 đã hoàn tất kiểm thử local M1-M3 và backlog cancellation sau M3.

## Kết quả tự động

- Backend: `382/382` test pass.
- Frontend: `165/165` test pass trên 37 test files.
- Vite production build: pass.
- Flyway: validate 13 migration, schema local version 13.
- OpenAPI source: 28 operation.
- Postman collection: 55 request.

## Kết quả thủ công

Người thực hiện đã xác nhận các flow Landing/Auth, Profile/Calculator/Body
Progress, Package, Subscription, Renewal/Cancel, SubscriptionGuard, Expiry
Reminder và PT Ownership qua localhost, Swagger và Postman.

Các ảnh UI phải được bổ sung từ phiên kiểm thử thực tế nếu cần đưa vào báo cáo.
File này không coi ảnh cũ của M2 là minh chứng cho Ngày 20 và không chứa token,
password hoặc credential thật.

## Phạm vi chưa thực hiện

Deploy Gate 1 thuộc Ngày 21. Các module Exercise/Workout/AI/Notification chưa
được triển khai trong snapshot này.
