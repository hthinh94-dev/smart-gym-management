# 06. Tiến độ hàng tuần (Weekly Progress)

## Tuần 1 (Bắt đầu từ 13/07/2026)

### Nhật ký Ngày 1 (13/07/2026) - Tuần 1

**Đã hoàn thành:**
- [x] Khởi tạo cấu trúc dự án chuẩn (`backend/`, `frontend/`, `database/`, `docs/`, `diagrams/`, `postman/`, `README.md`, `.gitignore`, `.env`).
- [x] Viết tài liệu mô tả tổng quan đề tài học thuật ([01-project-overview.md](./01-project-overview.md)).
- [x] Xác định các tác nhân và cơ chế phân quyền RBAC ([07-actors-and-roles.md](./07-actors-and-roles.md)).
- [x] Chốt phạm vi sản phẩm khả dụng tối thiểu MVP theo phương pháp MoSCoW ([02-mvp-scope.md](./02-mvp-scope.md)).
- [x] Định nghĩa vai trò của AI Engine và thiết kế luồng dữ liệu Hybrid ([03-functional-requirements.md](./03-functional-requirements.md)).
- [x] Xây dựng bộ quy tắc nghiệp vụ hệ thống làm cơ sở phát triển backend ([05-business-rules.md](./05-business-rules.md)).
- [x] Hoàn thành và commit bộ tài liệu Ngày 1.
  - Commit: `8cd5db6`
  - Message: `docs: finalize Day 1 project specifications`

**Chưa hoàn thành / Kế hoạch cho các ngày tiếp theo của Tuần 1:**
- [ ] Nghiên cứu sâu về tài liệu API của LLM (OpenAI/Gemini) và thư viện LangChain4j cho Java.
- [ ] Tìm hiểu cơ chế cấu hình Spring Security 6.x + JWT và viết thử code mẫu (Boilerplate) cho phần Auth.
- [ ] Khảo sát các thư viện UI Component của React (MUI, Ant Design) và thiết lập cấu trúc thư mục frontend nháp.
- [ ] Chuẩn bị danh sách thô 30-50 bài tập gym gốc (Master Data) để chuẩn bị nạp vào Database ở tuần sau.

**Vấn đề gặp phải:**
- Cần kiểm soát chặt chẽ thiết kế prompt và định dạng phản hồi JSON từ AI Engine để đảm bảo Backend có thể parse dữ liệu ổn định và hậu kiểm an toàn.

**Quyết định đã chốt:**
- **Phát triển ứng dụng thực tế**: Hệ thống tập trung quản lý phòng gym và hoạt động tập luyện; AI đóng vai trò công cụ hỗ trợ tạo đề xuất phù hợp dựa trên dữ liệu đã được Backend kiểm duyệt.
- **Không tự huấn luyện mô hình**: Trong phạm vi MVP 9 tuần, dự án sẽ sử dụng các LLM API thương mại sẵn có thông qua Prompt Engineering thay vì tự train/fine-tune model để đảm bảo tính khả thi.
- **Phát triển cuốn chiếu**: Ưu tiên hoàn thiện luồng nghiệp vụ khép kín giữa Admin và Member trước, tích hợp phân hệ PT ở giai đoạn sau.

---

### Phiên làm việc bổ sung (13/07/2026 — Phản biện & Hoàn thiện tài liệu)

**Mô tả:** Tiến hành các phiên phản biện toàn diện (24 lỗi logic, 15 thiếu sót, cùng các mâu thuẫn giữa các file) đối với bộ tài liệu Ngày 1 và thực hiện hoàn thiện.

**Đã hoàn thành:**
- [x] **[P0]** Tinh chỉnh văn phong học thuật [01-project-overview.md](./01-project-overview.md): loại bỏ ngôn từ khẳng định thái quá (toàn diện → trong phạm vi đề tài, tối ưu → phù hợp), xác nhận PT là Should-have và không chặn luồng MVP.
- [x] **[P0]** Cập nhật [07-actors-and-roles.md](./07-actors-and-roles.md): Làm rõ vai trò PT là Should-have và Member nhận đề xuất AI trực tiếp. Khi đăng nhập, `UserDetailsService` kiểm tra `AccountStatus`; trên các endpoint yêu cầu xác thực, `AccountStatusGuard` hoặc Method Security kiểm tra trạng thái `ACTIVE`, `LOCKED`, `DISABLED`, trong khi `JwtAuthenticationFilter` xác thực kỹ thuật token và nạp identity/roles nhưng không quyết định trạng thái tài khoản. Đảm bảo hết hạn subscription không khóa tài khoản người dùng mà chỉ chặn các chức năng yêu cầu gói ACTIVE. Sửa đổi Dashboard từ "doanh thu" thành "tổng giá trị subscription đã xác nhận mô phỏng".
- [x] **[P0]** Cập nhật [02-mvp-scope.md](./02-mvp-scope.md): Thêm `activityLevel` Enum, trường dinh dưỡng, luồng Subscription, chuyển 1RM sang Should-have; đồng bộ metadata Exercise gồm `movementPattern`, `targetBodyRegions`, `equipmentRequired`, `contraindicationTags` và `isActive`.
- [x] **[P0]** Cập nhật [03-functional-requirements.md](./03-functional-requirements.md): Đồng bộ giới hạn Planned và Actual; xóa hoàn toàn calorie/macro khỏi output schema của AI; làm rõ Backend merge chỉ số dinh dưỡng, whitelist, metadata Exercise và điều kiện thiết bị `containsAll`.
- [x] **[P0]** Cập nhật [05-business-rules.md](./05-business-rules.md): Chuẩn hóa email; tách BR-09A (Planned) và BR-09B (Actual); bổ sung BR-09C xác nhận Backend sở hữu số liệu dinh dưỡng; cấu hình whitelist `whitelist.containsAll(responseExerciseIds)` và chính sách mật khẩu không tự ý trim dữ liệu nhập.
- [x] **[P1]** Tạo mới và hiệu chỉnh [04-non-functional-requirements.md](./04-non-functional-requirements.md): Đặc tả hiệu năng, TimeLimiter tổng 30 giây, timeout mỗi attempt 15 giây, retry tối đa 1 lần, không log password/JWT/API key và Docker Compose V2 `docker compose up --build`.

---

### Nhật ký Ngày 2 (14/07/2026) - Tuần 1

**Đã hoàn thành:**
- [x] Tạo và hoàn thiện đặc tả yêu cầu chức năng chi tiết [08-functional-requirements-detail.md](./08-functional-requirements-detail.md) theo mã quy ước `FR-xx` đồng bộ cho 44 chức năng.
- [x] Tạo [09-use-case-specification.md](./09-use-case-specification.md) đặc tả chi tiết 10 Use Cases cốt lõi từ `UC-01` đến `UC-10`; mô tả đầy đủ luồng AI Hybrid tại `UC-07`.
- [x] Tích hợp 31 tiêu chí nghiệm thu Acceptance Criteria dạng Given - When - Then (BDD) cho toàn bộ Use Cases, bao gồm cả luồng thành công và kịch bản biên của Auth, Subscription, Exercise, AI/Fallback, Workout Log, Progress và khóa/mở khóa tài khoản.
- [x] Tạo [10-api-draft.md](./10-api-draft.md) phác thảo 32 API Contract chi tiết theo chuẩn RESTful cho các nhóm Auth, Member Profile, Membership, Exercise, Recommendation, Workout Plan, Workout Log, Body Progress và Admin; bổ sung ma trận truy vết endpoint → FR → UC → BR/NFR.
- [x] Tách biệt hoàn toàn API đăng ký mới và API gia hạn gói tập để thực thi chuẩn quy tắc `BR-24`.
- [x] Đồng bộ hóa Error Code Registry (`AUTH-002`, `ACC-001`, `ACC-002`, `ACC-004`, `ACC-005`, `ACC-006`, `ACC-007`, `SUB-001` đến `SUB-007`, `EXR-001`, `EXR-002`, `WRK-001`, `VAL-001`, `AI-001`, `CON-001`) và Warning Code Registry (`AI_TIMEOUT`, `AI_RESPONSE_INVALID`) từ file Quy tắc nghiệp vụ ([05-business-rules.md](./05-business-rules.md)) xuống FR, Use Case và API Contract.
- [x] Bổ sung `BR-25` để kiểm tra động hiệu lực subscription, `BR-26` để chốt vòng đời giáo án `DRAFT → ACTIVE → ARCHIVED`, `BR-27` để kiểm duyệt danh mục gói tập và `BR-28` để bảo vệ toàn vẹn tham chiếu khi ghi Workout Log.
- [x] Chuẩn hóa định dạng phản hồi JSON Success, Error và Fallback Recommendation (`recommendationSource = FALLBACK_TEMPLATE` kèm `warningCode`).
- [x] Kiểm tra và chuẩn hóa tất cả liên kết trong bộ tài liệu: chỉ sử dụng đường dẫn tương đối dạng `./`, không còn đường dẫn tuyệt đối cục bộ.
- [x] Hoàn tất Pre-Commit Quality Gate: xác nhận đủ 44 FR, 10 Use Case, 31 Acceptance Criteria, 32 API; 100 khối JSON mẫu parse hợp lệ; 18 Error Code đều được định nghĩa, sử dụng và khớp HTTP Status; 44/44 FR đều được ánh xạ trong API Traceability Matrix.

**Vấn đề gặp phải & Cách giải quyết:**
- *Vấn đề:* Phát hiện mâu thuẫn về HTTP Status Codes (400 vs 409) và lỗi trùng lặp mã lỗi giữa các file Ngày 1 và Ngày 2; luồng gia hạn gói tập bị chồng chéo với đăng ký mới.
- *Giải quyết:* Chốt lại Registry mã lỗi tập trung tại file Quy tắc nghiệp vụ, tách riêng endpoint yêu cầu gia hạn và thiết kế kịch bản xử lý logic cộng dồn thời hạn `endDate` của Admin khi phê duyệt.

**Quyết định đã chốt:**
- `JwtAuthenticationFilter` xác thực chữ ký/hạn dùng và nạp identity/roles để thiết lập `SecurityContext`; việc chặn tài khoản bị khóa/vô hiệu hóa do `AccountStatusGuard` truy vấn DB và thực thi ở các request tiếp theo. Cache trạng thái chưa được sử dụng trong implementation hiện tại.
- Toàn bộ API/UI phục vụ luồng MVP chỉ chạy độc lập giữa Admin và Member; vai trò PT vẫn được giữ nguyên ở phân hệ mở rộng `Should-have`.
- Recommendation fallback trả về HTTP 200 kèm `warningCode` và `calculatedTargets` do Backend tính cứng để đảm bảo trải nghiệm người dùng không bị gián đoạn khi AI gặp sự cố.

**Kế hoạch tiếp theo (Ngày 3):**
- [ ] Thiết kế mô hình thực thể liên kết (ERD), cấu trúc Database Schema chi tiết (Tables, Columns, Data Types, Constraints) và ánh xạ sang các Entity Java (Hibernate/Spring Data JPA).

**Minh chứng Git Ngày 2:**
- [x] Đã tạo commit sau khi hoàn tất hậu kiểm cuối cùng.
  - Commit: `c5a7a792bf1ff70ea46a4a782edcae1f399557e9`
  - Message: `docs: finalize Day 2 detailed requirements, use cases, and API contract`

---

### Nhật ký Ngày 3 (17/07/2026) - Tuần 1

**Mục tiêu:** Hoàn thiện thiết kế cơ sở dữ liệu vật lý, sơ đồ ERD, chiến lược
ánh xạ JPA/Hibernate và script DDL MySQL 8 làm nền tảng cho giai đoạn hiện thực
Backend.

**Đã hoàn thành:**
- [x] Tạo và hoàn thiện [11-database-design.md](./11-database-design.md), đặc tả
  đầy đủ 25 bảng vật lý thuộc tám nhóm Auth, Profile, Membership, Exercise,
  Workout Plan, Workout Log, Progress và AI/Nutrition.
- [x] Chốt 16 nguyên tắc thiết kế dữ liệu, danh sách Enum, khóa chính, khóa
  ngoại, unique/check constraints, soft delete, auditing fields và hệ thống
  index phục vụ các truy vấn nghiệp vụ cốt lõi.
- [x] Tách riêng bảng `subscription_renewal_requests` và thiết kế generated
  unique key để bảo vệ quy tắc một Subscription `ACTIVE`, một yêu cầu đăng ký
  mới `PENDING` và một yêu cầu gia hạn `PENDING` trong điều kiện concurrent.
- [x] Thiết kế composite unique key và composite foreign key cho
  `workout_sessions`/`workout_logs`, bảo đảm `member_id` và `log_date` của nhật
  ký luôn khớp với buổi tập theo BR-19 và BR-28.
