# 15. Đặc tả sơ đồ cho báo cáo đồ án tốt nghiệp

## 1. Mục đích

Tài liệu này xác định chính xác nội dung, phạm vi và tiêu chí kiểm tra của các sơ đồ dùng trong báo cáo **Hệ thống quản lý phòng gym thông minh tích hợp AI gợi ý lịch tập và dinh dưỡng cá nhân hóa**. Đây là đầu vào để tạo bản vẽ Draw.io; tài liệu không chứa mã Mermaid, XML Draw.io hoặc hình minh họa hoàn chỉnh.

Mỗi sơ đồ phải truy vết được về đặc tả và mã nguồn hiện có. Nội dung ở mức thiết kế phải được phân biệt với nội dung đã hiện thực đến hết Ngày 5, tránh trình bày chức năng tương lai như kết quả đã hoàn thành.

## 2. Baseline phải giữ nguyên

| Nhóm | Baseline đã xác minh |
|---|---|
| Tác nhân MVP | Anonymous Guest, Member, Admin; AI Provider là hệ thống ngoài tại UC-07 |
| Vai trò mở rộng | `ROLE_PT` có phạm vi M3 tối thiểu: assignment PT-Member và expiry view read-only; không có module PT đầy đủ |
| Yêu cầu | 44 FR, 14 NFR, 30 mục Business Rule trong dải BR-01 đến BR-28 |
| Use Case | 10 Use Case cốt lõi, mã UC-01 đến UC-10 |
| API | 26 operation đã hiện thực dưới prefix `/api/v1` tại Ngày 19 |
| Database | 29 bảng vật lý qua Flyway V1-V17; ERD bổ sung Notification và Role Audit |
| ORM | 19 Entity nghiệp vụ, 10 `@ElementCollection`, một Embeddable ID `UserRoleId` |
| Kiến trúc | Modular Layered Monolith; React + TypeScript, Spring Boot 3.4.3, Java 21, MySQL 8 |
| Bảo mật | JWT stateless, RBAC, `AccountStatusGuard`, ownership check và `SubscriptionGuard` theo từng lớp trách nhiệm |
| AI | Backend tính chỉ số định lượng; AI chỉ tạo `workoutSchedule` và `nutritionPlan.mealStructure`; AI và fallback dùng chung hậu kiểm |

Nguồn đối chiếu chính gồm File 01 đến File 15, 17 Flyway Migration, `diagrams/erd-gym-management.mmd`, mã nguồn Backend/Frontend hiện có, OpenAPI và Postman collection.

## 3. Nguyên tắc trình bày

1. Mỗi sơ đồ chỉ giải quyết một câu hỏi chính. Không gộp Use Case, kiến trúc, ERD và sequence vào cùng một hình.
2. Tên Actor, Use Case, bảng, trường, trạng thái, endpoint và error code phải giữ đúng cách viết trong workspace.
3. Không thêm `ROLE_GUEST`, bảng Guest, module PT đầy đủ, payment gateway, refresh token, OAuth2, microservice, message broker hoặc trạng thái chưa được đặc tả. Phải thể hiện assignment/expiry PT tối thiểu đã có ở M3.
4. Các sơ đồ thiết kế có thể thể hiện thành phần chưa hiện thực, nhưng caption phải ghi rõ đây là thiết kế mục tiêu. Sơ đồ triển khai chỉ chứa thành phần đã tồn tại trong mã nguồn tại thời điểm chụp minh chứng.
5. Bản vẽ dùng connector vuông góc, hạn chế đường cắt nhau, font tối thiểu 9 pt khi xuất PDF và có chú giải cho màu, cardinality hoặc stereotype.
6. Sơ đồ nhiều phần tử dùng trang ngang. ERD đầy đủ 29 bảng nên có một bản tổng quan trong chương chính và một bản chi tiết khổ lớn hoặc phụ lục để tên cột vẫn đọc được.
7. Mỗi hình có caption, nguồn “Sinh viên tự tổng hợp từ đặc tả và mã nguồn dự án” và đoạn phân tích ngay sau hình; không chèn hình mà không giải thích.

## 4. Danh mục sơ đồ đề xuất

