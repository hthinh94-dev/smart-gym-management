# M7 Local QA Data Setup

Tài liệu này chuẩn bị dữ liệu kiểm thử local cho M7 và Full Local QA Ngày 41.
Không chứa mật khẩu, JWT, JWT secret, API key hoặc connection string thật.

## Tài khoản cần chuẩn bị

Tạo qua Register API với mật khẩu chỉ dùng trong máy local:

- Admin ACTIVE.
- Member ACTIVE có Profile, Subscription ACTIVE và Recommendation DRAFT.
- Member ACTIVE chưa hoàn thiện Profile.
- Member ACTIVE không có Subscription.
- Member ACTIVE thứ hai để kiểm tra ownership.
- PT ACTIVE.

Sau đó dùng Admin UI/API để tạo thêm Member LOCKED, Member DISABLED và
PT-Member assignment ACTIVE.

## Dữ liệu nghiệp vụ

- Subscription ACTIVE còn 30 ngày, 5 ngày và 1 ngày.
- Một Subscription đã hết hạn.
- Workout Plan DRAFT có nhiều Workout Day và Exercise.
- Workout Plan ACTIVE để kiểm tra archive khi activation.
- Workout Log thuộc đúng Member để kiểm tra history/analytics.
- Notification của chính Member, Admin và PT assignment.

## Kiểm tra sau khi chuẩn bị

```sql
SELECT id, email, account_status, role_version FROM users ORDER BY id;
SELECT u.email, r.name FROM user_roles ur
JOIN users u ON u.id = ur.user_id
JOIN roles r ON r.id = ur.role_id
ORDER BY u.id, r.name;
SELECT status, COUNT(*) FROM member_subscriptions GROUP BY status;
SELECT status, COUNT(*) FROM workout_plans GROUP BY status;
SELECT notification_type, COUNT(*) FROM notifications GROUP BY notification_type;
```

Không commit kết quả chứa email/password/token thật. Chỉ lưu ảnh hoặc số liệu
đã che thông tin nhạy cảm trong thư mục evidence local nếu cần cho báo cáo.