- [x] Tạo sơ đồ ERD Mermaid
  [erd-gym-management.mmd](../diagrams/erd-gym-management.mmd), biểu diễn đủ
  25 thực thể và các quan hệ 1-1, 1-N, N-N; không tạo bảng Guest hoặc bảng
  nghiệp vụ PT riêng trong MVP.
- [x] Tạo và hoàn thiện
  [12-entity-relationship-mapping.md](./12-entity-relationship-mapping.md),
  ánh xạ 16 Java Entity và chín `@ElementCollection` theo 14 quy ước JPA;
  cấu hình LAZY loading, cascade có kiểm soát, DTO boundary, soft delete và
  optimistic locking bằng `@Version`.
- [x] Tạo [schema-draft.sql](../database/schema-draft.sql) theo đúng dependency
  tree của MySQL 8; toàn bộ 25 bảng dùng `InnoDB`, `utf8mb4` và
  `utf8mb4_unicode_ci`.
- [x] Đồng bộ tuyệt đối tên 25 bảng giữa SQL và JPA: 16 Entity tables và chín
  Element Collection tables; đồng bộ đủ 18 unique constraints của JPA và 14
  index đề xuất trong File 11.
- [x] Tách rõ dữ liệu AI và Backend tại `ai_recommendations`: Backend sở hữu
  `calculated_targets`; AI chỉ cung cấp `ai_suggestion`; lưu thêm
  `recommendation_source`, `validation_status` và `warning_code` có CHECK
  constraint trạng thái.
- [x] Seed duy nhất ba role tĩnh `ROLE_ADMIN`, `ROLE_MEMBER`, `ROLE_PT`; không
  seed Guest, User, password hoặc dữ liệu nhạy cảm.
- [x] Thực thi thành công toàn bộ script từ database trống trên MySQL 8.0.44.
  Kết quả metadata: 25 bảng, 54 CHECK constraints, 34 foreign keys, 18 unique
  constraints và ba role seed.
- [x] Hoàn thành 9/9 kiểm thử ràng buộc âm tại tầng database: chặn hai
  Subscription ACTIVE, hai Renewal PENDING, hai Workout Plan ACTIVE, planned
  sets/actual sets vượt giới hạn, Workout Log sai chủ sở hữu Session, Body
  Progress trùng ngày, trạng thái AI Recommendation sai và Gender ngoài Enum.
- [x] Database kiểm thử được tạo trong môi trường cô lập, dừng và dọn sạch sau
  khi hoàn thành; không tác động đến database phát triển hiện có.

**Vấn đề gặp phải và cách giải quyết:**
- *Vấn đề:* DDL ban đầu thiếu generated unique key cho các trạng thái
  `ACTIVE`/`PENDING`, khiến kiểm tra ở Service chưa đủ chống race condition.
  *Giải quyết:* Bổ sung generated columns kết hợp unique constraints và giữ
  `@Version` tại các Entity có khả năng xung đột.
- *Vấn đề:* Workout Log ban đầu có thể lệch Member/ngày so với Workout Session
  và cho phép mất liên kết lịch sử bằng `ON DELETE SET NULL`.
  *Giải quyết:* Sử dụng composite foreign key, chuyển các liên kết lịch sử sang
  `NOT NULL`/`ON DELETE RESTRICT` và chỉ dùng cascade cho thành phần được thực
  thể cha sở hữu hoàn toàn.
- *Vấn đề:* MySQL 8 hạn chế biểu thức CHECK tham chiếu trực tiếp các cột tham
  gia foreign key referential action.
  *Giải quyết:* Database kiểm tra vòng đời bằng trạng thái, ngày và timestamp;
  Service xác minh actor Admin và lưu khóa ngoại actor trong cùng transaction.
- *Vấn đề:* ERD ban đầu chưa thể hiện quan hệ trực tiếp từ `users` tới
  `workout_logs`, dù `workout_logs.member_id` đã tồn tại nhất quán trong thiết
  kế bảng, JPA Mapping và khóa ngoại vật lý.
  *Giải quyết:* Bổ sung quan hệ `users ||--o{ workout_logs` vào cả ERD nhúng
  trong File 11 và file Mermaid độc lập; đối chiếu tự động xác nhận toàn bộ 34
  khóa ngoại SQL đều đã được biểu diễn, không còn quan hệ thiếu hoặc thừa.

**Quyết định đã chốt:**
- Sử dụng đúng 25 bảng vật lý cho MVP; `ROLE_PT` tồn tại trong RBAC nhưng không
  có bảng nghiệp vụ PT riêng, còn Anonymous Guest không được lưu trong database.
- Dùng khóa chính `BIGINT AUTO_INCREMENT`, Enum lưu `VARCHAR`, audit timestamp
  theo UTC và ngày nghiệp vụ được Backend xác định theo timezone
  `Asia/Ho_Chi_Minh`.
- Không dùng cascade remove từ dữ liệu lịch sử sang `users`, `exercises` hoặc
  `membership_packages`; package và exercise được vô hiệu hóa bằng soft delete.
- `schema-draft.sql` là hợp đồng DDL đã kiểm chứng cho thiết kế; khi bắt đầu
  coding sẽ chuyển thành migration Flyway có version, không để Hibernate tự tạo
  schema production.

**Kế hoạch tiếp theo:**
- [ ] Chuyển DDL đã chốt thành Flyway migration đầu tiên khi khởi tạo Backend.
- [ ] Hiện thực các Entity, Enum, Embeddable ID và Repository theo File 12.
- [ ] Chuẩn bị dữ liệu master 30-50 bài tập phù hợp Enum và metadata Exercise
  để seed ở migration riêng.
- [ ] Viết integration test bằng MySQL/Testcontainers cho generated unique key,
  composite foreign key, soft delete và optimistic locking.

**Minh chứng Git Ngày 3:**
- [x] Đã tạo commit khép lại thiết kế dữ liệu Ngày 3 sau khi hoàn tất hậu kiểm.
- Commit: `652d4a9`
- Message: `docs(database): finalize Day 3 schema, ERD, and JPA mappings`

---

## Ngày 4 — Khởi tạo Backend Foundation

### Đã hoàn thành

- [x] Khởi tạo Maven Spring Boot Backend tại thư mục `backend/`.
- [x] Cấu hình Java 21 và Spring Boot 3.4.3.
- [x] Bổ sung dependencies nền tảng: Spring Web, Spring Data JPA, Validation,
  Spring Security, MySQL Driver, Flyway Core/MySQL, Actuator, Lombok và Test.
- [x] Chuẩn hóa repository bằng `.gitignore`, `.editorconfig`,
  `.gitattributes` và `.env.example` tại project root.
- [x] Cấu hình `application.yml` dùng biến môi trường, timezone UTC,
  `spring.jpa.hibernate.ddl-auto=validate` và `spring.jpa.open-in-view=false`.
- [x] Tạo 8 Flyway migrations theo module:
  `V1__create_auth_schema.sql` đến `V8__seed_system_roles.sql`.
- [x] Đối chiếu Flyway migrations với `database/schema-draft.sql`:
  25/25 bảng vật lý khớp thiết kế.
- [x] Bật JPA Auditing qua `@EnableJpaAuditing`.
- [x] Tạo `BaseEntity`, `AccountStatus`, `RoleName`.
- [x] Ánh xạ `User`, `Role`, `UserRole`, `UserRoleId` và các repository Auth.
- [x] Dùng entity trung gian `UserRole`; không dùng `@ManyToMany` trực tiếp
  vì bảng `user_roles` có audit fields.
- [x] Kiểm tra runtime: Maven test, Flyway migration, Hibernate validate
  và kết nối MySQL thành công.

### Quyết định đã chốt

- Flyway là nguồn sở hữu duy nhất của schema; Hibernate chỉ được phép validate.
- Không sửa migration đã áp dụng. Mọi thay đổi schema sau này phải tạo migration mới.
- Không lưu secret trong source code; cấu hình database lấy từ biến môi trường.
- Tại baseline Ngày 4, `ROLE_PT` chỉ tồn tại trong RBAC; phạm vi ownership/read-only được bổ sung sau bằng Flyway V11 ở Ngày 19.
- Anonymous Guest không được lưu thành role hoặc bảng trong database.

### Vấn đề đã xử lý