| Mã | Tên hình dự kiến | Vị trí | Mức độ |
|---|---|---|---|
| DG-01 | Hình 2.1. Sơ đồ Use Case tổng quát của MVP | Mục 2.3 | Bắt buộc |
| DG-02 | Hình 2.2. Luồng người dùng Member từ đăng ký đến theo dõi tiến độ | Mục 2.5 | Bắt buộc |
| DG-03 | Hình 2.3. Quy trình đăng ký mới và gia hạn gói tập | Mục 2.5.1–2.5.2 | Bắt buộc |
| DG-04 | Hình 2.4. Quy trình tạo AI Recommendation và fallback | Mục 2.5.3 | Bắt buộc |
| DG-06 | Hình 3.1. Kiến trúc container của hệ thống | Mục 3.1 | Bắt buộc |
| DG-07 | Hình 3.2. Cấu trúc Modular Layered Monolith của Backend | Mục 3.1 | Nên có |
| DG-09 | Hình 3.3. ERD vật lý của 29 bảng | Mục 3.2 | Bắt buộc |
| DG-10 | Hình 3.4. Mô hình ORM gồm Entity và Element Collection | Mục 3.3 | Nên có |
| DG-08 | Hình 3.5. Luồng xử lý request qua các lớp bảo mật | Mục 3.5 | Bắt buộc |
| DG-11 | Hình 3.6. Sơ đồ trạng thái Subscription và Renewal Request | Mục 3.6.1 | Bắt buộc |
| DG-12 | Hình 3.7. Sơ đồ trạng thái Workout Plan | Mục 3.6.2 | Bắt buộc |
| DG-05 | Hình 3.8. Sitemap logic của hệ thống Web | Mục 3.7 | Bắt buộc |
| DG-13 | Hình 4.1. Quan hệ thành phần Auth và Security đã hiện thực | Mục 4.2–4.3 | Nên có |
| DG-14 | Hình 4.2. Sơ đồ triển khai Docker Compose | Chương 4 sau M7 | Bắt buộc khi đã triển khai |
| DG-15 | Hình bổ sung. ERD Notification Center | Chương 3 hoặc phụ lục | Nên có |
| DG-16 | Hình bổ sung. Renewal Request đến Admin Notification | Chương 3 hoặc phụ lục | Nên có |
| DG-17 | Hình bổ sung. Renewal Approval đến Member Notification | Chương 3 hoặc phụ lục | Nên có |
| DG-18 | Hình bổ sung. PT Assignment Notification | Chương 3 hoặc phụ lục | Nên có |
| DG-19 | Hình bổ sung. Expiry Notification Producer | Chương 3 hoặc phụ lục | Nên có |
| DG-20 | Hình bổ sung. Kiến trúc Notification Center | Chương 3 hoặc phụ lục | Nên có |
| DG-21 | Hình bổ sung. Chuyển Member sang PT | Chương 3 hoặc phụ lục | Nên có |

## 5. Đặc tả chi tiết từng sơ đồ

### 5.1. DG-01 – Use Case tổng quát của MVP

**Loại và bố cục:** UML Use Case, hệ thống nằm trong một boundary; Anonymous Guest và Member ở bên trái, Admin và AI Provider ở bên phải.

**Actor:**

- Anonymous Guest là trạng thái chưa xác thực, không ghi thành `ROLE_GUEST`.
- Member.
- Admin.
- AI Provider là hệ thống ngoài, chỉ liên kết UC-07.

**Mười Use Case trong boundary:**

| Mã | Tên | Actor liên kết |
|---|---|---|
| UC-01 | Đăng ký tài khoản | Anonymous Guest |
| UC-02 | Đăng nhập | Anonymous Guest, Member, Admin |
| UC-03 | Cập nhật hồ sơ thể trạng | Member |
| UC-04 | Đăng ký mới hoặc gửi yêu cầu gia hạn | Member |
| UC-05 | Admin xác nhận subscription | Admin |
| UC-06 | Admin quản lý bài tập | Admin |
| UC-07 | Tạo lịch tập và dinh dưỡng | Member, AI Provider |
| UC-08 | Ghi nhật ký tập luyện | Member |
| UC-09 | Xem tiến độ tập luyện | Member |
| UC-10 | Khóa hoặc mở khóa tài khoản | Admin |

