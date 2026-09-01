# Smart Gym Management

Smart Gym Management là đồ án quản lý phòng tập theo luồng Admin và Member. Hệ
thống quản lý tài khoản, hồ sơ hội viên, gói tập, bài tập, giáo án, nhật ký tập
luyện và tiến trình thể trạng; AI chỉ đóng vai trò hỗ trợ tạo đề xuất đã được
Backend kiểm duyệt.

## Trạng thái hiện tại

Dự án đã hoàn tất nghiệm thu local **Milestone M1 - Authentication, Security,
OpenAPI và React Skeleton** ngày 01/08/2026, đã gắn tag `v0.1.0-m1-auth`.
**Milestone M2 - Member Profile, Calculator và Body Progress nền** đã hoàn tất
gate local Ngày 15 (07/08/2026), gồm phần mở rộng hồ sơ và theo dõi thành phần
cơ thể. Source, contract, regression tự động và manual localhost QA đã đạt;
milestone đủ điều kiện commit, push và gắn tag `v0.2.0-m2-profile`.

Nền M1:

- Backend foundation bằng Java 21 và Spring Boot 3.4.3.
- 8 Flyway migration tạo schema MVP trên MySQL 8.
- Spring Security stateless, BCrypt strength 12 và JWT Access Token.
- RBAC nền với `ROLE_ADMIN`, `ROLE_MEMBER`, `ROLE_PT`; không có `ROLE_GUEST`.
- `AccountStatusGuard` phân biệt `ACTIVE`, `LOCKED`, `DISABLED`.
- Response lỗi Security chuẩn hóa bằng `ACC-004`, `ACC-005`, `ACC-006` và
  `AUTH-002`.
- Gate M1 có 200 Backend test và 43 Frontend test pass.
- `POST /api/v1/auth/register` đã có DTO, validation, transaction service,
  `ROLE_MEMBER`, `ACTIVE`, BCrypt, error handler và OpenAPI.
- `POST /api/v1/auth/login` dùng `AuthenticationManager`, chuẩn hóa email, giữ
  nguyên password, cấp JWT có `sub`, `roles`, `iat`, `exp` và `expiresIn` theo cấu hình.
- `GET /api/v1/users/me` lấy `AuthenticatedUserPrincipal` từ `SecurityContext` và
  dùng `AccountStatusGuard` để chặn token cũ bằng `ACC-004`/`ACC-006`.
- Admin API hỗ trợ danh sách tài khoản có search/filter/pagination và thao tác
  lock/unlock; không cho tự khóa Admin, khóa Admin khác hoặc khóa vì hết hạn gói.
- Swagger/OpenAPI khai báo `bearerAuth` dạng HTTP Bearer JWT để kiểm thử endpoint
  bảo vệ bằng nút `Authorize`; success/error response có schema cụ thể và các
  trường password được đánh dấu `writeOnly`.
- Frontend Register/Login dùng React + TypeScript, React Router, React Query, React Hook Form, Zod,
  Auth Context và Axios; JWT được lưu trong `sessionStorage`, Bearer interceptor
  tự gắn token và `/users/me` xác nhận phiên trước khi cập nhật auth state.
- Frontend có Public Only Route, Protected Route, Role Route, layout Admin/Member
  và trang quản lý tài khoản; phiên cũ được xác minh qua `/users/me`, lỗi
  `ACC-004`/`ACC-005`/`ACC-006` xóa session.
- M1 Postman có 21 request bao phủ Register, Login, `/users/me`,
  `ACC-001`, `ACC-002`, `ACC-004`, `ACC-005`, `ACC-007`, `AUTH-002` và luồng
  Admin list/search/filter/lock/unlock.
- CORS đọc danh sách origin cụ thể từ environment và từ chối wildcard.
- Surefire nạp Mockito `5.14.2` bằng Java agent cố định; `AuthenticationManager`
  dùng `DaoAuthenticationProvider` được wiring tường minh với
  `CustomUserDetailsService` và BCrypt strength 12, không dùng auto-configuration
  ngầm.
- Gate cuối M1 đã xác nhận 6 OpenAPI operation, 21 request trong Postman
  collection và 66 assertion API thật cho Register/Login/Current User/RBAC/Admin
  lock-unlock; dữ liệu test được dọn và subscription không bị thay đổi.