- Loại bỏ class `@SpringBootApplication` và test context bị trùng.
- Loại bỏ các file `.gitkeep` không còn cần thiết.
- Đồng bộ file `.env.example` với các biến kết nối MySQL (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`); cổng cụ thể do môi trường cục bộ/Docker cấu hình.

### Quyết định kiến trúc trước Ngày 5 (26/07/2026)

- [x] Đối chiếu đề xuất kiến trúc với File 02–12, Flyway migration và Backend Foundation; chốt **Modular Layered Monolith** tại [13-architecture-decision.md](./13-architecture-decision.md).
- [x] Giữ Layered Architecture, DTO/Repository/Service, JWT stateless, Enum + state-policy, AI hybrid, Adapter tại provider boundary, fallback được hậu kiểm và mapper thủ công.
- [x] Điều chỉnh để khớp đặc tả hiện hành: Resilience4j và SpringDoc OpenAPI là bắt buộc; `SubscriptionRenewalRequestStatus` chỉ có `PENDING`/`PROCESSED`; `admin` là actor/API entry point, không phải module nghiệp vụ trùng lặp.
- [x] Chốt `Clock` ngày nghiệp vụ `Asia/Ho_Chi_Minh`, audit timestamp UTC; giữ optimistic locking kết hợp lock theo phạm vi Member tại các transition đa dòng.
- [x] Loại bỏ mật khẩu database hardcode khỏi `application.yml`; datasource đọc `DB_URL` hoặc các biến `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` từ environment. File `.env` bị ignore chỉ là nguồn để Docker Compose hoặc IDE/shell nạp các biến này, không được commit.

### Kế hoạch tiếp theo

- Ngày 5: hiện thực nền Spring Security, JWT Access Token,
  `AccountStatusGuard`, response/error chuẩn và OpenAPI; chưa làm Register/Login.

---

## Ngày 5 — Security/JWT Foundation (27/07/2026)

### Đã hoàn thành

- [x] Bổ sung JJWT `0.12.6`, hoàn thiện `JwtService` cho Access Token chứa
  `sub`, `iat`, `exp` và `roles`; không tạo Refresh Token.
- [x] Loại bỏ toàn bộ JWT secret và database credential fallback khỏi source;
  ứng dụng bắt buộc nhận `JWT_SECRET`, `DB_USER`, `DB_PASSWORD` từ environment.
- [x] Kiểm tra JWT secret khi khởi động và fail-fast nếu khóa hiệu lực ngắn hơn
  32 byte theo NFR-06.
- [x] Hoàn thiện `CustomUserDetailsService`, `JwtAuthenticationFilter`,
  `SecurityConfiguration`, RBAC tạm thời và Method Security nền tảng.
- [x] Chuẩn hóa phản hồi 401/403 bằng `ErrorResponse`; token thiếu/sai/hết hạn
  trả `ACC-005`, tài khoản `LOCKED` trả `ACC-004`, tài khoản `DISABLED` trả
  `ACC-006` kèm `details.accountStatus`.
- [x] Hoàn thiện nền `AccountStatusGuard` theo email/User ID; chưa gắn vào
  endpoint nghiệp vụ vì kế hoạch thực hiện việc này cùng endpoint bảo vệ sau.
- [x] Bổ sung SpringDoc OpenAPI và mở public `/v3/api-docs`, `/swagger-ui/**`.
- [x] Đồng bộ `.env.example` ở root/backend theo một bộ biến; `.env` không bị
  Git theo dõi; dọn toàn bộ `.gitkeep` không còn cần thiết.

### Cơ chế xác thực và phân quyền

Hệ thống sử dụng Spring Security để cung cấp một chuỗi xử lý thống nhất cho xác
thực, phân quyền RBAC và phản hồi lỗi 401/403. JWT Access Token được chọn vì phù
hợp với REST API và React client: server không lưu session đăng nhập, mỗi request
tự mang Bearer token đã ký. Mô hình stateless giúp backend mở rộng độc lập giữa
các request, nhưng token đã phát hành không bị thu hồi trực tiếp khi trạng thái
tài khoản thay đổi.

Trong luồng request, `JwtAuthenticationFilter` đọc Bearer token, kiểm tra chữ ký
và hạn dùng, nạp identity/roles qua `CustomUserDetailsService`, sau đó thiết lập
`SecurityContext`. Filter không dùng `accountStatus` để quyết định chặn request.
`AccountStatusGuard` truy vấn trạng thái hiện hành ở tầng endpoint/Method Security,
nhờ đó token cũ của tài khoản `LOCKED` hoặc `DISABLED` vẫn bị chặn bằng
`ACC-004`/`ACC-006`. Mật khẩu được băm bằng BCrypt strength 12 và không xuất hiện
trong JWT, response hoặc log.

Anonymous Guest chỉ là actor chưa xác thực, không được lưu thành `ROLE_GUEST`.
Tại mốc Ngày 5, `ROLE_PT` mới chỉ được seed để mở rộng RBAC và chưa có bảng/API
nghiệp vụ. Ngày 19 bổ sung ownership và expiry view tối thiểu; luồng bắt buộc
Admin-Member vẫn không phụ thuộc PT.

### Kiểm thử và minh chứng

- [x] Chạy `mvnw.cmd clean test`: **26 test pass**,
  không failure/error.
- [x] Biên dịch sạch 21 main classes và 6 test classes bằng Java release 21.
- [x] Flyway validate thành công 8 migration trên MySQL 8.0.44; Hibernate
  khởi tạo `EntityManagerFactory` với schema hiện tại.
- [x] Test JWT bao phủ generate, extract username, đúng/sai user, hết hạn,
  sai chữ ký và secret dưới 32 byte.
- [x] Test Security bao phủ UserDetails `ACTIVE/LOCKED/DISABLED`,
  AccountStatusGuard, body lỗi 401/403, request thiếu token và OpenAPI public.

### Quyết định và lưu ý

- Generic RBAC 403 dùng `AUTH-002` đã được đăng ký trong Error Code Registry;
  các lỗi trạng thái tài khoản vẫn dùng đúng `ACC-004`/`ACC-006`.
- File `.env` cục bộ phải được cập nhật đúng database đang chạy và phải được
  IDE/shell hoặc Docker Compose nạp trước khi khởi động ứng dụng.

### Kế hoạch tiếp theo

- Ngày 6: hiện thực `POST /api/v1/auth/register` theo API Draft, gồm DTO,
  validation mật khẩu, normalize email, BCrypt, `ROLE_MEMBER`, `ACTIVE`,
  `ACC-001` và `ACC-002`; không cho client truyền role/account status.

---

## Ngày 6 — Register API (28/07/2026)

### Đã triển khai source

- [x] Tạo `RegisterRequest` và `RegisterResponse`; request trim họ tên/email,
  giữ nguyên password, áp dụng validation BR-18 và không nhận role/account status.
- [x] Tạo `ErrorCode`, `BusinessException`, `GlobalExceptionHandler`; chuẩn hóa
  `ACC-001`, `ACC-002`, `VAL-001`, `SYS-001` và không trả stack trace/SQL/class Java.
- [x] Tạo `UserRoleRepository` và `AuthService.register()` trong transaction:
  normalize email, lấy `ROLE_MEMBER`, BCrypt strength 12, tạo User `ACTIVE`,
  lưu `UserRole` và bắt race condition tại `uk_users_email`.
- [x] Tạo `AuthController` cho `POST /api/v1/auth/register`, trả HTTP 201 bằng
  `ApiResponse<RegisterResponse>` và bổ sung mô tả OpenAPI.
- [x] Thêm CORS từ `CORS_ALLOWED_ORIGINS`; mặc định chỉ cho
  `http://localhost:5173`, hỗ trợ nhiều origin cụ thể và fail-fast nếu có wildcard.
- [x] Tạo `AuthServiceTest` và `AuthControllerTest` bao phủ success, normalize,
  BCrypt, validation password/email, confirm password, duplicate/race condition,
  payload cố gửi role/status, malformed JSON và response không lộ password.
- [x] Tạo `WebCorsConfigurationTest` cho nhiều origin cụ thể, loại trùng và
  fail-fast với danh sách rỗng hoặc mọi dạng wildcard.
- [x] Tạo `AuthRegistrationIntegrationTest` để kiểm tra qua full Spring context
  và MySQL: lưu User/UserRole, BCrypt, chống privilege escalation và email trùng.
- [x] Hoàn thiện React Register bằng React Router, React Query, React Hook Form,
  Zod và Axios; LoginPage giữ đúng vai trò màn hình đích của Ngày 6.
- [x] Tạo Postman collection cho success, `ACC-001`, `ACC-002`, `VAL-001` và
  payload cố gắng tự gán role/account status.

### Kết quả kiểm thử xác nhận

- [x] `mvnw.cmd clean test`: 61 test pass, 0 failure, 0 error, 0 skipped;
  toàn bộ 26 test Ngày 5 tiếp tục pass.
- [x] Flyway validate đủ 8 migration, schema ở version 8 và Hibernate khởi tạo
  `EntityManagerFactory` thành công trên MySQL 8.
- [x] Frontend `npm run test -- --run`: 6 test pass.
- [x] Frontend `npm run build`: production build thành công.
- [x] Đã kiểm thử local Register success/error/CORS, dữ liệu `ACTIVE + ROLE_MEMBER`,
  BCrypt và unique email trong database.

**Kết luận:** Ngày 6 đã hoàn thành trong phạm vi local. Deploy staging được hoãn
theo phạm vi đã thống nhất và không được ghi nhận là đã thực hiện.

---

## Ngày 7 — Login và Current User API (29/07/2026)

### Đã triển khai source

- [x] Tạo `LoginRequest`, `LoginResponse`, `LoginUserResponse` và
  `CurrentUserResponse`; email được trim/lowercase, password đăng nhập không trim
  và không áp lại chính sách mật khẩu của Register.
- [x] Bổ sung `ACC-007` cho sai email/password, giữ `ACC-004` cho `LOCKED` và
  `ACC-006` cho `DISABLED`; Login Service tự ánh xạ lỗi, không dùng JWT entry point.
- [x] Tạo `AuthService.login()` qua `AuthenticationManager`; chỉ cấp JWT sau khi
  xác thực thành công và kiểm tra lại trạng thái tài khoản.
- [x] JWT tiếp tục chứa `sub`, `roles`, `iat`, `exp`; `expiresIn` được đổi từ
  millisecond cấu hình sang giây, mặc định là `3600`, không hardcode trong response.
- [x] Tạo `AuthenticatedUserPrincipal` chứa User ID, họ tên, email, role,
  authorities, account status và created time để các module sau lấy ownership từ
  `SecurityContext`, không nhận User ID tùy ý từ client.
- [x] Tạo `GET /api/v1/users/me`; endpoint gọi `AccountStatusGuard` theo User ID,
  nên token cũ của tài khoản `LOCKED`/`DISABLED` trả đúng `ACC-004`/`ACC-006`.
- [x] Thay Login mock bằng Axios API thật; thêm Auth Context, `sessionStorage`,
  Bearer request interceptor và response interceptor chỉ xóa phiên với `ACC-005`.
- [x] Sau Login, frontend gọi `/users/me` để xác nhận principal; nếu bước xác nhận
  thất bại thì rollback token vừa lưu và giữ trạng thái anonymous.
- [x] LoginPage dùng React Hook Form, Zod và TanStack Query; có loading, hiện/ẩn
  password, lỗi `ACC-004`/`ACC-006`/`ACC-007`, lỗi mạng và trạng thái thành công.
- [x] Cập nhật API Draft: ví dụ `expiresIn` là `3600`, khớp cấu hình mặc định
  `JWT_ACCESS_TOKEN_EXPIRATION_MS=3600000`.
- [x] Khai báo OpenAPI security scheme `bearerAuth`; Swagger UI có nút `Authorize`
  và tự gắn `Authorization: Bearer <token>` cho `/api/v1/users/me`.
- [x] Cập nhật Postman thành chuỗi UC-01/UC-02: Register, Login, `/users/me`,
  sai password, token sai và token thiếu.

### Kiểm thử và minh chứng

- [x] Unit/WebMvc test bao phủ login success, normalize email, giữ nguyên password,
  sai email/password cùng `ACC-007`, trạng thái tài khoản và không cấp token khi lỗi.
- [x] JWT test xác nhận claims bắt buộc và `expiresIn` khớp cấu hình.
- [x] Integration test qua full Spring Security chain và MySQL bao phủ login,
  `/users/me`, token thiếu/sai/hết hạn và token cũ sau khi khóa/vô hiệu hóa tài khoản.
- [x] Toàn bộ 61 test đến hết Ngày 6 tiếp tục pass; regression hiện có 83 test,
  0 failure, 0 error, 0 skipped.
- [x] Frontend có 22 test pass; production build thành công, gồm test chống hiển thị
  success từ phiên cũ và test xóa phiên cũ sau khi đăng ký tài khoản mới.
- [x] Flyway validate 8 migration, schema version 8; Hibernate khởi tạo thành công.

**Kết luận:** Source backend/frontend, kiểm thử tự động và kiểm thử localhost thủ công
theo mục 16 của Ngày 7 đã hoàn thành. Luồng Register → Login → `/users/me`, Swagger
Authorize và các trường hợp lỗi xác thực đã được xác nhận hoạt động đúng.

---

## Ngày 8 — Admin Account Status (30/07/2026)

### Đã triển khai source

- [x] Tạo `PageResponse`, DTO Admin User, `BusinessClockConfiguration`, projection
  và native query danh sách tài khoản có pagination, search, role/status filter.
- [x] `hasActiveSubscription` được tính động theo `status = ACTIVE`,
  `startDate <= today < endDate` bằng ngày nghiệp vụ `Asia/Ho_Chi_Minh`, không N+1.
- [x] Tạo `AdminUserService` và `AdminUserController` cho list/lock/unlock; transition
  target dùng pessimistic lock, chỉ `ACTIVE -> LOCKED -> ACTIVE` và không sửa subscription.
- [x] Chặn Admin tự khóa, khóa Admin khác, thao tác với `DISABLED`, lý do ngoài
  10-500 ký tự và lý do hết hạn gói tập; Admin hiện hành luôn qua `AccountStatusGuard`.
- [x] Tạo Protected Route, Role Route, layout Admin/Member, trang User Management,
  search debounce, filter, pagination, dialog lock/unlock và các trạng thái UI.
- [x] Login điều hướng theo role sau khi `/users/me` xác nhận principal; `ACC-005`
  tiếp tục xóa session, token cũ của Member bị khóa nhận `ACC-004`.

### Kiểm thử và minh chứng

- [x] `mvnw.cmd clean test`: 110 test pass, 0 failure, 0 error, 0 skipped;
  toàn bộ 83 test đến hết Ngày 7 tiếp tục pass.
- [x] Flyway validate 8 migration, schema version 8 và Hibernate khởi tạo thành công.
- [x] Frontend có 33 test pass; Vite production build thành công.
- [x] Kiểm thử localhost hoàn tất: Admin list/search/filter, lock Member, token cũ
  và login mới bị `ACC-004`, unlock rồi login lại thành công, Member bị `AUTH-002`
  tại Admin API và subscription trước/sau thao tác không thay đổi.
- [x] UI được kiểm tra ở viewport desktop/laptop theo phạm vi Ngày 8.

**Kết luận:** UC-10 đã hoàn thành trong phạm vi local. Admin quản lý trạng thái tài
khoản đúng RBAC và state transition; JWT stateless vẫn bị Guard chặn theo trạng thái
DB hiện hành, còn subscription độc lập với thao tác lock/unlock. Deploy tiếp tục hoãn
đến Gate đóng M1.

---

## Ngày 9 — React Skeleton và OpenAPI Gate (31/07/2026)

### Đã triển khai source

- [x] Chuẩn hóa OpenAPI cho toàn bộ Auth, Current User và Admin User API; response
  thành công/lỗi dùng schema cụ thể, Bearer JWT được khai báo nhất quán và các
  trường password chỉ dùng để ghi (`writeOnly`).
- [x] Bổ sung test OpenAPI kiểm tra đủ sáu operation M1, security requirement,
  response schema và bảo đảm password không xuất hiện trong response DTO.
- [x] Hoàn thiện React application shell với Public Only Route, Protected Route,
  Role Route, layout Member/Admin và điều hướng mặc định theo role hiện hành.
- [x] Khôi phục phiên bằng `/users/me`; interceptor xóa session khi gặp
  `ACC-004`, `ACC-005` hoặc `ACC-006`, ngăn trạng thái đăng nhập thành công cũ
  xuất hiện lại khi người dùng chưa submit form.
- [x] Sửa entry HTML dùng đúng `src/main.tsx`, cập nhật title dùng chung và giữ
  production build độc lập với source JavaScript cũ không tồn tại.
- [x] Postman có 21 request bao phủ Register, Login, Current User, Admin
  list/search/filter/lock/unlock và các mã lỗi Auth/RBAC bắt buộc của M1.

### Kiểm thử và minh chứng

- [x] `mvnw.cmd clean test`: 200 test pass, 0 failure, 0 error, 0 skipped;
  toàn bộ 110 test đến hết Ngày 8 tiếp tục pass.
- [x] Flyway validate đủ 8 migration, schema version 8; Hibernate khởi tạo
  `EntityManagerFactory` thành công trên MySQL 8.
- [x] Frontend có 43 test pass; Vite production build thành công.
- [x] Full flow localhost đã xác nhận: Register/Login/restore/logout, Member bị
  chặn khỏi Admin, Admin bị chặn khỏi Member, Admin list/search, lock Member làm
  token cũ bị chặn, unlock và đăng nhập lại thành công.
- [x] Swagger UI có nút `Authorize`; sáu operation M1 hiển thị response contract
  đúng và không yêu cầu ghép thủ công Authorization header.

**Kết luận:** Ngày 9 hoàn thành trong phạm vi local. OpenAPI contract, React shell,
auth session và route protection đã đồng bộ với Backend; M1 chuyển sang Review
hardening theo kế hoạch.

---

## Review M1 — Hardening Backend (01/08/2026)

### Đã xử lý

- [x] Cấu hình Maven Surefire nạp Mockito `5.14.2` bằng `-javaagent` từ local
  Maven repository; không thay đổi dependency test hoặc phạm vi test.
- [x] Loại bỏ cảnh báo Spring tự dò `UserDetailsService` khi đã có provider:
  `AuthenticationManager` hiện tạo `ProviderManager` với
  `DaoAuthenticationProvider`, `CustomUserDetailsService` và BCrypt strength 12
  một cách tường minh.
- [x] Loại `UserDetailsServiceAutoConfiguration` khỏi bốn `@WebMvcTest` controller
  slice; không còn bean in-memory/password ngẫu nhiên hoặc cảnh báo hai
  `UserDetailsService` trong log test.
- [x] Giữ nguyên `JwtAuthenticationFilter`, `AccountStatusGuard`, stateless
  session, RBAC và các mã lỗi `ACC-004`, `ACC-005`, `ACC-006`.

### Kiểm thử và minh chứng

- [x] Sau khi nạp biến từ `.env` vào PowerShell process, `mvnw.cmd clean test`:
  200 test pass, 0 failure, 0 error, 0 skipped.
- [x] Flyway validate đủ 8 migration, Hibernate khởi tạo thành công trên MySQL 8.
- [x] Log Surefire không còn cảnh báo Mockito dynamic attach hoặc cảnh báo
  `AuthenticationProvider`/`UserDetailsService` auto-configuration.
- [x] Frontend regression không bị ảnh hưởng: 43 test pass và Vite production
  build thành công.
- [x] OpenAPI runtime có đúng 6 operation M1 và `bearerAuth` dạng HTTP Bearer JWT;
  Postman collection parse hợp lệ với 21 request, `baseUrl` local đúng
  `/api/v1`.
- [x] Smoke test API thật pass 66 assertion: normalize email, chống tự gán
  role/status, `ACC-001`, `ACC-002`, `ACC-004`, `ACC-005`, `ACC-007`,
  `AUTH-002`, current user, Admin search/filter/page, lock, token cũ, unlock và
  đăng nhập lại.
- [x] Snapshot database trước/sau smoke test giữ nguyên 13 user và 1
  subscription; không còn dữ liệu `m1.e2e.*`, Flyway vẫn có 8 migration thành
  công ở schema version 8.
- [x] Frontend local trả HTTP 200 cho `/`, `/login`, `/register`, `/member`,
  `/admin/users`; route protection, loading/error/empty state tiếp tục được bao
  phủ bởi 43 test component/router.

**Kết luận:** M1 đã hoàn thành trong phạm vi local và đạt gate kỹ thuật để tạo
commit/tag `v0.1.0-m1-auth`. Cấu hình xác thực rõ ràng hơn nhưng hành vi đăng
nhập, JWT, Guard, RBAC và subscription không đổi. Không deploy web trong M1.

---

## Ngày 12 — Profile Persistence (03/08/2026)

### Đã triển khai source

- [x] Chốt `PROF-001`: Member mới chưa có Profile là trạng thái hợp lệ; GET
  profile trả HTTP 404 và không tạo dữ liệu thể trạng giả.
- [x] Bổ sung tám enum Profile khớp migration V2 và File 11.
- [x] Ánh xạ `MemberProfile` với User và năm collection table bằng
  `@ElementCollection`; không sửa migration V2 hoặc thêm quan hệ ngược vào User.
- [x] Hoàn thiện repository, response DTO, service read-only và
  `GET /api/v1/member/profile`; ownership lấy từ `AuthenticatedUserPrincipal` và
  `AccountStatusGuard` chạy trước nghiệp vụ.
- [x] Cập nhật OpenAPI và API Draft cho response 200, `PROF-001`, `ACC-004`,
  `ACC-005`, `ACC-006` và `AUTH-002`; chưa đưa `calculatedTargets` vào Ngày 12.
- [x] Hoàn thiện Member layout và Profile shell desktop/laptop với loading,
  empty, read-only, network error, retry và CTA chuẩn bị cho Ngày 13.
- [x] Route `/member/profile` chỉ cho `ROLE_MEMBER`; API client gọi đúng
  `/api/v1/member/profile` và kiểm tra response contract trước khi hiển thị.

### Kiểm thử và minh chứng

- [x] Targeted Backend: 16 test pass, 0 failure, 0 error, 0 skipped.
- [x] Flyway validate đủ 8 migration; Hibernate khởi tạo thành công với schema
  version 8 trên MySQL 8.0.44.
- [x] Targeted Frontend Ngày 12: 10 test pass; kiểm tra route bảo vệ bổ sung:
  6 test pass.
- [x] Không chạy full M1 regression, frontend production build hoặc manual
  localhost, đúng giới hạn Coding Day của kế hoạch M2.
- [x] Cập nhật Chương 3 và Chương 4 của bản nháp báo cáo với thiết kế miền
  Profile, năm collection table, ownership theo Principal, API đọc và kết quả
  targeted test.

**Kết luận:** Ngày 12 hoàn thành Gate Profile Persistence. Backend, Frontend,
database schema, security ownership và response contract đã đồng bộ; sẵn sàng
chuyển sang Profile update và Calculator của Ngày 13.

---

## Ngày 13 — Profile Update và Calculator (04/08/2026)

### Đã triển khai source

- [x] Thêm `PUT /api/v1/member/profile` dạng upsert theo Member hiện hành;
  owner lấy từ `AuthenticatedUserPrincipal`, không nhận ID từ client.
- [x] Áp dụng `AccountStatusGuard`, RBAC `ROLE_MEMBER`, transaction và không
  tạo `BodyProgress` trong Ngày 13.
- [x] Thêm `BiometricCalculationService` stateless, dùng `Clock` và ngày
  nghiệp vụ `Asia/Ho_Chi_Minh`; tính BMI, BMR, TDEE, calories và macros theo
  công thức đã chốt, làm tròn hai chữ số và không lưu calculated targets.
- [x] Bổ sung validation BR-23, sanitize collection, giới hạn 10 phần tử và
  50 ký tự mỗi phần tử; response trả đủ `calculatedTargets`.
- [x] Frontend dùng React Hook Form + Zod cho form Profile, hỗ trợ create,
  update, loading/error/success state, lỗi theo field, React Query cache và
  chống submit lặp.
- [x] Frontend gọi cùng contract `/api/v1/member/profile`; API client kiểm
  tra response và tự gắn Bearer token qua Axios instance.

### Kiểm thử và minh chứng

- [x] Backend targeted: 53 test pass, 0 failure, 0 error, 0 skipped; integration
  test trên MySQL xác nhận transaction rollback khi Calculator lỗi sau bước save.
- [x] Frontend targeted Profile: 16 test pass, 0 failure, 0 error.
- [x] Flyway validate đủ 8 migration; Hibernate khởi tạo thành công trên
  MySQL 8.0.44.
- [x] Kiểm thử có tuổi trước/trong/sau sinh nhật, bốn mức hoạt động, ba mục
  tiêu, nữ/nam, timezone mặc định khác nhau, ngày nghiệp vụ Việt Nam,
  validation boundary và response contract.

**Kết luận:** Ngày 13 hoàn thành phần source và targeted verification. API
Profile Update, Calculator và giao diện Profile đã đồng bộ; full regression,
production build và manual localhost được giữ cho ngày Local QA M2 theo kế
hoạch.

---

## Ngày 14 — Body Progress và tích hợp M2 (05/08/2026)

### Đã triển khai source

- [x] Thêm Entity `BodyProgress` kế thừa `BaseEntity`, liên kết User bằng
  `member_id` và giữ unique constraint `uk_body_progress_member_date` đã có
  trong migration V7.
- [x] Repository dùng atomic MySQL upsert `INSERT ... ON DUPLICATE KEY UPDATE`;
  không dùng chuỗi `find → insert` có race condition.
- [x] Thêm request/response DTO, validation cân nặng dương, ngày bắt buộc và
  chặn ngày tương lai theo `Asia/Ho_Chi_Minh`.
- [x] Service lấy owner từ `AuthenticatedUserPrincipal`, chạy
  `AccountStatusGuard`, chỉ cho `ROLE_MEMBER`, dùng transaction và không trả
  Entity trực tiếp.
- [x] Hoàn thiện `POST` và `GET /api/v1/member/body-progress`, OpenAPI bearer
  contract và response `200/400/401/403`.
- [x] Frontend có form, lịch sử, widget cân nặng gần nhất, loading/error/empty/
  success state và cache update-in-place.
- [x] Sau khi Profile PUT thành công, frontend gửi Progress bằng cân nặng trong
  response và ngày nghiệp vụ Việt Nam. Hai request độc lập; nếu Progress lỗi,
  Profile vẫn giữ trạng thái đã lưu và người dùng có thể retry riêng.
- [x] API Draft và Postman được đồng bộ với contract Ngày 14; analytics theo
  tuần được giữ cho giai đoạn Progress Analytics sau M2.
- [x] Postman M1–M2 có 29 request: 21 request Auth/RBAC/Admin của M1, 2 request
  Profile/Calculator và 6 request Body Progress; collection không chứa
  credential hoặc token thật.

### Kiểm thử và minh chứng

- [x] 18 test Body Progress bao phủ Entity, Repository, Service, Controller và
  Integration trên MySQL: insert, upsert cùng ngày, không trùng dòng, hai ngày,
  validation, ownership, Guard, timezone và bảo toàn lịch sử.
- [x] Full Backend regression: 271 test pass, 0 failure, 0 error; Flyway validate
  đủ 8 migration và Hibernate khởi tạo thành công trên MySQL 8.0.44.
- [x] Frontend targeted Profile/Progress: 30 test pass, gồm ngày tương lai,
  cân nặng không dương, Profile success → Progress và retry riêng khi Progress
  lỗi.
- [x] Full Frontend regression: 75 test pass, 0 failure; Vite production build
  thành công sau khi hoàn tất source và tích hợp Profile → Progress.

**Kết luận:** Source Ngày 14 đã hoàn thành và contract Backend/Frontend đồng
bộ. Full manual localhost và gate M2 tiếp tục được thực hiện trong Ngày 15 theo
kế hoạch, không mở rộng thêm feature trong Ngày 14.

---

## Bổ sung sau Ngày 14 — Mở rộng Profile và Body Progress (06/08/2026)

- [x] Mở rộng mục tiêu thể chất thành `MUSCLE_GAIN`, `WEIGHT_GAIN`, `FAT_LOSS`,
  `WEIGHT_LOSS`; cho phép chọn tối đa hai mục tiêu và giữ mục tiêu chính ở
  `fitnessGoal` để tính calo tương thích với công thức cũ.
- [x] Thêm `target_weight_kg` và kiểm tra hướng tăng/giảm cân ở cả Zod và
  Service; bổ sung ghi chú `mobility_limit_notes` tự nhập tối đa 500 ký tự.
- [x] Thêm danh sách `member_fitness_goals`, tùy chọn thực phẩm phổ biến và
  hỗ trợ chọn tất cả thiết bị, nhóm cơ, hạn chế vận động trong Frontend.
- [x] Thêm `muscle_mass_kg` và `fat_mass_kg` tùy chọn vào `body_progress`; các
  trường cũ vẫn được giữ nguyên khi request cập nhật cùng ngày không gửi hai
  giá trị này.
- [x] BMI trả thêm phân loại `UNDERWEIGHT`, `NORMAL`, `OVERWEIGHT`, `OBESE`;
  giao diện tách rõ phần chỉ số, chỉ tiêu dinh dưỡng và hiển thị tiến độ đạt
  cân nặng mục tiêu.
- [x] Body Progress lấy bản ghi sớm nhất làm cân nặng ban đầu; thông báo và
  từng dòng lịch sử hiển thị tăng/giảm so với baseline, đồng thời hiển thị rõ
  cân nặng ban đầu cạnh tiêu đề cột `Cân nặng`.
- [x] Widget đặt dòng xanh `Còn cách mục tiêu X.XX kg` hoặc trạng thái đã đạt
  ngay dưới cân nặng hiện tại; khối cân nặng mục tiêu chỉ giữ con số đích.
- [x] Flyway V9–V10 validate thành công; full regression đạt 274 Backend test,
  80 Frontend test và Vite production build pass.

---

## Ngày 15 — Local QA, fix và đóng gate M2 (07/08/2026)

- [x] Đối chiếu đầy đủ contract Profile, Calculator và Body Progress với DTO,
  Entity, Service, Flyway V1–V10, Frontend type/schema và Postman.
- [x] Full Backend regression đạt 274/274 test, không failure/error/skipped;
  Flyway validate 10 migration, schema version 10 và Hibernate validate thành
  công trên MySQL 8.0.44.
- [x] Full Frontend regression đạt 80/80 test; TypeScript compile và Vite
  production build thành công.
- [x] Manual localhost QA Auth/RBAC/Profile/Calculator/Body Progress, Swagger
  và Postman đã được xác nhận thành công; không còn lỗi P0/P1.
- [x] Đồng bộ DDL tổng hợp và ERD với `member_fitness_goals`,
  `target_weight_kg`, `mobility_limit_notes`, `muscle_mass_kg` và
  `fat_mass_kg`.
- [x] Body Progress phân biệt cân nặng ban đầu, hiện tại và mục tiêu; mức
  tăng/giảm dùng baseline đầu tiên, còn khoảng cách mục tiêu nằm ngay dưới cân
  nặng hiện tại.
- [x] Hoàn thiện Chương 4 báo cáo với bảng 23 test case M2, kết quả gate, defect
  log, ảnh minh chứng Profile/Calculator/Body Progress/Swagger và bảng tiến độ
  Ngày 15.

**Kết luận:** M2 đã hoàn tất local và đủ điều kiện commit, push, gắn tag
`v0.2.0-m2-profile`. Deploy vẫn tuân theo Deploy Gate 1 sau M3.

---

## Ngày 16 — Landing Page và Membership Package (07/08/2026)

### Phạm vi đã hoàn thành

- [x] Tạo Landing Page tại `/` cho Guest, gồm Smart Gym header, hero visual,
  CTA Login/Register, benefits, package preview và footer.
- [x] Landing gọi `GET /api/v1/packages` qua Axios/React Query; không hard-code
  package và không hiển thị package inactive.
- [x] Bổ sung loading, error + retry và empty state cho danh mục package.
- [x] Khi đang restore session, Landing không hiển thị sai luồng Guest. Từ Ngày
  17, ROLE_MEMBER được phép xem Landing để chọn gói và chuyển tới luồng đăng
  ký; ROLE_ADMIN/ROLE_PT vẫn được chuyển theo khu vực tương ứng.
- [x] Thêm `MembershipPackage` entity kế thừa `BaseEntity`, đối chiếu đúng
  bảng `membership_packages` từ Flyway V3, không tạo migration trùng.
- [x] Thêm Repository với public active-only query, Admin query active/inactive,
  tìm ID, normalized name và sort ổn định.
- [x] Thêm normalize tên bằng trim, gom khoảng trắng và lowercase; unique
  constraint được bắt để xử lý cả race condition giữa hai request.
- [x] Thêm public Package API và Admin Package API:
  `GET /api/v1/packages`, `GET/POST /api/v1/admin/packages`,
  `PUT/DELETE /api/v1/admin/packages/{id}`.
- [x] Admin CRUD yêu cầu `ROLE_ADMIN`, gọi `AccountStatusGuard`, không cho
  client tự gán `isActive`, DELETE chỉ soft inactive và giữ lịch sử liên kết.
- [x] Đồng bộ error code `SUB-002`, `SUB-007`, `VAL-001`, `ACC-005` và
  `AUTH-002` với Error Registry, API Draft và Frontend parser.
- [x] Frontend Admin Package có list, create, update, deactivate, confirm,
  validation, loading/error/empty/success state và React Query cache invalidation.

### Kiểm thử Ngày 16

- [x] Backend targeted: **29/29 test pass**, gồm Entity, Repository, Service,
  Controller, RBAC, OpenAPI, normalize, duplicate, soft inactive và rollback
  create/update trên MySQL thật.
- [x] Flyway validate đủ 10 migration; schema version 10; Hibernate validate
  thành công với MySQL 8.0.44.
- [x] Frontend targeted: **21/21 test pass**, gồm Landing, package API,
  Package Preview, Admin create/update/deactivate, validation, retry, empty
  state, duplicate submit và Member route protection.
- [x] Vite production build thành công.
- [x] Live local `GET http://localhost:8080/api/v1/packages` trả dữ liệu thật
  từ MySQL; Landing `http://localhost:5173` hiển thị package active.
- [x] OpenAPI có đủ public package operation và Admin package CRUD operation.
- [x] Không triển khai Subscription, Approval, Renewal, SubscriptionGuard hoặc
  expiry reminder trong Ngày 16; các phần này giữ đúng lịch Ngày 17-19.

**Kết luận:** Ngày 16 hoàn thành phần coding và targeted verification của M3.
Backend, Frontend, database schema, API Draft, Functional Requirements,
RBAC, OpenAPI và package response contract đã đồng bộ. Full local QA M1-M3
và Deploy Gate được giữ cho Ngày 20/21 theo kế hoạch; chưa deploy trong Ngày 16.

## Ngày 17 — Đăng ký gói tập mới (08/08/2026)

### Phạm vi đã thực hiện

- [x] Thêm `MemberSubscription` ánh xạ bảng `member_subscriptions` từ Flyway V3,
  không tạo migration trùng.
- [x] Snapshot tên, thời lượng và giá package tại thời điểm Member gửi yêu cầu;
  request mới luôn có `status = PENDING`, `startDate = null`, `endDate = null`.
- [x] Dùng `@Version`, quan hệ lazy không cascade xóa và `toString()` không
  dereference lazy graph.
- [x] Thêm repository kiểm tra ACTIVE hợp lệ theo
  `startDate <= businessDate < endDate`, request PENDING và ownership theo
  `memberId`; chuẩn bị pessimistic lock cho luồng duyệt Ngày 18.
- [x] Thêm `POST /api/v1/member/subscriptions` và
  `GET /api/v1/member/subscriptions/current` với DTO/envelope/OpenAPI chuẩn.
- [x] Chặn package không tồn tại `SUB-002`, package inactive `SUB-003`, ACTIVE
  hợp lệ `SUB-004`, current không tồn tại `SUB-005` và PENDING trùng `SUB-006`.
- [x] Lấy Member ID từ `AuthenticatedUserPrincipal`, kiểm tra ROLE_MEMBER và
  `AccountStatusGuard`; không nhận Member ID từ request.
- [x] Dùng unique constraint `uk_member_subscriptions_one_pending` làm lớp
  bảo vệ cuối cho hai request đồng thời; lỗi duplicate được ánh xạ về `SUB-006`.
- [x] Frontend có route `/member/subscription`, tải package active, chọn package,
  chống submit lặp và hiển thị trạng thái PENDING/ACTIVE cùng lỗi nghiệp vụ.

### Kiểm thử Ngày 17

- [x] Backend targeted: **20/20 test pass**, gồm entity, repository MySQL thật,
  service, controller, RBAC, ownership, biên `endDate` exclusive và concurrent
  unique constraint.
- [x] Frontend targeted: **28/28 test pass**; Vite production build pass.
- [x] Flyway validate đủ 10 migration, schema version 10, Hibernate validate
  thành công trên MySQL 8.0.44.
- [x] Live local `GET http://localhost:8080/api/v1/packages` trả HTTP 200;
  OpenAPI có hai endpoint Member Subscription và Bearer authentication.
- [x] Không triển khai Approval, Cancel, Renewal, SubscriptionGuard hoặc
  full local QA trong Ngày 17; các phần đó giữ đúng kế hoạch Ngày 18-20.

**Kết luận:** Ngày 17 hoàn thành phạm vi source và targeted verification.
Frontend gọi đúng hai endpoint backend qua `httpClient`, route Member và RBAC
đã liên kết; chưa commit và chưa deploy.

## Ngày 18 — Approval, Cancel và Renewal (09/08/2026)

### Phạm vi đã hoàn thành

- [x] Thêm `SubscriptionRenewalRequest` và `RenewalRequestStatus` theo bảng
  `subscription_renewal_requests` của Flyway V3; giữ snapshot duration, giá và
  tên package, `@Version` và unique constraint cho một renewal `PENDING`.
- [x] Thêm Admin list/approve/cancel và Member renewal request. API phân biệt
  `NEW_SUBSCRIPTION` với `RENEWAL`, không suy luận loại request chỉ từ ID.
- [x] Approval dùng transaction, pessimistic lock cho Admin/User/Subscription
  hoặc Renewal Request, kiểm tra lại ownership/trạng thái/package và dùng
  `Clock` theo `Asia/Ho_Chi_Minh`.
- [x] Renewal cộng duration snapshot vào `endDate` hiện tại, không tạo ACTIVE
  Subscription thứ hai; Cancel giữ nguyên snapshot và không xóa record.
- [x] Race condition từ optimistic/unique constraint được ánh xạ về `CON-001`;
  duplicate renewal request được ánh xạ về `SUB-006`.
- [x] Frontend Admin có danh sách PENDING, lọc loại request, approve/cancel,
  loading/error/success và invalidate cache; Member hiển thị trạng thái ACTIVE,
  gửi renewal và khóa nút khi renewal đang PENDING.

### Kiểm thử Ngày 18

- [x] Backend targeted: **30/30 test pass** cho entity, repository MySQL thật,
  service approval/renewal và controller.
- [x] Backend full regression: **347/347 test pass**, Flyway validate 10
  migration, schema version 10.
- [x] Frontend targeted/full: **139/139 test pass** trên 31 test files; Vite
  production build pass (chỉ còn cảnh báo bundle vượt 500 kB).
- [x] Live local: backend health `UP`, frontend HTTP 200 và OpenAPI có đủ bốn
  operation Admin list/approve/cancel và Member renewal mà frontend sử dụng.
- [x] Postman đã bổ sung flow Admin xem request, approve/cancel đăng ký mới,
  Member gửi renewal, Admin approve renewal và kiểm tra lỗi/ownership cơ bản.

**Kết luận:** Ngày 18 hoàn thành đúng phạm vi Approval, Cancel và Renewal.
SubscriptionGuard và expiry reminder chưa triển khai sớm, giữ đúng kế hoạch
cho ngày sau.

## Ngày 19 — SubscriptionGuard, Expiry Reminder và PT Ownership (10/08/2026)

### Phạm vi đã hoàn thành

- [x] Thêm `SubscriptionGuard` kiểm tra động `ACTIVE`,
  `startDate <= businessDate < endDate` bằng `Clock` và timezone
  `Asia/Ho_Chi_Minh`; thiếu gói hợp lệ trả HTTP 403, `SUB-001`.
- [x] Thêm scheduler cấu hình bằng `SUBSCRIPTION_EXPIRATION_CRON`, bulk-update
  `ACTIVE -> EXPIRED` khi `endDate <= businessDate`, idempotent và không thay
  đổi `account_status`.
- [x] Flyway V11 tạo `pt_member_assignments` với FK `RESTRICT`, unique cặp,
  check hai User khác nhau và index ownership.
- [x] Admin có API tạo/ngừng/xem assignment; PT và Member bị chặn khỏi API
  Admin. Unassign chỉ đổi `is_active`, không xóa cứng.
- [x] Admin xem tất cả subscription còn 1-30 ngày; PT chỉ xem Member có
  assignment active của chính PT lấy từ principal. Response có full name/email,
  package, ngày hiệu lực, `daysRemaining` và `expiryLevel`.
- [x] Frontend có route Admin expiry và PT read-only, role redirect riêng,
  loading/error/empty/data state; Member có nhắc hạn tại mốc 30/5/1 ngày.
- [x] API client frontend dùng đúng `/admin/subscriptions/expiring` và
  `/pt/subscriptions/expiring`, bearer token từ `httpClient` và contract
  `ApiResponse` thống nhất với backend.

### Kiểm thử Ngày 19

- [x] Backend targeted: **22/22 test pass**, Flyway validate 11 migration và
  query MySQL thật xác nhận mốc 1/30 được lấy, mốc 0/31 bị loại, PT không thấy
  Member ngoài assignment.
- [x] Frontend targeted: **57/57 test pass** trên 13 test files.
- [x] Vite production build pass; cảnh báo chunk trên 500 kB được giữ cho đợt
  hardening, không làm sai hành vi nghiệp vụ.
- [x] OpenAPI source, API Draft và Postman được đồng bộ cho assignment, Admin/PT
  expiry, `withinDays=30`, `SUB-001` và các ca 401/403.

**Kết luận:** Source Ngày 19 hoàn thành và backend/frontend dùng cùng contract.
Full regression M1-M3 và full manual QA được giữ đúng lịch Ngày 20; chưa deploy.
## Ngày 20 — Full Local QA và đóng gate M3 (11/08/2026)

- [x] Chuẩn bị QA local: MySQL, `.env` ngoài Git, tài khoản QA riêng và dữ liệu
  kiểm thử không dùng credential thật.
- [x] Backend full regression: **382/382 test pass**, không có failure, error
  hoặc skipped bất thường; Flyway validate **13 migration**, schema version 13,
  Hibernate khởi động thành công trên MySQL 8.0.44.
- [x] Frontend full regression: **165/165 test pass** trên 37 test files;
  Vite production build pass.
- [x] Localhost manual QA đã được xác nhận cho Landing/Auth/Profile,
  Membership/Subscription/Renewal/Cancel, SubscriptionGuard, expiry reminder,
  Admin/PT ownership và các trạng thái loading/error/empty/success.
- [x] Swagger/OpenAPI và Postman đã được kiểm tra theo các flow Auth, Package,
  Subscription, Renewal, Cancellation, Expiry và PT ownership; collection hiện
  có **55 request**, OpenAPI source có **29 operation**.
- [x] Không còn lỗi P0/P1 được ghi nhận trong phạm vi M3 và backlog cancellation.
- [x] Cập nhật README, API contract, Postman và báo cáo; không tạo minh chứng giả.
- [ ] Deploy Gate 1 chưa thực hiện; giữ đúng phạm vi Ngày 21.

**Kết luận:** Ngày 20 đạt quality gate local. M3 và backlog hardening sau M3 đã
được kiểm thử trên local; bước kế tiếp là Deploy Gate 1 Ngày 21, không mở thêm
feature trước khi deploy và smoke test hoàn tất.

## Ngày 21 — Deploy Gate 1 (13/08/2026)

- [x] Chuẩn bị cấu hình Render/Vercel/Aiven và push branch
  `chore/day-21-deploy-gate-1`.
- [x] Chạy lại local gate: Backend **382/382**, Frontend **165/165**, Vite build
  pass; minh chứng localhost do chủ dự án tự quản lý ngoài repository.
- [x] Frontend root trên Vercel trả HTTP 200; Backend Render health, package API
  và OpenAPI trả HTTP 200.
- [x] CORS cho đúng origin Vercel trả allow-origin chính xác; origin ngoài
  allowlist bị từ chối HTTP 403.
- [x] Defect `VERCEL-SPA-404` đã được xử lý sau khi Vercel redeploy revision có
  `frontend/vercel.json`; direct navigation `/member/profile` trả ứng dụng React,
  chuyển khách chưa xác thực về `/login` và không có console error.
- [x] Deploy Gate 1 đủ điều kiện merge `main` và tạo tag `deploy-m1-m3`.
- [x] Docker image build thành công bằng Java 21, chạy user `smartgym` không đặc
  quyền; env example và hướng dẫn Aiven/Render/Vercel đã được đồng bộ.
- [ ] Full Internet flow cần tài khoản Member/Admin/PT được chủ dự án hoãn sang
  đợt sau; không ghi nhận giả là đã pass và không chặn gate hạ tầng Ngày 21 theo
  phạm vi điều chỉnh ngày 13/08/2026.

**Trạng thái:** Deploy Gate 1 pass. Evidence ảnh Ngày 20 chỉ dùng localhost theo
phạm vi nghiệm thu; kết quả deploy được ghi bằng URL và smoke-test log, không dùng
ảnh deploy thay evidence local.

## Cập nhật backlog sau M3 - 11/08/2026

- [x] API/package chuyển sang `durationMonths` 1-36, phép cộng theo tháng lịch.
- [x] Flyway V12-V13 bổ sung snapshot tháng và cancellation audit.
- [x] Member hủy đăng ký/renewal `PENDING`; Admin xem/hủy `ACTIVE` và hủy renewal.
- [x] Frontend Việt hóa Admin Packages, thêm confirm/loading/error/cache refresh.
- [x] Backend **382/382**, Frontend **165/165**, production build pass.
- [x] Bổ sung integration test MySQL cho hủy đồng thời, rollback hủy thất bại
  và xác nhận record CANCELLED không chặn yêu cầu PENDING mới.
- [x] Người dùng chạy nghiệm thu thủ công Postman và localhost theo kịch bản QA
  do chủ dự án tự quản lý ngoài repository.
- [x] Postman thêm folder `Post-M3 - Months and Cancellation`.

## Kế hoạch Notification Center sau M3 (12/08/2026)

- [x] Đã rà soát scope, dependency, business rules, database mục tiêu, API,
  kiến trúc event, UI dùng chung, test plan và lịch M6/M7.
- [x] Chọn Ngày 34 cho persistence/REST/bell nền và Ngày 37 cho producer
  Membership/PT/expiry cùng Docker hardening; ngày 35/39 vẫn là QA.
- [x] Chốt database + REST polling 45 giây; real-time transport, broker,
  push/email/SMS và microservice riêng nằm ngoài MVP.
- [ ] Chưa viết source Backend/Frontend, chưa tạo Flyway migration, chưa chạy
  test Notification và chưa xác nhận chức năng hoạt động.

## Ngày 22 — Exercise Persistence và API (13-15/08/2026)

### Phạm vi đã hoàn thành

- [x] Thêm `Exercise` và bốn `@ElementCollection` metadata, Enum
  `MovementPattern`, `BodyRegion`, `DifficultyLevel`; tái sử dụng `MuscleGroup`,
  `Equipment`, `ContraindicationTag` đã chốt.
- [x] Flyway V14 seed 36 bài tập; V15 hiệu chỉnh nhóm cơ phụ Burpee mà không sửa
  checksum migration đã áp dụng. Bodyweight dùng danh sách thiết bị rỗng.
- [x] Public `GET /api/v1/exercises` và `/{id}` có search/filter/page/size/sort,
  chỉ trả active; Admin có list cả active/inactive và create/update/deactivate.
- [x] Normalize tên, unique `uk_exercises_normalized_name`, ánh xạ race unique về
  `EXR-002`; không tìm thấy trả `EXR-001`, validation trả `VAL-001`.
- [x] Security dùng JWT/RBAC hiện hành, `AccountStatusGuard`; Guest nhận
  `ACC-005`, Member/PT bị chặn khỏi Admin API bằng `AUTH-002`.
- [x] Frontend Member/PT Exercise Library và Admin Exercise CRUD đã kết nối đúng
  endpoint; Admin hiển thị trạng thái và không cho deactivate inactive lần hai.
- [x] OpenAPI, API Draft, ER mapping, README, báo cáo và Postman đã đồng bộ với
  source. Collection có 66 request, folder Ngày 22 có 11 request.

### Kiểm thử Ngày 22

- [x] Backend targeted **25/25 test pass**: Entity, repository MySQL, seed,
  search/filter kết hợp không trùng, active/admin query, Service, soft inactive,
  duplicate race, Guard và controller với Security filter thật.
- [x] Frontend targeted **15/15 test pass** cho API/library/admin; trạng thái
  inactive và chặn thao tác lặp đã có component test.
- [x] Flyway validate **15 migration**, schema version 15; Hibernate khởi tạo
  thành công trên MySQL 8.0.44.
- [x] Full regression đạt **408/408 Backend test**, **180/180 Frontend test** trên
  41 test files; Vite production build pass. Cảnh báo chunk 550 kB không làm fail build.

**Kết luận:** Source và contract Ngày 22 đã hoàn thành. Full local QA M4 vẫn giữ
đúng lịch Ngày 26; Ngày 23 tiếp tục Workout Plan persistence và current endpoint.

## Ngày 23 — Workout Plan Persistence và Current Plan (15/08/2026)

### Phạm vi đã hoàn thành

- [x] Ánh xạ `WorkoutPlan`, `WorkoutDay`, `WorkoutPlanExercise` đúng V5; thêm
  `WorkoutPlanStatus`, `WorkoutPlanSource`, `@Version`, generated key read-only
  và các boundary sets/reps/RPE/rest.
- [x] Không sửa V5 và không tạo migration; Flyway vẫn validate 15 migration.
- [x] Repository current plan lọc `memberId + ACTIVE`, fetch toàn bộ nested graph
  trong một SQL, sắp xếp Day/Exercise và vẫn đọc Exercise inactive lịch sử.
- [x] Thêm `GET /api/v1/member/workout-plans/current`, lấy ownership từ principal,
  gọi `AccountStatusGuard`, không yêu cầu Subscription và trả `WRK-001` đúng
  response contract khi chưa có plan.
- [x] Frontend `/member/workout` đã kết nối API, có loading/error/empty/current
  state, link Exercise Library và không có nút Activate trước Ngày 24.
- [x] OpenAPI, API Draft, ER mapping, README, báo cáo và Postman được đồng bộ;
  folder Ngày 23 có 6 request đúng/sai.

### Kiểm thử Ngày 23

- [x] Backend Workout Plan **22/22 test pass**; repository integration chạy trên
  MySQL thật và xác nhận nested graph dùng một prepared statement.
- [x] Backend full regression **430/430 test pass**; Flyway/Hibernate khởi động
  và schema validation thành công trên schema version 15.
- [x] Frontend feature **10/10 test pass**; full regression **190/190** trên 44
  test files; Vite production build pass. Cảnh báo chunk trên 500 kB không làm
  thất bại build và được giữ cho đợt tối ưu bundle.

**Kết luận:** Ngày 23 hoàn thành persistence và current read flow. Activation,
archive plan cũ, AI recommendation, fallback và Workout Log vẫn thuộc các ngày
tiếp theo; chưa tạo tag M4 trước quality gate Ngày 26.

## Ngày 24 — Workout Plan Activation (16/08/2026)

### Phạm vi đã hoàn thành

- [x] Thêm `PATCH /api/v1/member/workout-plans/{id}/activate`, lấy ownership từ
  JWT principal và không nhận `memberId` từ client.
- [x] Chỉ kích hoạt plan `DRAFT` có ít nhất một ngày tập và mỗi ngày có ít nhất
  một bài; sai ownership trả `WRK-001`, sai trạng thái/cấu trúc trả `VAL-001`.
- [x] `SubscriptionGuard` kiểm tra động `ACTIVE`,
  `startDate <= businessDate < endDate`; gói hết hạn/chưa bắt đầu trả `SUB-001`.
- [x] Archive plan `ACTIVE` cũ, flush generated `active_member_key`, activate
  plan mới và ghi `activatedAt` UTC trong cùng một transaction.
- [x] Pessimistic lock toàn bộ plan của Member kết hợp `@Version` và aggregate
  snapshot; hai request đồng thời chỉ một request thành công, request còn lại
  nhận `CON-001` và không thể tồn tại hai plan `ACTIVE`.
- [x] Frontend đã nối endpoint activation, có preview/status, dialog xác nhận,
  cảnh báo archive, pending/disabled state, chống double-submit, refresh current
  plan và thông báo riêng cho `SUB-001`, `CON-001`, `VAL-001`.
- [x] OpenAPI/API Draft và Postman folder Ngày 24 được đồng bộ. Preview `DRAFT`
  nhận qua navigation state từ Recommendation Ngày 25; Ngày 24 không tạo API AI
  hoặc API preview giả ngoài kế hoạch.

### Kiểm thử Ngày 24

- [x] Backend full regression **455/455**, không failure/error/skipped; Flyway
  validate 15 migration và schema giữ nguyên version 15.
- [x] Bổ sung test-scope config import optional `.env`; lệnh chuẩn
  `mvnw.cmd clean test` tự nhận DB/JWT local, không còn truyền nguyên chuỗi
  `${DB_USER}` vào datasource và không thêm credential fallback production.
- [x] Integration MySQL xác nhận archive/activate, subscription hết hạn/chưa bắt
  đầu, ownership, rollback thật và concurrency một winner/một `CON-001`.
- [x] Frontend targeted **18/18**, full regression **200/200** trên 45 test files;
  Vite production build pass.
- [x] UI route protection trên localhost vẫn chuyển khách chưa xác thực từ
  `/member/workout` về Login; luồng có dữ liệu DRAFT được bao phủ bằng component
  test vì Recommendation API thuộc Ngày 25.

**Kết luận:** Code và contract Backend/Frontend Ngày 24 đã đồng bộ. Full manual
QA M4, evidence và tag vẫn giữ đúng Ngày 26; không deploy Internet trong Ngày 24.

## Ngày 25 — Rule-based Fallback và Preview M4 (16/08/2026)

### Phạm vi đã hoàn thành

- [x] `ExerciseWhitelistService` chỉ đọc Exercise active, đủ toàn bộ thiết bị
  Member có thể dùng và không giao với injury constraints; thứ tự ưu tiên nhóm
  cơ mục tiêu rồi ID ổn định.
- [x] Repository dùng EntityGraph nạp equipment/contraindication metadata trong
  transaction read-only; integration test MySQL xác nhận inactive bị loại và
  collection an toàn đã được khởi tạo.
- [x] `RuleBasedWorkoutPlanGenerator` tạo đúng `workoutDaysPerWeek`, không lặp
  Exercise trong cùng ngày, giới hạn số bài theo thời lượng buổi và chỉ trả
  `DRAFT` nguồn `FALLBACK_TEMPLATE`.
- [x] `WorkoutPlanDraftValidator` hậu kiểm số ngày, thứ tự liên tiếp, whitelist,
  duplicate và planned sets 1-5, reps 1-30, RPE 6-9, rest 30-300 giây.
- [x] Whitelist rỗng trả fallback không khả dụng bằng `Optional.empty()`; không
  có repository lưu plan trong generator nên không thể phát sinh dữ liệu dở dang.
- [x] Frontend có preview desktop/laptop cho nguồn fallback, ngày/bài tập,
  sets/reps/rest/thiết bị và tái sử dụng dialog activation Ngày 24.
- [x] Fixture fallback chỉ được import trong test. Runtime production nhận draft
  qua navigation state; không mở Recommendation API hoặc API giả trước M5.

### Kiểm thử Ngày 25

- [x] Backend repository/fallback targeted **17/17**, activation + fallback
  targeted **26/26**, full regression **467/467**; Flyway giữ 15 migration.
- [x] Frontend workout targeted **24/24**, full regression **204/204** trên 46
  test files và Vite production build pass.
- [x] Không thêm Postman request vì chưa có public fallback endpoint.

**Kết luận:** Source Backend/Frontend Ngày 25 đã hoàn thành đúng phạm vi M4.
Ngày 27 đã hoàn thiện source Recommendation M5: pre-check ownership/status/
subscription/profile, AI port và provider adapter cấu hình bằng environment,
schema/prompt sanitizer, fallback workout/nutrition, transaction persist DRAFT,
latest endpoint và frontend generate/preview/activate flow. Automated regression
đã pass; manual evidence, provider-mock E2E và tag được dời sang quality gate
chung M4+M5+M6 tại Ngày 41 sau M7.

### Trạng thái thực hiện Ngày 27 - 18/08/2026

- [x] Backend có `POST /api/v1/member/recommendations` và
  `GET /api/v1/member/recommendations/latest`; Member ID lấy từ JWT principal.
- [x] Pre-check gọi `AccountStatusGuard`, `SubscriptionGuard`, kiểm tra profile,
  tính targets tại Backend và tạo exercise whitelist.
- [x] AI client không hard-code provider/secret; timeout/retry được giới hạn,
  schema output được gửi từ resource và response được hậu kiểm bằng whitelist,
  planned-value ranges, meal count, dietary restrictions và excluded foods.
- [x] AI success lưu `AI_GENERATED`; timeout/429/5xx/invalid response dùng
  `FALLBACK_TEMPLATE`; fallback không an toàn trả `AI-001` và không persist.
- [x] Workout Plan DRAFT, AiRecommendation và meal suggestions được persist
  trong một transaction; latest query có EntityGraph owner-scoped.
- [x] Frontend gọi đúng hai endpoint, có loading tối đa 30 giây, chống double
  submit, warning AI/fallback, calculated targets, disclaimer và chuyển DRAFT
  sang màn hình kích hoạt giáo án.
- [x] Frontend regression **218/218** và Vite production build pass.
- [x] Backend full regression **485/485** pass, gồm Recommendation controller,
  service, AI resilience, Flyway 15 migration và các integration test M1-M5.
  Test-only Hikari pool được giới hạn ở 2 connection để suite local không vượt
  giới hạn MySQL; không thay đổi cấu hình runtime/production.

**Kết luận Ngày 27:** Source Recommendation Backend/Frontend và contract runtime
đã đồng bộ; quality gate source và full regression local đạt. Evidence manual,
provider-mock E2E và tag M5 được dời sang quality gate chung M4+M5+M6 tại Ngày 41 sau M7.

### Trạng thái thực hiện Ngày 28 - 19/08/2026

- [x] Backend bổ sung sanitizer cho text/collection, prompt builder dạng JSON có
  whitelist, equipment, injury constraints, mobility notes, dietary restrictions
  và không đưa secret hoặc calculated targets vào prompt AI.
- [x] Provider adapter gửi JSON Schema từ resource, strict-deserialize response,
  timeout tổng tối đa 25 giây, tối đa một lần retry cho timeout/429/5xx và
  Circuit Breaker/TimeLimiter của Resilience4j; `AI_MAX_ATTEMPTS` được giới hạn
  tối đa 2 qua environment.
- [x] Frontend Recommendation giữ request timeout 30 giây, hiển thị countdown,
  chống double submit, giữ đúng Authorization interceptor và dùng cùng contract
  generate/latest với Backend.
- [x] Backend full regression **494/494**, frontend full regression **219/219**;
  Vite production build pass và targeted prompt/schema/transport/resilience tests
  pass. Không có thay đổi migration hay thay đổi mã lỗi nghiệp vụ.

**Kết luận Ngày 28:** Backend và Frontend đã kết nối đúng contract Recommendation
M5 và hoàn thành phạm vi Prompt/Resilience của ngày. Provider-mock E2E, manual
localhost, evidence và tag được dời sang quality gate chung M4+M5+M6 tại Ngày 41 sau M7.

### Trạng thái thực hiện Ngày 29 - 20/08/2026

- [x] Backend dùng validator chung cho AI response và fallback workout/nutrition;
  kiểm tra exercise whitelist, duplicate trong ngày, thứ tự workout day, planned
  sets/reps/RPE/rest, số bữa, dietary preference, food allergies và excluded foods.
- [x] Response AI sai nghiệp vụ được tái sinh tối đa một lần. Nếu lần thứ hai vẫn
  không hợp lệ, hệ thống dùng fallback và trả `recommendationSource =
  FALLBACK_TEMPLATE` cùng `warningCode = AI_RESPONSE_INVALID`.
- [x] Timeout, HTTP 429, HTTP 5xx và response transport không hợp lệ được ánh xạ
  đúng warning. Nếu fallback workout hoặc nutrition không an toàn, hệ thống trả
  `AI-001`/HTTP 502 với `recommendationPersisted = false` và không lưu dữ liệu dở dang.
- [x] Persistence dùng transaction và flush rõ ràng cho Workout Plan DRAFT,
  AiRecommendation và nutrition meal suggestions; lỗi constraint được kiểm tra
  bằng test riêng.
- [x] Frontend hiển thị rõ nguồn `AI_GENERATED` hoặc `FALLBACK_TEMPLATE`, cảnh báo
  `AI_TIMEOUT`/`AI_RESPONSE_INVALID`, preview workout theo ngày, preview nutrition
  theo bữa và không mở luồng kích hoạt khi generate thất bại `AI-001`.
- [x] Backend targeted Ngày 29 đạt **25/25**, Frontend Recommendation/Workout đạt
  **44/44**, Backend full regression đạt **514/514**, Frontend full regression đạt
  **225/225**; Vite production build pass và Flyway validate 15 migration.

**Kết luận Ngày 29:** Validator, fallback và contract Frontend/Backend đã đạt quality
gate coding. Manual localhost, provider-mock E2E, Postman/evidence và tag M4/M5
được dời sang quality gate chung M4+M5+M6 tại Ngày 41 sau M7 theo kế hoạch mới.

### Trạng thái thực hiện Ngày 30 - 21/08/2026

- [x] Backend hoàn thiện transaction persist đầy đủ Workout Plan `DRAFT`,
  `AiRecommendation` và `NutritionMealSuggestion`; endpoint latest vẫn owner-scoped
  và OpenAPI/API Draft khớp với runtime.
- [x] Integration test MySQL ép lỗi sau khi Workout Plan đã `flush` nhưng trước khi
  lưu Recommendation. Kiểm tra bằng `JdbcTemplate` xác nhận rollback toàn bộ graph,
  không còn dòng trong `workout_plans`, `workout_days`, `workout_plan_exercises`,
  `ai_recommendations` và `nutrition_meal_suggestions`.
- [x] Integration test bao phủ AI success, timeout fallback, fallback không an toàn
  trả `AI-001` và generate lại không ghi đè recommendation cũ.
- [x] Frontend hoàn thiện generate/latest, preview targets, warning và chuyển sang
  Activate; khi generate mới thất bại thì ẩn preview cũ và khóa thao tác Activate.
- [x] Backend targeted Ngày 30 đạt **22/22**, trong đó Recommendation integration
  đạt **5/5**; full Backend đạt **518/518**, full Frontend đạt **226/226** và Vite
  production build pass. Flyway validate **15 migration**.

**Kết luận Ngày 30:** Persist và frontend integration của M5 đã đạt quality gate
coding, gồm rollback database thực tế sau lỗi flush. Manual localhost,
provider-mock E2E, Postman/evidence và tag M4/M5 được dời sang quality gate chung
M4+M5+M6 tại Ngày 41 sau M7.

### Trạng thái thực hiện Ngày 32 - 23/08/2026

- [x] Backend hiện thực Workout Log trên schema Flyway V5 có sẵn, không tạo migration
  hoặc bảng trùng; mapping gồm `WorkoutSession` theo `(member_id, session_date)` và
  `WorkoutLog` theo khóa nghiệp vụ `(member_id, log_date, exercise_id)`.
- [x] `POST /api/v1/member/workout-logs` lấy Member ID từ principal, yêu cầu
  AccountStatusGuard và SubscriptionGuard, chỉ nhận detail thuộc plan `ACTIVE` của
  Member, kiểm tra `exerciseId`, ngày nghiệp vụ Asia/Ho_Chi_Minh và giới hạn BR-09B.
  Log mới trả HTTP 201; log trùng cùng member/ngày/bài tập cập nhật tại chỗ và trả
  HTTP 200. Unique constraint và xử lý `CON-001` bảo vệ cạnh tranh ghi đồng thời.
- [x] `GET /api/v1/member/workout-logs` hỗ trợ phân trang và lọc khoảng ngày; lịch sử
  không yêu cầu subscription còn hiệu lực. `GET /api/v1/member/workout-logs/exercises/{exerciseId}`
  giữ tên exercise trong lịch sử kể cả khi exercise đã inactive.
- [x] OpenAPI đã công khai response schema cho ba endpoint; repository truy vấn
  owner-scoped, không nhận member ID từ client và không tạo N+1 trong các luồng đọc.
- [x] Backend targeted Workout Log đạt **29/29**: service/controller, plan
  contract và integration MySQL. Full Backend regression đạt **534/534**, Flyway validate
  **15 migration** và Hibernate khởi động thành công.
- [x] Current Workout Plan trả `workoutPlanDetailId` cho từng exercise; frontend
  dùng trường này để gửi log đúng detail thuộc giáo án ACTIVE, không nhận ID tùy ý
  từ người dùng.
- [x] Frontend có route `/member/workout-log`, form ghi kết quả, lọc ngày,
  lịch sử phân trang và loading/error/empty state; full regression đạt **234/234**
  test trên 53 test files và Vite production build thành công.

**Kết luận Ngày 32:** Source backend/frontend, contract current-plan/workout-log
và Postman folder Ngày 32 đã đồng bộ trong phạm vi coding. Manual localhost,
evidence và quality gate M4+M5+M6 được gộp tại Ngày 41 sau M7; Ngày 32 chỉ ghi nhận
coding và automated verification, chưa tuyên bố pass quality gate.

### Bổ sung Gemini provider Recommendation M5 - 24/08/2026

- [x] Tích hợp Gemini REST vào `AiRecommendationTransport`; không thay đổi
  endpoint, DTO, error code hoặc business rules M5.
- [x] Cấu hình `GEMINI_API_KEY`, `GEMINI_BASE_URL`, `GEMINI_MODEL` qua biến môi
  trường; fallback vẫn là mặc định khi provider tắt hoặc cấu hình thiếu.
- [x] Gửi structured JSON request, đọc `candidates[].content.parts[].text`,
  strict-schema validate và chấp nhận JSON code fence từ provider.
- [x] Giữ retry/timeout/circuit breaker, fallback và transaction rollback hiện
  hữu; không mở rộng sang Notification, scheduler, Docker hoặc M7.

OpenAPI và Postman không phát sinh operation mới vì Gemini là provider nội bộ;
luồng kiểm thử vẫn dùng `POST /member/recommendations` và `GET /member/recommendations/latest`.

### Hoàn thiện chấp nhận giáo án từ Recommendation M5 - 24/08/2026

- [x] Recommendation Preview/Fallback hiển thị cảnh báo liên hệ PT và giữ nguyên
  các cảnh báo an toàn hiện có.
- [x] Thêm nút **Chấp nhận giáo án** chỉ cho plan `DRAFT`; frontend tái sử dụng
  `PATCH /api/v1/member/workout-plans/{id}/activate`, lấy owner từ JWT principal
  ở backend, không nhận `memberId`, không tạo bản sao hoặc bản ghi schedule mới.
- [x] Sau activation thành công, UI thông báo `Đã chấp nhận giáo án thành công`,
  chuyển tới `/member/workout` và tải lại đầy đủ Workout Day/Workout Plan Exercise.
  Lỗi Subscription, ownership, trạng thái plan, quyền và account status được giữ
  theo error contract hiện hành; nút bị khóa trong lúc request và cho phép retry
  khi thất bại.

## Ngày 33 — Progress Analytics API (24/08/2026)

- [x] Thêm `GET /api/v1/member/body-progress/analytics` với bộ lọc tùy chọn
  `startDate`/`endDate`, lấy Member ID từ JWT principal và chặn khoảng ngày đảo.
- [x] Trả `timeseries` cân nặng, `workoutFrequencyByWeek` theo tuần ISO và
  `weightProgressByExercise` với max weight theo exercise/ngày.
- [x] Tần suất chỉ đếm `logDate` phân biệt, dữ liệu owner-scoped, hỗ trợ empty
  result và dùng truy vấn log theo khoảng ngày, không tạo N+1 query.
- [x] OpenAPI công bố response/error contract; Body Progress và Workout Log
  repository hỗ trợ lọc khoảng ngày.
- [x] Targeted Backend đạt **13/13 test pass**, gồm service grouping/date range,
  controller/security/OpenAPI và integration MySQL với dữ liệu Workout Log thật.

**Kết luận Ngày 33:** Backend Progress Analytics đã hoàn thành đúng phạm vi
source và targeted verification. Frontend charts, Postman và dashboard integration
tiếp tục theo Ngày 34; chưa commit trong lượt này.

## Ngày 34 — Dashboard và tích hợp M6 (25/08/2026)

- [x] Thêm `GET /api/v1/admin/statistics/summary` cho Dashboard Admin.
- [x] Thực hiện trực tiếp các aggregate query trên DB: tổng Member, subscription
  ACTIVE theo ngày nghiệp vụ Việt Nam, tổng bài tập gốc và tổng giá trị subscription
  đã xác nhận (`ACTIVE`/`EXPIRED`); không tải danh sách entity để đếm.
- [x] Kiểm tra Admin hiện hành bằng principal và `AccountStatusGuard`; response dùng
  DTO/envelope chuẩn, có `generatedAt` theo UTC.
- [x] Cập nhật OpenAPI và Postman folder `Day 34 - Admin Dashboard Statistics`.
- [x] Targeted Backend đạt **5/5 test pass**, gồm aggregate service, controller,
  role check, response contract và missing-token `ACC-005`.

**Trạng thái Ngày 34:** Backend dashboard statistics và contract integration đã hoàn
thành. Frontend Admin Dashboard, route theo role, notification bell/dropdown/page
và full journey đã được nối với API tương ứng; chưa commit trong lượt này.

### Notification Center foundation

- [x] Tại thời điểm Ngày 34, thêm migration V16 và entity `Notification` với
  recipient, type, message, target URL, `readAt` và deduplication key; producer
  khi đó chưa tích hợp và đã được hoàn thiện trong M7.
- [x] Thêm list phân trang, lọc `unreadOnly`, unread count, mark-read và read-all
  theo principal; Account Status Guard được gọi trước repository, sai owner trả
  `NOT-001`.
- [x] Cập nhật OpenAPI và Postman folder `Day 34 - Notification Center Foundation`.
- [x] Targeted notification backend đạt **6/6 test pass**, Flyway validate và
  migration V16 trên MySQL local thành công.

Frontend bell/dropdown/page và polling đã được nối trong cùng phạm vi Ngày 34;
producer Membership/Renewal/PT assignment và expiry scheduler được để sang M7
theo kế hoạch tại thời điểm Ngày 34.

## Ngày 35 — Hoàn thành source và tích hợp M6 (26/08/2026)

- [x] Rà soát backend Workout Log, Progress Analytics, Admin Statistics và
  Notification foundation theo ownership từ principal, `AccountStatusGuard`, RBAC
  và response/error contract đã chốt.
- [x] Xác nhận Workout Log dùng transaction, unique constraint theo Member/ngày/bài
  tập, xử lý cạnh tranh khi ghi cùng ngày; history và analytics đều truy vấn theo
  owner, có phân trang/khoảng ngày và không tải Entity để đếm aggregate.
- [x] Xác nhận Progress Analytics nhóm tần suất theo tuần ISO, không đếm trùng ngày,
  lọc khoảng ngày và không phát sinh N+1 cho Exercise.
- [x] Xác nhận Admin Statistics dùng aggregate query trực tiếp và Notification dùng
  recipient-scoped query, `NOT-001`, idempotent mark-read/read-all và clock dùng để
  tạo thời điểm đọc.
- [x] Flyway V1-V16, OpenAPI/Postman contract và cấu hình RBAC đã được rà lại ở
  mức source; không sửa migration cũ, không thêm producer Notification trong Ngày 35.
- [x] Sửa lệch contract frontend Workout Log: giữ đúng lỗi `EXR-001` khi xem lịch
  sử bài tập không tồn tại; bổ sung test hồi quy cho API client.
- [x] Ghi nhận lịch sử tại thời điểm Ngày 35: targeted/full Backend test chưa thể
  chạy vì Maven không tải được Spring Boot parent POM từ Maven Central
  (`Permission denied`). Blocker môi trường này đã được gỡ ở Ngày 38; full Backend
  sau đó đạt 565/565 và Flyway validate 17 migration.

**Trạng thái Ngày 35:** Source backend M6 đã được rà soát và không phát hiện lỗi
P0/P1 mới qua static review. M7 được phép bắt đầu từ Ngày 36 sau targeted test;
Full Local QA M4-M6, evidence localhost và Deploy Gate 2 chuyển sang Ngày 41 sau
M7. Producer/scheduler Notification thực hiện trong M7.

## Điều chỉnh lịch sau Ngày 35

- [x] M6 source và targeted test là điều kiện để bắt đầu M7, không chờ Full Local QA.
- [x] M7 thực hiện liên tục từ Ngày 36 - 27/08 đến Ngày 40 - 31/08.
- [x] Full Local QA M4+M5+M6 và Deploy Gate 2 chuyển sang Ngày 41 - 01/09.
- [x] Không tạo tag M4/M5/M6 hoặc deploy M4-M6 trước khi Quality Gate Ngày 41 pass.

## Ngày 36 - Backend Member thành PT và JWT role version

- [x] Thêm `PATCH /api/v1/admin/users/{id}/role`; request chỉ cho
  `targetRole=ROLE_PT`, actor lấy từ principal.
- [x] Service khóa target, chỉ nhận Member ACTIVE, không đổi Admin/PT,
  LOCKED/DISABLED, không tự đổi role và không tạo User/assignment.
- [x] Migration V17 thêm `users.role_version` và `role_transition_audits`; không
  sửa migration cũ. Audit lưu success/failure, không lưu dữ liệu nhạy cảm.
- [x] JWT mới mang `roleVersion`; filter so với principal DB để vô hiệu JWT cũ
  ngay sau khi role transition thành công.
- [x] Backend Dockerfile hiện hữu đáp ứng multi-stage, Maven wrapper, non-root
  runtime và không chứa secret.
- [x] Targeted Backend M7 đã chạy lại thành công trong Ngày 38; Flyway validate
  17 migration và schema MySQL local ở V17. `docker-compose.yml` đã được tạo,
  build/smoke container đã pass trên stack audit riêng.

**Trạng thái:** Source và targeted test backend Ngày 36 đã hoàn thành; Docker
smoke đã pass. Full QA M4-M6 vẫn để Ngày 41 theo kế hoạch.

## Ngày 38 - Hoàn thiện source M7 tăng tốc

- [x] Hoàn thiện producer Notification cho subscription request/approval/cancel,
  renewal request/approval/cancel và PT assignment/unassignment bằng application
  event với listener `AFTER_COMMIT` chạy transaction riêng.
- [x] Scheduler phát đúng mốc 30/5/1 ngày và expired cho Admin, Member, PT có
  assignment active; deduplication key gồm subscription/type/mốc/recipient.
- [x] Message được chuẩn hóa plain text, target URL nằm trong allowlist và khớp
  route frontend hiện có; lỗi listener được log an toàn, không rollback nghiệp vụ.
- [x] Targeted Backend M7 đạt **70/70**, Flyway validate **17 migration** và schema
  MySQL local ở V17. Frontend Admin + Notification đạt **68/68**, Vite build pass.
- [x] Docker Compose config và Postman JSON hợp lệ; Docker build/up/smoke và full
  Backend regression được kiểm tra riêng.
- [x] Full Backend regression đạt **565/565**; full Frontend đạt **272/272** và
  production build pass. Integration Member -> PT đạt **6/6** trên MySQL.
- [x] Docker build/up/smoke pass: MySQL và Backend healthy, Flyway áp dụng V1-V17
  trên schema sạch; frontend root cùng `/admin/users`, `/member/progress`,
  `/member/workout-log` đều trả 200 qua Nginx SPA fallback. Stack đã được hạ sạch.

## Audit tổng thể M1-M7 sau Ngày 38

- [x] Bổ sung frontend `/admin/pt-assignments` dùng API thật để list, tạo và ngừng
  assignment; Notification target của Admin có route đích hợp lệ.
- [x] Bổ sung Postman Admin Package CRUD; collection hiện có **119 request** và
  metadata phản ánh phạm vi M1-M7.
- [x] Đồng bộ Flyway, schema draft, ERD và tài liệu thành 29 bảng, 17 migration,
  19 Entity nghiệp vụ và 51 operation Controller.
- [x] Full Backend **565/565**, full Frontend **272/272**, Vite build và Docker
  build/up/health/deep-link smoke pass. `git diff --check` pass.
- [x] Nâng React Router lên 7.18.3; production `npm audit` còn 0 vulnerability và
  Notification navigation chặn URL ngoài, protocol-relative cùng backslash.
- [x] Checklist chuẩn bị tài khoản/dữ liệu M7 được chủ dự án tự quản lý local;
  không đưa credential hoặc token thật vào repository.

## Hardening giao diện và nghiệp vụ trước Full Local QA

- [x] Sửa direct route `/admin/dashboard` và giữ Exercise Library trong layout Member/PT/Admin.
- [x] Giữ trang Notification trong layout theo role tại `/member/notifications`,
  `/pt/notifications`, `/admin/notifications`; route cũ `/notifications` redirect an toàn.
- [x] Thêm filter `exerciseId` owner-scoped cho Workout Log, kết hợp date/pagination.
- [x] Recommendation bắt buộc food có định lượng; Backend phân bổ target dinh dưỡng và hậu kiểm recovery 1..3 ngày.
- [x] Thêm flow Member archive plan DRAFT/ACTIVE bằng locking; không delete, không sửa log và không tự tạo plan mới.
- [x] Postman bổ sung request archive và update detail; collection hiện hành có 120 request.
- [x] Full Backend regression sau hardening đạt **581/581**; full Frontend đạt
  **278/278**, Vite production build và `npm audit --omit=dev` đạt. Manual localhost
  và AI provider mock được người dùng xác nhận; không tạo folder evidence mới.
- [x] Bổ sung update Workout Plan Exercise có ownership/locking/history protection;
  Backend targeted sau thay đổi đạt **120/120** và Frontend targeted đạt **63/63**.
- [x] Full Backend regression sau update detail đạt **581/581**; không phát hiện
  regression ở M1-M7.
- [x] Docker QA 01/09: `docker compose build` và `up -d` pass; MySQL/Backend healthy,
  Flyway validate V1-V17, Nginx SPA root/deep-link HTTP 200, Backend và Frontend
  chạy non-root. Stack được dừng bằng `docker compose down`.
- [~] Newman QA 01/09: Auth/RBAC đạt 21 request/22 assertion; Profile/Progress/
  Package/Subscription đạt 17 request/17 assertion trên fixture sạch. Full collection
  120 request cần fixture độc lập và được chủ dự án chấp nhận bỏ qua trong Release
  Preparation; kết quả targeted không được ghi thành full-run PASS.