PT là vai trò mở rộng M3 read-only và được mô tả trong các sơ đồ bổ sung về PT assignment/expiry; không đưa PT vào Use Case Diagram chính. Không tách các FR hỗ trợ (như `GET /users/me`, số liệu Admin) thành Use Case mới trong hình này.

**Tiêu chí đạt:** đúng bốn Actor (Guest, Member, Admin, AI Provider), đúng 10 ellipse có mã UC, không có PT và không có chức năng thanh toán thật.

### 5.2. DG-02 – User Journey của Member

**Loại và bố cục:** User Journey hoặc flow ngang theo giai đoạn; dùng bốn lane Guest/Member, Backend, Admin và AI Provider.

**Chuỗi chính:**

1. Xem thông tin hoặc Package công khai.
2. Đăng ký tài khoản `ACTIVE` với `ROLE_MEMBER`.
3. Đăng nhập và nhận JWT.
4. Hoàn thiện hồ sơ thể trạng và dữ liệu dinh dưỡng.
5. Chọn Package và gửi yêu cầu đăng ký `PENDING`.
6. Admin phê duyệt để Subscription chuyển `ACTIVE`.
7. Member yêu cầu recommendation.
8. Backend tính chỉ số, tạo whitelist và nhận AI hoặc fallback hợp lệ.
9. Hệ thống lưu Workout Plan `DRAFT`.
10. Member kích hoạt giáo án; plan cũ chuyển `ARCHIVED`, plan mới chuyển `ACTIVE`.
11. Member ghi Workout Log.
12. Member xem cân nặng, mức tạ và tần suất tập theo thời gian.

**Điểm quyết định phải thể hiện:** hồ sơ chưa hợp lệ; không có Subscription hợp lệ; AI lỗi nhưng fallback thành công; cả AI và fallback thất bại; tài khoản bị khóa.

**Quyền sau khi hết hạn:** Member vẫn đăng nhập và xem lịch sử nhưng không được tạo recommendation, kích hoạt plan hoặc ghi log mới.

**Tiêu chí đạt:** hành trình phải nối được UC-01, 02, 03, 04, 05, 07, 08 và 09; không chèn bước PT phê duyệt.

### 5.3. DG-03 – Quy trình Subscription và Renewal

**Loại và bố cục:** Cross-functional flowchart với bốn lane Member, Backend Service, Admin và MySQL.

**Nhánh đăng ký mới:**

1. Member chọn Package.
2. Backend kiểm tra Package tồn tại và `is_active = true`.
3. Backend kiểm tra không có Subscription hợp lệ và không có yêu cầu đăng ký `PENDING`.
4. Tạo `member_subscriptions` ở trạng thái `PENDING` cùng snapshot tên, thời hạn và giá.
5. Admin duyệt bằng `requestType = NEW_SUBSCRIPTION`.
6. Service khóa phạm vi Subscription của Member, chuyển các bản ghi `ACTIVE` đã hết hạn sang `EXPIRED` và flush.
7. Chuyển request sang `ACTIVE`; `startDate` là ngày duyệt và `endDate` là mốc exclusive.

**Nhánh gia hạn:**

1. Member chọn Subscription còn hợp lệ.
2. Backend kiểm tra ownership, Package đang hoạt động và chưa có Renewal Request `PENDING`.
3. Tạo `subscription_renewal_requests` ở trạng thái `PENDING`.
4. Admin duyệt bằng `requestType = RENEWAL`.
5. Service khóa Renewal Request và Subscription đích.
6. Cập nhật `newEndDate = currentEndDate.plusMonths(packageDurationMonthsSnapshot)`.
7. Chuyển Renewal Request sang `PROCESSED`; không tạo Subscription `ACTIVE` mới.

**Nhánh hủy:** Admin có thể chuyển Subscription `PENDING` hoặc `ACTIVE` sang `CANCELLED` theo API contract.

**Mã lỗi cần gắn vào decision:** `SUB-002`, `SUB-003`, `SUB-004`, `SUB-005`, `SUB-006`, `CON-001`.