Source M2 hiện tại:

- `GET/PUT /api/v1/member/profile` dùng Principal ownership,
  `AccountStatusGuard`, `PROF-001`, BR-23; hỗ trợ tối đa hai mục tiêu,
  cân nặng mục tiêu, ghi chú hạn chế vận động tự nhập và các lựa chọn phổ biến
  cho dị ứng/thực phẩm loại trừ.
- `BiometricCalculationService` tính BMI, BMR, TDEE, calories và macros bằng
  `Clock`/timezone Việt Nam; calculated targets chỉ trả trong response.
- `GET/POST /api/v1/member/body-progress` lưu lịch sử cân nặng, tùy chọn khối
  lượng cơ/mỡ (kg), chặn ngày tương lai và atomic upsert theo
  `(member_id, record_date)` đúng BR-22.
- Frontend có Profile Form, calculated targets, Body Progress form/history/widget
  và luồng Profile thành công → Progress; lịch sử lấy bản ghi sớm nhất làm cân
  nặng ban đầu để hiển thị tăng/giảm theo baseline; lỗi Progress có retry độc lập.
- Regression M2 đã xác nhận 274 Backend test và 80 Frontend test pass; Vite
  production build thành công.

Source M3 đến Ngày 19:

- Guest xem Landing Page và danh mục package active; Member gửi đăng ký gói,
  xem lịch sử, gửi gia hạn và nhận trạng thái xử lý từ Backend.
- Admin quản lý package, duyệt/hủy đăng ký và xử lý gia hạn với pessimistic/
  optimistic locking, snapshot dữ liệu và error contract thống nhất.
- `SubscriptionGuard` kiểm tra động `ACTIVE`, `startDate <= businessDate < endDate`
  theo timezone Việt Nam; scheduler hằng ngày đồng bộ bản ghi quá hạn sang
  `EXPIRED` mà không khóa tài khoản.
- Flyway V11 bổ sung ownership `pt_member_assignments`; Admin quản lý assignment,
  PT chỉ đọc gói còn 1–30 ngày của đúng Member được phân công.
- Frontend có khu vực Admin, Member và PT, route protection theo role, cảnh báo
  hết hạn và đủ loading/error/empty/data state cho phạm vi Ngày 19.
- Targeted gate Ngày 19 đạt 22 Backend test và 57 Frontend test. OpenAPI hiện có
  29 operation; Postman có 55 request xuyên suốt M1–M3 và phần hardening sau M3.

Backlog sau M3 đã được hiện thực local:

- Thời hạn gói tập dùng `durationMonths` từ 1 đến 36; ngày kết thúc được tính
  bằng `plusMonths`, không nhân cố định 30 ngày. Cột ngày cũ được giữ tương thích
  dữ liệu, còn API và source hiện hành dùng tháng.
- Flyway V12-V13 bổ sung snapshot tháng, trạng thái `CANCELLED` và audit người/
  thời điểm hủy renewal; migration đã áp dụng không bị sửa checksum.
- Member có thể hủy đăng ký mới hoặc renewal còn `PENDING`; Admin có thể xem
  subscription `ACTIVE`, hủy subscription đang hoạt động và hủy renewal còn chờ.
  Mọi thao tác dùng Principal ownership, account guard, row lock và giữ snapshot.
- Trang Admin Packages đã Việt hóa; trang Member/Admin Subscription có dialog
  xác nhận, danger action, loading/disabled state và typography desktop rõ hơn.
- Regression hiện hành: **382 Backend test**, **165 Frontend test**, Flyway
  validate **13 migration**, Vite production build pass. Postman có **55 request**.
- Kịch bản thủ công Postman và UI cho backlog sau M3 nằm tại
  `docs/post-m3-manual-test-guide.md`.

Ngày 20 đã hoàn tất full local QA M1–M3 trên Backend, Frontend, Swagger,
Postman và localhost. Backend đạt 382/382 test, Frontend đạt 165/165 test,
Flyway validate 13 migration và Vite production build pass. Deploy Gate 1
được chuyển sang Ngày 21. Frontend demo hiện có tại
`https://smart-gym-management-sigma.vercel.app/` và Backend tại
`https://smart-gym-backend-m3.onrender.com`; health, package API, OpenAPI và CORS
allowlist đã pass smoke test. Direct navigation tới `/member/profile` trả ứng dụng
React và điều hướng khách chưa xác thực về `/login`, xác nhận SPA rewrite hoạt động.
Deploy Gate 1 đã pass ngày 13/08/2026.