**Tiêu chí đạt:** phân biệt rõ đăng ký mới và gia hạn; có transaction boundary; thể hiện generated unique key và `@Version` là lớp bảo vệ concurrent cuối.

### 5.4. DG-04 – Quy trình AI Recommendation và fallback

**Loại và bố cục:** Activity Diagram hoặc Process Flowchart; bốn lane Member, Recommendation Backend, AI Provider và MySQL.

**Luồng xử lý bắt buộc:**

1. Member gọi `POST /api/v1/member/recommendations`.
2. Kiểm tra Account Status, Subscription và độ đầy đủ của Member Profile.
3. Backend tính BMI, BMR, TDEE, calories và macro.
4. Backend tạo Exercise whitelist theo thiết bị và chống chỉ định.
5. `PromptSanitizerService` chỉ giữ field theo allowlist, sau đó xây prompt và JSON Schema.
6. Gọi AI với timeout tối đa 15 giây mỗi attempt và ngân sách endpoint 30 giây.
7. `AiResponseValidator` kiểm tra schema, whitelist, số ngày, số bữa, sets, reps, RPE, thời gian nghỉ và dietary constraints.
8. Response hợp lệ được lưu trong một transaction gồm Workout Plan `DRAFT`, AI Recommendation và Nutrition Meal Suggestions.
9. Backend ghép `calculatedTargets` do Backend sở hữu và trả Client.

**Hai nhánh lỗi phải tách riêng:**

- Timeout, HTTP 429 hoặc 5xx: retry HTTP tối đa một lần nếu còn ngân sách; sau đó dùng fallback với `AI_TIMEOUT`.
- Sai schema hoặc vi phạm Business Rule: yêu cầu tái sinh tối đa một lần; sau đó dùng fallback với `AI_RESPONSE_INVALID`.

Fallback phải đi qua cùng `AiResponseValidator`. Nếu fallback không an toàn, rollback toàn bộ và trả `AI-001` cùng HTTP 502.

**Không được vẽ:** AI tự tính calories/macro, AI truy cập MySQL, thay thế âm thầm Exercise ngoài whitelist hoặc lưu payload lỗi một phần.

### 5.5. DG-05 – Sitemap logic

**Loại và bố cục:** Sơ đồ cây từ “Smart Gym Web”, chia bốn nhánh Công khai, Member, Admin và PT read-only. Không ghi URL khi Frontend chưa được hiện thực.

**Nhánh Công khai:**

- Thông tin chung.
- Danh sách gói tập.
- Đăng ký.
- Đăng nhập.

**Nhánh Member:**

- Tổng quan cá nhân.
- Hồ sơ thể trạng.
- Gói tập và Subscription hiện hành.
- Thư viện bài tập.
- Đề xuất AI.
- Giáo án hiện hành.
- Nhật ký tập luyện.
- Tiến độ cá nhân.

**Nhánh Admin:**

- Số liệu tổng hợp cơ bản.
- Quản lý tài khoản.
- Quản lý gói tập.
- Xử lý yêu cầu Subscription.
- Quản lý thư viện bài tập.

**Nhánh PT tối thiểu:**

- Gói tập sắp hết hạn của Member được phân công.
- Chỉ đọc; không approve, cancel hoặc renewal.

**Liên kết chéo cần thể hiện có kiểm soát:** Đăng ký chuyển sang Đăng nhập; đăng nhập điều hướng theo role; Package công khai dẫn tới yêu cầu đăng ký khi đã là Member; Recommendation dẫn tới giáo án `DRAFT`; giáo án `ACTIVE` dẫn tới ghi log; log dẫn tới tiến độ.

**Không được vẽ:** dashboard PT đầy đủ, hồ sơ sức khỏe PT, chat, checkout, payment, IoT, refresh token hoặc trang chưa có trong API contract.

### 5.6. DG-06 – Kiến trúc container

**Loại và bố cục:** C4 Container giản lược, từ trái sang phải.

**Container và hệ thống ngoài:**

- Trình duyệt người dùng.
- React Frontend.
- Spring Boot Backend API.
- MySQL 8 Database.
- AI Provider bên ngoài.

**Kết nối:**

- Browser tải và tương tác với React bằng HTTPS/HTTP trong môi trường demo.
- React gọi RESTful API JSON dưới `/api/v1`, gửi Bearer JWT cho tài nguyên bảo vệ.
- Backend truy cập MySQL qua JPA/Hibernate; Flyway sở hữu DDL.
- Backend gọi AI Provider qua HTTPS bằng provider adapter; AI Provider không truy cập Database.

**Boundary Backend:** ghi rõ Modular Layered Monolith, không tách từng module thành service mạng riêng.

**Tiêu chí đạt:** sơ đồ trả lời được thành phần nào sở hữu nghiệp vụ, thành phần nào sở hữu dữ liệu định lượng và thành phần nào là phụ thuộc ngoài.

### 5.7. DG-07 – Cấu trúc Modular Layered Monolith

**Loại và bố cục:** Component Diagram theo hai chiều: layer từ trên xuống và module từ trái sang phải.

**Layer:** Controller; Service/Policy/Calculator/External Port; Repository; MySQL.

**Module:** `auth`, `member`, `membership`, `exercise`, `recommendation`, `workout`, `progress`; `security` và `common` là thành phần dùng chung có phạm vi rõ.

**Chi tiết module Recommendation:** Calculator; Prompt Sanitizer/Builder; `AiRecommendationClient` port; Provider Adapter; `AiResponseValidator`; Fallback Template Resolver; Orchestrator Service.

**Quy tắc dependency:** Controller không gọi Repository; transaction nằm tại Service; adapter chỉ nằm ở ranh giới AI; `admin` là API entry point theo role, không phải module nghiệp vụ riêng.

**Không được vẽ:** microservice, Kafka/RabbitMQ, CQRS, Event Sourcing, Redis hoặc module PT đầy đủ ngoài assignment/expiry read-only đã hiện thực.

### 5.8. DG-08 – Luồng bảo mật của request

**Loại và bố cục:** UML Sequence Diagram cho một request bảo vệ.

**Lifeline:** Client, `JwtAuthenticationFilter`, `JwtService`, `CustomUserDetailsService`, `UserRepository`, Security Context, `AccountStatusGuard`, RBAC/Method Security, Business Service và `SubscriptionGuard` khi cần.

**Luồng thành công:**

1. Client gửi Bearer JWT.
2. Filter trích token; `JwtService` kiểm tra chữ ký, subject và hạn dùng.
3. `CustomUserDetailsService` tải User cùng Roles bằng fetch join.
4. Filter thiết lập Authentication vào Security Context.
5. `AccountStatusGuard` đọc trạng thái hiện hành.
6. RBAC kiểm tra role; Service kiểm tra ownership.
7. Chỉ endpoint recommendation, activate plan và workout log mới gọi `SubscriptionGuard`.
8. Business Service xử lý và trả DTO.

**Nhánh từ chối:**

- Thiếu, sai hoặc hết hạn token: `RestAuthenticationEntryPoint`, HTTP 401, `ACC-005`.
- Thiếu role: `RestAccessDeniedHandler`, HTTP 403, `AUTH-002`.
- `LOCKED`: HTTP 403, `ACC-004`.
- `DISABLED`: HTTP 403, `ACC-006`.
- Không có Subscription hợp lệ tại endpoint cao cấp: HTTP 403, `SUB-001`.

**Ghi chú trạng thái:** đến hết Ngày 5, Guard đã có component và unit test nhưng chưa gắn vào endpoint nghiệp vụ. Hình trong Chương 3 mô tả thiết kế mục tiêu; Hình 4.1 chỉ mô tả lớp đã hiện thực.

### 5.9. DG-09 – ERD vật lý 29 bảng

**Loại và bố cục:** Crow’s Foot ERD. Dùng màu hoặc swimlane nền theo tám phân hệ, không dùng màu để thay thế ký hiệu PK/FK/cardinality.

**Mười nhóm và 29 bảng:**