Source M4 Ngày 22 đã bổ sung Exercise Library: Entity và bốn collection metadata,
36 bài seed, public list/detail có search/filter/page/sort, Admin list/CRUD và
soft inactive. Member/PT chỉ đọc bài active; Admin xem được cả active/inactive.
Targeted Backend đạt **25/25 test**, targeted Frontend đạt **15/15 test**;
full regression đạt **408 Backend test** và **180 Frontend test**, Vite build
thành công; Flyway validate **15 migration** và Postman có **66 request**.

Ngày 23 đã ánh xạ `WorkoutPlan`, `WorkoutDay`, `WorkoutPlanExercise` trên schema
V5 hiện hữu và triển khai `GET /api/v1/member/workout-plans/current`. API lấy
ownership từ JWT principal, tải nested schedule bằng một query, không yêu cầu
Subscription ACTIVE và trả `WRK-001` khi chưa có plan hiện hành. Frontend route
`/member/workout` đã kết nối API với loading/error/empty state. Regression hiện
hành đạt **430 Backend test** và **190 Frontend test**; Postman có **72 request**.
Ngày 24 đã triển khai activation owner-scoped cho plan `DRAFT`: kiểm tra
Subscription, archive plan `ACTIVE` cũ và activate plan mới trong một transaction,
đồng thời dùng pessimistic lock + `@Version` để trả `CON-001` khi cạnh tranh.
Frontend có preview/status/dialog, chống gửi lặp, refresh current plan và error
state đúng contract. Regression hiện hành đạt **455 Backend test** và
**200 Frontend test**; Flyway vẫn validate **15 migration**, Vite build pass và
Postman có các flow Auth, Profile, Membership, Exercise, Workout Plan và
Recommendation. Recommendation M5 đã có generate/latest, AI/fallback warning,
profile/subscription guard, preview DRAFT và nút **Chấp nhận giáo án** dùng lại
activation endpoint hiện hữu để chuyển plan sang `ACTIVE`, giữ nguyên toàn bộ
schedule/exercise rồi điều hướng Member tới `/member/workout`; provider thật vẫn
tắt mặc định.
Ngày 30 đã hoàn thiện transaction persist, latest owner-scope, rollback database
thực tế và frontend integration; regression hiện hành đạt **518 Backend test** và
**226 Frontend test**, Vite production build pass, Flyway validate **15 migration**.
Thứ tự tiếp theo được quản lý tại
[Implementation Plan](./docs/14-implementation-plan.md).

## Công nghệ

| Nhóm | Công nghệ |
| --- | --- |
| Backend | Java 21, Spring Boot 3.4.3, Maven Wrapper |
| API | Spring Web, Bean Validation, SpringDoc OpenAPI 2.8.8 |
| Security | Spring Security, BCrypt, JJWT 0.12.6 |
| Persistence | Spring Data JPA, Hibernate, MySQL 8 |
| Migration | Flyway Core và Flyway MySQL |
| Frontend | React, TypeScript, Vite, React Router, React Query, React Hook Form, Zod, Axios |
| Test | JUnit 5, Mockito, MockMvc, Vitest, Testing Library |

## Kiến trúc

Backend sử dụng **Modular Layered Monolith**. Mỗi module nghiệp vụ tuân theo
luồng `Controller -> Service/Policy -> Repository`; package `common` chỉ chứa
cross-cutting concern.

Luồng request bảo mật hiện tại:

1. `JwtAuthenticationFilter` đọc Bearer token, xác thực chữ ký/hạn dùng và nạp
   identity/roles qua `CustomUserDetailsService`.
2. Spring Security thiết lập `SecurityContext` và áp dụng RBAC.
3. `AccountStatusGuard` kiểm tra trạng thái hiện hành tại Current User, Admin,
   Member Profile và Body Progress; filter JWT không quyết định `accountStatus`.