| Nhóm | Bảng |
|---|---|
| Auth | `users`, `roles`, `user_roles` |
| Profile | `member_profiles`, `member_fitness_goals`, `member_available_equipment`, `member_target_muscle_groups`, `member_injury_constraints`, `member_food_allergies`, `member_excluded_foods` |
| Membership/PT | `membership_packages`, `member_subscriptions`, `subscription_renewal_requests`, `pt_member_assignments` |
| Exercise | `exercises`, `exercise_secondary_muscles`, `exercise_equipment`, `exercise_target_body_regions`, `exercise_contraindication_tags` |
| Workout Plan | `workout_plans`, `workout_days`, `workout_plan_exercises` |
| Workout Log | `workout_sessions`, `workout_logs` |
| Progress | `body_progress` |
| AI/Nutrition | `ai_recommendations`, `nutrition_meal_suggestions` |
| Notification | `notifications` |
| Role Audit | `role_transition_audits` |

**Checklist 38 quan hệ:**

- Auth/Profile: hai FK của `user_roles`, một FK `member_profiles → users` và sáu FK collection/link → profile.
- Membership/PT: bốn FK của `member_subscriptions`, bốn FK của `subscription_renewal_requests` và hai FK của `pt_member_assignments`.
- Exercise: bốn FK collection → `exercises`.
- Workout: một FK plan → user, một FK day → plan, hai FK plan exercise, hai FK session và bốn FK log.
- Progress: một FK `body_progress → users`.
- AI/Nutrition: hai FK của `ai_recommendations` và một FK meal suggestion → recommendation.
- Notification: một FK `notifications.recipient_user_id → users.id`; Role Audit
  dùng snapshot ID và không tạo FK để ghi được failure khi target không tồn tại.

**Quan hệ cần chú ý khi vẽ:**

- `users 1 – 0..1 member_profiles`.
- `ai_recommendations 1 – 1 workout_plans` ở phía recommendation; mỗi Workout Plan có `0..1` recommendation do unique `workout_plan_id`.
- `workout_logs` có quan hệ trực tiếp với `users`, `workout_sessions`, `workout_plan_exercises` và `exercises`.
- FK từ log tới session là composite `(workout_session_id, member_id, log_date)` tham chiếu `(id, member_id, session_date)`.
- Các FK actor Admin trong Subscription là tùy chọn.

**Hai bản xuất:**

- Bản tổng quan trong Chương 3: đủ 29 bảng, PK/FK, trường trạng thái và unique key quan trọng.
- Bản chi tiết khổ lớn hoặc phụ lục: toàn bộ cột, kiểu dữ liệu và quan hệ theo Flyway V1-V17.

**Tiêu chí đạt:** 29 bảng, không thừa hoặc thiếu bảng; không có Guest, PT chỉ có ownership tối thiểu; tên cột lấy trực tiếp từ V1–V17.

### 5.10. DG-10 – Mô hình ORM

**Loại và bố cục:** UML Class Diagram ở mức persistence, ẩn getter/setter và chỉ giữ khóa, trạng thái, version cùng association quan trọng.

**Thành phần chung:** `BaseEntity` là abstract mapped superclass với `createdAt`, `updatedAt`; `UserRoleId` là `Embeddable`.

**Mười chín Entity hiện có trong source:** `User`, `Role`, `UserRole`, `RoleTransitionAudit`, `MemberProfile`, `MembershipPackage`, `MemberSubscription`, `SubscriptionRenewalRequest`, `PtMemberAssignment`, `Exercise`, `WorkoutPlan`, `WorkoutDay`, `WorkoutPlanExercise`, `WorkoutSession`, `WorkoutLog`, `BodyProgress`, `AiRecommendation`, `NutritionMealSuggestion`, `Notification`.

**Mười Element Collection:** sáu collection của `MemberProfile`, gồm `member_fitness_goals`, và bốn collection của `Exercise`; dùng stereotype `ElementCollection`, không vẽ thành Entity có lifecycle riêng.

**Ký hiệu trạng thái hiện thực:** DG-10 phản ánh 19 Entity hiện có trong source, gồm `RoleTransitionAudit` và `Notification` được bổ sung ở M7. Các collection metadata của `MemberProfile` và `Exercise` được thể hiện là `ElementCollection`, không có lifecycle Entity độc lập.

**Chiến lược quan hệ:** mặc định LAZY; `UserRole` dùng `EmbeddedId` và `MapsId`; chỉ cascade remove với thành phần phụ thuộc hoàn toàn; dữ liệu lịch sử không cascade remove từ User, Package hoặc Exercise.

### 5.11. DG-11 – Trạng thái Subscription và Renewal Request

**Loại và bố cục:** UML State Machine gồm hai vùng Subscription và Renewal Request.

**Subscription:**

- Khởi tạo ở `PENDING`.
- `PENDING → ACTIVE` khi Admin phê duyệt đăng ký mới.
- `PENDING → CANCELLED` khi Admin hủy yêu cầu.
- `ACTIVE → EXPIRED` khi `currentDate >= endDate`; Scheduled Job chỉ đồng bộ trạng thái, Guard vẫn kiểm tra động.
- `ACTIVE → CANCELLED` khi Admin hủy.

Điều kiện cấp quyền được ghi ngoài state: `status = ACTIVE` và `startDate <= currentDate < endDate`.

**Renewal Request:** `PENDING → PROCESSED` khi Admin duyệt. Không thêm `REJECTED`, `APPROVED` hoặc `CANCELLED` vì schema chỉ cho phép hai trạng thái.

Gia hạn cập nhật `endDate` của Subscription hiện hành, không tạo Subscription `ACTIVE` thứ hai và không làm Subscription chuyển sang một trạng thái “RENEWED”.

### 5.12. DG-12 – Trạng thái Workout Plan

**Loại và bố cục:** UML State Machine.

**State:** `DRAFT`, `ACTIVE`, `ARCHIVED`.

**Transition:**

- Recommendation AI hoặc fallback tạo `DRAFT`.
- Member có Subscription hợp lệ kích hoạt `DRAFT → ACTIVE`.
- Khi plan mới được kích hoạt, plan `ACTIVE` cũ chuyển `ACTIVE → ARCHIVED` trong cùng transaction.

**Ràng buộc:** mỗi Member chỉ có một plan `ACTIVE`; `@Version`, lock theo Member và generated unique key bảo vệ concurrent activation.

**Nguồn tạo là thuộc tính, không phải state:** `MANUAL`, `AI_GENERATED`, `FALLBACK_TEMPLATE`. Không dùng state `INACTIVE` hoặc nguồn `AI`.

### 5.13. DG-13 – Thành phần Auth và Security đã hiện thực

**Loại và bố cục:** Component/Class Dependency Diagram, chỉ dùng class hiện có đến hết Ngày 5.

**Nhóm persistence:** `BaseEntity`; `User`, `Role`, `UserRole`; `UserRoleId`; `UserRepository`, `RoleRepository`; `JpaAuditingConfiguration`.

**Nhóm security:** `SecurityConfiguration`, `JwtService`, `JwtAuthenticationFilter`, `CustomUserDetailsService`, `AccountStatusGuard`, `AccountStatusAccessDeniedException`, `RestAuthenticationEntryPoint`, `RestAccessDeniedHandler`.

**Nhóm response:** `ApiResponse`, `ErrorResponse`.

**Dependency chính:**

- Filter phụ thuộc `JwtService` và `CustomUserDetailsService`.
- `CustomUserDetailsService` phụ thuộc `UserRepository`.
- `AccountStatusGuard` phụ thuộc `UserRepository`.
- Repository quản lý Entity Auth; `UserRole` dùng `UserRoleId`, `User` và `Role`.
- Security Configuration lắp Filter, Authentication Provider, Entry Point và Access Denied Handler.
- Hai error handler tạo `ErrorResponse` qua Jackson `ObjectMapper`.

**Không được vẽ:** Register Controller, Login Controller, Auth Service, `SubscriptionGuard`, AI component hoặc Frontend vì chưa tồn tại trong mã nguồn tại mốc báo cáo này.

### 5.14. DG-14 – Triển khai Docker Compose

**Loại và bố cục:** UML Deployment hoặc C4 Deployment.

**Nội dung thiết kế theo NFR-09:** Browser; container Frontend dùng Nginx; container Backend dùng Java 21 JRE; container MySQL 8; MySQL volume; healthcheck; Docker network; AI Provider ngoài Docker network; environment variables cho DB, JWT và AI key.

**Kết nối:** Browser → Frontend; Frontend → Backend; Backend → MySQL; Backend → AI Provider qua HTTPS.