4. Guard nghiệp vụ như `SubscriptionGuard` được bổ sung tại endpoint cần gói tập
   ACTIVE ở milestone tương ứng.

Chi tiết quyết định kỹ thuật nằm trong
[Architecture Decision](./docs/13-architecture-decision.md).

## Cấu trúc repository

```text
smart-gym-management/
|-- backend/                 # Spring Boot API, migration và test
|-- database/
|   `-- schema-draft.sql     # Bản thiết kế DDL tổng hợp để đối chiếu
|-- diagrams/
|   `-- erd-gym-management.mmd
|-- docs/                    # Đặc tả, API, dữ liệu, kiến trúc và tiến độ
|-- frontend/                # React + TypeScript cho Guest, Admin, Member và PT
|-- postman/                 # 120 request kiểm thử xuyên suốt M1-M7 và hardening
|-- .env.example             # Mẫu biến môi trường cấp repository
`-- README.md
```

Phân loại file:

- `backend/src/**`, `backend/pom.xml`, Maven Wrapper và 17 migration là thành phần
  chạy thực tế của Backend.
- `database/schema-draft.sql` là tài liệu DDL tổng hợp; Flyway migration vẫn là
  nguồn thực thi schema khi ứng dụng chạy.
- `diagrams/erd-gym-management.mmd` và `docs/01` đến `docs/14` là hồ sơ thiết kế
  và truy vết bắt buộc của đồ án.
- Hai file `.env.example` được giữ để hỗ trợ chạy từ project root hoặc thư mục
  `backend`; nội dung phải luôn đồng bộ.
- `frontend/` là workspace React + TypeScript cho Guest, Member, Admin và PT; `postman/` chứa collection
  kiểm thử API có thể chạy tuần tự trên local.
- `.env`, `backend/target/`, log và cấu hình IDE là file cục bộ hoặc sinh tự động,
  không được commit.

## Yêu cầu môi trường

- JDK 21 trở lên, compiler của dự án khóa ở Java release 21.
- MySQL 8 đang chạy và có database `smart_gym_management`.
- User MySQL có quyền tạo/đọc/cập nhật schema để Flyway hoạt động.
- `JWT_SECRET` có tối thiểu 32 byte hiệu lực.

Các biến được hỗ trợ:

| Biến | Bắt buộc | Mô tả |
| --- | --- | --- |
| `PORT` | Không | Cổng Backend; mặc định `8080`, Render tự cấp khi deploy |
| `DB_HOST` | Không | Mặc định `localhost` |
| `DB_PORT` | Không | Mặc định `3306` |
| `DB_NAME` | Không | Mặc định `smart_gym_management` |
| `DB_URL` | Không | Ghi đè toàn bộ JDBC URL nếu được cấu hình |
| `DB_USER` | Có | Tài khoản MySQL |
| `DB_PASSWORD` | Có | Mật khẩu MySQL |
| `MYSQL_ROOT_PASSWORD` | Khi dùng Compose | Mật khẩu root chỉ dùng cho MySQL container local |
| `MYSQL_HOST_PORT` | Không | Cổng MySQL publish ra host, mặc định `3307` |
| `JWT_SECRET` | Có | Khóa ký JWT, tối thiểu 32 byte |
| `JWT_ACCESS_TOKEN_EXPIRATION_MS` | Không | Mặc định `3600000` ms |
| `CORS_ALLOWED_ORIGINS` | Không | Danh sách origin cụ thể, phân tách bằng dấu phẩy; mặc định `http://localhost:5173` |
| `AI_PROVIDER_ENABLED` | Không | `false` dùng fallback nội bộ; bật `true` để gọi provider đã cấu hình |
| `AI_PROVIDER` | Không | `disabled` mặc định; đặt `gemini` để dùng Gemini REST |
| `GEMINI_API_KEY` | Khi bật Gemini | API key chỉ đặt ở process/secret manager local, tuyệt đối không commit |
| `GEMINI_BASE_URL` | Không | Mặc định `https://generativelanguage.googleapis.com/v1beta/models` |
| `GEMINI_MODEL` | Không | Mặc định `gemini-3.5-flash-lite` để đáp ứng giới hạn độ trễ của request đồng bộ; có thể thay bằng model được cấp quyền sau khi đo timeout |
| `AI_TIMEOUT_MS` | Không | Ngân sách provider, mặc định tối đa `25000` ms |
| `AI_MAX_RETRIES` | Không | Số attempt provider, backend giới hạn tối đa `2` |

File `.env` bị Git ignore. Runtime Spring Boot không tự động nạp file này; khi
chạy ứng dụng local, có thể nạp các biến vào process PowerShell từ project root:

```powershell
Get-Content -Encoding UTF8 .env | ForEach-Object {
    if ($_ -match '^\s*([^#][^=]*)=(.*)$') {
        [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2], 'Process')
    }
}
```

Không commit `.env`, JWT thật, password hoặc API key.

Recommendation M5 hỗ trợ provider `gemini` qua Gemini `generateContent` REST API.
Prompt chỉ chứa dữ liệu hồ sơ đã được sanitizer và exercise whitelist; backend vẫn
tính các chỉ số, validate schema/hậu kiểm và lưu trong cùng transaction. Khi Gemini
timeout, lỗi HTTP hoặc trả sai schema, hệ thống dùng fallback `FALLBACK_TEMPLATE`;
nếu fallback cũng thất bại thì trả `AI-001`/HTTP 502 và rollback toàn bộ graph.
Frontend không đổi API contract: vẫn hiển thị loading, nguồn AI/fallback, warning
và lỗi theo `errorCode`. Postman/OpenAPI không cần thêm operation vì provider là
cấu hình runtime phía server.

## Build và kiểm thử

Test scope có `backend/src/test/resources/application.properties` import
optional `.env` từ repository root. Vì vậy, sau khi tạo `.env` local từ
`.env.example`, Maven có thể chạy trực tiếp mà không cần nạp biến thủ công:

```powershell
cd "F:\DO AN TOT NGHIEP\Smart-gym-management\backend"
.\mvnw.cmd clean test
```

File import chỉ nằm trong test resources, không được đóng gói vào ứng dụng.
Biến môi trường thật vẫn có độ ưu tiên cao hơn file local trong CI. Production
và lệnh `spring-boot:run` tiếp tục bắt buộc nhận secret từ environment hoặc từ
shell/IDE đã nạp `.env`; không có credential fallback trong source.

Regression backend M2 đã xác nhận sau khi hoàn tất source Ngày 14:

```text
Tests run: 274, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Chạy riêng test M2 trước khi chạy regression toàn bộ:

```powershell
.\mvnw.cmd "-Dtest=MemberProfileTest,MemberProfileServiceTest,MemberProfileControllerTest,MemberProfileIntegrationTest,BiometricCalculationServiceTest,BodyProgressTest,BodyProgressRepositoryTest,BodyProgressServiceTest,BodyProgressControllerTest,BodyProgressIntegrationTest" test
.\mvnw.cmd clean test
```

Targeted backend Exercise Ngày 22 chạy 25 test thành công. Flyway validate đủ 15
migration hiện hành và Hibernate khởi tạo `EntityManagerFactory` thành công trên
MySQL 8.0.44.

Quality gate Ngày 24 chạy trực tiếp `mvnw.cmd clean test` đạt **455/455 test**;
6/6 integration test Workout Plan Activation kết nối MySQL thành công mà không
cần lệnh PowerShell nạp `DB_USER`/`DB_PASSWORD` riêng.

Ngày 25 bổ sung rule-based fallback nội bộ cho Workout Plan: whitelist chỉ lấy
Exercise active, đủ thiết bị và không giao với injury constraints; generator tạo
draft `FALLBACK_TEMPLATE` đúng số buổi và validator kiểm tra whitelist,
duplicate, sets/reps/RPE/rest. Recommendation API vẫn thuộc M5, vì vậy Ngày 25
không mở endpoint fallback hoặc request Postman giả. Regression hiện đạt
**467/467 Backend test**, **204/204 Frontend test** và Vite build thành công.

Frontend:

```powershell
cd ..\frontend
npm install
npm run test -- --run
npm run build
```

Targeted frontend Exercise Ngày 22 chạy 15 test thành công; full regression và
production build được chạy lại ở bước rà soát cuối Ngày 22.

Gate M1 local ngày 01/08/2026 cũng xác nhận Frontend phục vụ được các route
`/login`, `/register`, `/member`, `/admin/users`; API health `UP`, OpenAPI có đúng
6 operation và full flow Auth/RBAC/Admin pass 66 assertion. M1 không deploy web.

## Chạy Backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Các endpoint nền:

- Health check: `http://localhost:8080/actuator/health`
- Register: `POST http://localhost:8080/api/v1/auth/register`
- Login: `POST http://localhost:8080/api/v1/auth/login`
- Current user: `GET http://localhost:8080/api/v1/users/me`
- Admin users: `GET http://localhost:8080/api/v1/admin/users`
- Lock user: `PATCH http://localhost:8080/api/v1/admin/users/{id}/lock`
- Unlock user: `PATCH http://localhost:8080/api/v1/admin/users/{id}/unlock`
- Member profile: `GET/PUT http://localhost:8080/api/v1/member/profile`
- Body progress: `GET/POST http://localhost:8080/api/v1/member/body-progress`
- Exercise library: `GET http://localhost:8080/api/v1/exercises`
- Exercise detail: `GET http://localhost:8080/api/v1/exercises/{id}`
- Admin exercises: `GET/POST/PUT/DELETE http://localhost:8080/api/v1/admin/exercises`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Chạy Frontend

```powershell
cd frontend
npm run dev
```

- Register: `http://localhost:5173/register`
- Login: `http://localhost:5173/login`
- Member home: `http://localhost:5173/member`
- Member profile: `http://localhost:5173/member/profile`
- Member progress: `http://localhost:5173/member/progress`
- Member exercises: `http://localhost:5173/member/exercises`
- Admin users: `http://localhost:5173/admin/users`
- Admin exercises: `http://localhost:5173/admin/exercises`
- API base URL local: `http://localhost:8080/api/v1`

## Deploy demo với Aiven, Render và Vercel

Môi trường demo hiện tại:

- Frontend: `https://smart-gym-management-sigma.vercel.app/`
- Backend: `https://smart-gym-backend-m3.onrender.com`
- Database: Aiven MySQL; host, user, password và JDBC URL chỉ lưu trong Render
  Environment, không lưu trong Git.

### 1. Tạo database Aiven

1. Tạo MySQL service và một database trống dành riêng cho demo.
2. Lấy host, port, database, user và password từ trang Connection Information.
3. Tạo JDBC `DB_URL` dùng TLS, ví dụ theo mẫu `sslMode=REQUIRED` trong
   `.env.example`. Không đưa credential thật vào URL được commit.
4. Không import `database/schema-draft.sql`; Flyway của Backend tự chạy V1-V13.

### 2. Deploy Backend trên Render

1. Tạo Web Service từ repository, chọn root directory `backend` và Docker runtime.
2. Cấu hình `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` tối thiểu 32 byte,
   `JWT_ACCESS_TOKEN_EXPIRATION_MS=3600000`, `SUBSCRIPTION_EXPIRATION_CRON` và
   `CORS_ALLOWED_ORIGINS`.
3. Không cần đặt cứng `PORT`; Render cấp biến này và Spring đọc qua
   `server.port=${PORT:8080}`.
4. Deploy rồi kiểm tra `/actuator/health`, `/api/v1/packages` và `/v3/api-docs`.
   Flyway phải lên V13 và Hibernate phải validate schema thành công.

### 3. Deploy Frontend trên Vercel

1. Tạo Vercel project với root directory `frontend`, build command `npm run build`
   và output directory `dist`.
2. Đặt `VITE_API_BASE_URL=https://smart-gym-backend-m3.onrender.com/api/v1` rồi
   redeploy; đây là biến public, không chứa secret.
3. Đặt `CORS_ALLOWED_ORIGINS` trên Render bằng đúng production domain Vercel,
   không dùng `*` hoặc wildcard preview domain, sau đó redeploy Backend.
4. Kiểm tra root, Login/Register và direct navigation tới route React. File
   `frontend/vercel.json` phải đưa deep-link về `/index.html` thay vì Vercel 404.

Render Free có thể cold start sau thời gian không hoạt động. Trước buổi demo nên
gọi health trước 2-3 phút. Khi đổi `JWT_SECRET`, mọi token cũ hết hiệu lực và người
dùng phải đăng nhập lại. Không đưa `.env`, token, password, connection string thật,
`target` hoặc `dist` vào Git.

## Tài liệu chính

- [Project Overview](./docs/01-project-overview.md)
- [MVP Scope](./docs/02-mvp-scope.md)
- [Business Rules](./docs/05-business-rules.md)
- [Weekly Progress](./docs/06-weekly-progress.md)
- [Functional Requirements Detail](./docs/08-functional-requirements-detail.md)
- [Use Case Specification](./docs/09-use-case-specification.md)
- [API Draft](./docs/10-api-draft.md)
- [Database Design](./docs/11-database-design.md)
- [Entity Relationship Mapping](./docs/12-entity-relationship-mapping.md)
- [Architecture Decision](./docs/13-architecture-decision.md)
- [Implementation Plan](./docs/14-implementation-plan.md)
- [Diagram Specification](./docs/15-diagram-specification.md)
- [Graduation Report Draft](./docs/graduation-report-draft.md)

## Notification Center - thiết kế cho milestone sau M3

Notification Center đã có migration V16, REST API, chuông dùng chung và producer
M7 dùng event `AFTER_COMMIT`. Subscription, renewal và PT assignment phát thông
báo sau commit; scheduler dùng Business Clock phát mốc 30/5/1 ngày và expired,
chống trùng bằng `deduplication_key`. Full local QA M4+M5+M6 và Deploy Gate 2
vẫn ở Ngày 41; không deploy M4-M6 trước quality gate này.

Phạm vi đầu dùng bảng `notifications`, REST polling mỗi 45 giây và refetch khi
cửa sổ lấy lại focus. Admin, Member và PT có chuông, badge chưa đọc, dropdown,
trang tất cả thông báo, mark-read và mark-all-read. WebSocket, SSE, Redis
Pub/Sub, Kafka/RabbitMQ, push mobile, email/SMS và notification microservice
vẫn ngoài MVP. File 05, 10-14 chứa hợp đồng thiết kế chi tiết.

M7 Ngày 36 bổ sung Admin chuyển `ROLE_MEMBER` ACTIVE thành `ROLE_PT` bằng
`PATCH /api/v1/admin/users/{id}/role`. Backend thay đúng quan hệ `user_roles`,
ghi audit và tăng `role_version` để JWT cũ mất hiệu lực; không tạo User hoặc
PT-Member assignment tự động.

Admin quản lý assignment tại `/admin/pt-assignments`: danh sách, chọn PT/Member
ACTIVE, tạo và ngừng phân công đều dùng backend thật; Notification target trỏ
đúng route này.

Docker local dùng MySQL host port `3307` để không xung đột MySQL phát triển ở
`3306`; backend kết nối nội bộ `mysql:3306`. Docker QA ngày 01/09 xác nhận MySQL
và Backend healthy, Flyway V1-V17, Nginx SPA deep-link và container runtime non-root.
Frontend lắng nghe nội bộ cổng `8080` bằng Nginx unprivileged, vẫn được công bố tại
`http://localhost:8081`.
Render được cấu hình thủ công trên Dashboard cho môi trường demo; repository
không cần `render.yaml`. Full Local QA M4-M6 và Deploy Gate 2 vẫn là bước Ngày 41.
Checklist dữ liệu local cho M7 và QA Ngày 41 nằm tại
[m7-local-qa-data-setup.md](./docs/m7-local-qa-data-setup.md); không commit
password, JWT hoặc secret.

Hardening cuối M4-M7 bổ sung `/admin/dashboard`, navigation Exercise Library theo
role, filter Workout Log theo `exerciseId`, thực đơn có định lượng và target dinh
dưỡng do Backend phân bổ, hướng dẫn phục hồi, cùng endpoint archive giáo án.
Archive chỉ chuyển `DRAFT`/`ACTIVE` sang `ARCHIVED`, giữ nguyên toàn bộ lịch sử.
Notification page giữ navigation theo role; chuông refetch unread ngay khi mở và
tiếp tục polling REST 45 giây, không dùng WebSocket/SSE.
Member có thể cập nhật detail bài tập an toàn qua endpoint owner-scoped; detail ACTIVE
đã có log được bảo vệ lịch sử và yêu cầu archive/tạo plan mới.