**Điều kiện đưa vào phần kết quả:** chỉ chuyển sơ đồ này từ “thiết kế mục tiêu” sang “triển khai thực tế” sau khi `Dockerfile` Backend, `Dockerfile` Frontend và `docker-compose.yml` tồn tại, đồng thời `docker compose up --build` đã được kiểm chứng. Đến hết Ngày 5 chưa đủ điều kiện trình bày đây là kết quả đã triển khai.

## 6. Thứ tự thực hiện Draw.io

| Đợt | Sơ đồ | Lý do |
|---|---|---|
| Đợt 1 | DG-01, DG-05, DG-06, DG-09 | Xác lập phạm vi, cấu trúc Web, kiến trúc và dữ liệu cho Chương 2–3 |
| Đợt 2 | DG-02, DG-03, DG-04, DG-08 | Diễn giải các luồng nghiệp vụ và bảo mật có nhiều nhánh |
| Đợt 3 | DG-10, DG-11, DG-12, DG-13 | Bổ sung ORM, trạng thái và minh chứng triển khai Backend |
| Đợt 4 | DG-07, DG-14 | Hoàn thiện mô hình module và cập nhật Deployment theo mã nguồn cuối |

## 7. Quality Gate trước khi chèn hình vào báo cáo

- Tên hình và số mục khớp vị trí trong báo cáo.
- Actor, Use Case, endpoint, error code, state, Entity và table name khớp workspace.
- Use Case Diagram có đúng các Use Case cốt lõi; ERD có đúng 29 bảng và quan hệ hiện hành.
- PT expiry được thể hiện như luồng hỗ trợ read-only, không biến thành bước bắt buộc; không tạo `ROLE_GUEST`.
- AI không sở hữu calories, macro hoặc truy cập Database.
- Subscription validity dùng biên `startDate <= currentDate < endDate`.
- Sơ đồ Security tách JWT validation, Account Status, RBAC, ownership và Subscription Guard.
- Sơ đồ trạng thái không thêm enum ngoài Flyway.
- Hình đọc được ở kích thước xuất PDF; connector không che chữ hoặc cắt qua node.
- Nội dung thiết kế và nội dung đã hiện thực có chú thích khác nhau.
- Schema hiện hành có 29 bảng; DG-15 thể hiện `notifications` đã có migration V16,
  producer M7 và quan hệ `users 1-N notifications`.
- Đoạn văn sau mỗi hình giải thích quyết định, ưu điểm, giới hạn và liên hệ với yêu cầu; không chỉ lặp lại nhãn trong hình.
## Addendum sơ đồ sau M3

Lifecycle cần có `PENDING -> CANCELLED` bởi Member/Admin và `ACTIVE -> CANCELLED`
bởi Admin. Renewal là `PENDING -> PROCESSED | CANCELLED`; nhánh hủy lưu actor/time
và không cập nhật `endDate`. Tất cả phép tính thời hạn dùng snapshot tháng.

## Addendum Notification Center - source hiện thực M6/M7

| ID | Sơ đồ | Nội dung bắt buộc |
|---|---|---|
| DG-15 | ERD Notification | `users 1-N notifications`, cột, FK, indexes và unique dedup key từ V16 |
| DG-16 | Renewal request -> Admin | Transaction commit -> event -> AFTER_COMMIT listener -> Admin notification |
| DG-17 | Renewal approval -> Member | Approval commit -> listener -> Member notification -> bell polling |
| DG-18 | PT assignment | Admin assign commit -> PT và Member notifications, đúng ownership |
| DG-19 | Expiry producer | Business Clock -> mốc 30/5/1/expired -> recipient matrix -> dedup insert/no-op |
| DG-20 | Component diagram | NotificationController/Service/Repository, event listener, scheduled producer, shared frontend components |

Mỗi sequence phải có nhánh rollback không tạo notification và nhánh duplicate
no-op. Component diagram ghi REST polling 45 giây, không vẽ WebSocket, broker,
email/SMS hoặc microservice. Chỉ chuyển nhãn “planned” sang “implemented” sau
khi source, migration và test của ngày 34/37 tồn tại.
