# 14. Kế hoạch thực thi từ Ngày 5 đến khi đóng đồ án

## 1. Mục đích

Tài liệu này chuẩn hóa kế hoạch triển khai từ **Ngày 5 - 27/07/2026** đến khi đóng đồ án vào **01/09/2026**. Kế hoạch tăng tốc được chốt ngày 03/08/2026 sau khi M1 đã hoàn thành local, bỏ Ngày 11 (02/08), tăng khối lượng công việc mỗi ngày và giữ nguyên các quality gate bắt buộc.

Nguồn đối chiếu chính:

- `01-project-overview.md`: mục tiêu đề tài và định hướng sản phẩm.
- `02-mvp-scope.md`: phạm vi Must-have, Should-have và Won't-have.
- `03-functional-requirements.md`: AI Hybrid, whitelist, schema và fallback.
- `04-non-functional-requirements.md`: hiệu năng, bảo mật, Docker, SpringDoc, Resilience4j.
- `05-business-rules.md`: ràng buộc nghiệp vụ, error code và warning code.
- `06-weekly-progress.md`: hiện trạng triển khai và kết quả kiểm thử.
- `07-actors-and-roles.md`: RBAC và vai trò Admin/Member/PT.
- `08-functional-requirements-detail.md`: yêu cầu chức năng chi tiết.
- `09-use-case-specification.md`: các Use Case cốt lõi.
- `10-api-draft.md`: API contract và response format.
- `11-database-design.md`: schema, constraints và indexes.
- `12-entity-relationship-mapping.md`: quy tắc ánh xạ JPA.
- `13-architecture-decision.md`: Modular Layered Monolith và quy ước hiện thực.

## 2. Baseline trước Ngày 12

| Hạng mục | Trạng thái đã chốt |
| --- | --- |
| M1 | Hoàn thành local ngày 01/08; Backend 200 test, Frontend 43 test và production build pass; tag `v0.1.0-m1-auth`. |
| Kiến trúc | Modular Layered Monolith, package theo module nghiệp vụ dưới `com.thinh.smartgym`. |
| Database | MySQL 8, Flyway sở hữu DDL; không sửa migration đã áp dụng. |
| Bảo mật | JWT stateless, RBAC, `AccountStatusGuard`, Protected/Public Only/Role Route đã hoạt động. |
| Frontend | Register, Login, Auth Context, Member/Admin shell và Admin User Management đã kết nối API thật. |
| Deploy | Không deploy riêng M1; Deploy 1 sau M3, không deploy M4-M6 trước khi M7 hoàn thành; Deploy Gate 2 sau Full Local QA tại Ngày 41. |
| Ngày 11 | **Bỏ Ngày 11 - 02/08/2026**; phần chuẩn bị M2 được nhập vào Ngày 12. |
| Phạm vi PT | Không làm module PT đầy đủ. Chỉ bổ sung phạm vi đọc thời hạn gói và cảnh báo 30 ngày cho hội viên được phân công, theo yêu cầu nghiệp vụ mới. |

## 3. Quy tắc triển khai xuyên suốt

| Mã | Quy tắc bắt buộc |
| --- | --- |
| R1 | Không sửa migration Flyway đã áp dụng; thay đổi schema phải tạo migration mới. |
| R2 | Controller chỉ nhận/trả DTO; không serialize JPA Entity ra API. |
| R3 | Transaction đặt tại Service; Controller không chứa business rule hoặc gọi Repository trực tiếp. |
| R4 | Tài nguyên cá nhân lấy `memberId` từ Principal/Security Context; không tin ID do Client gửi. |
| R5 | Response tuân thủ `ApiResponse`, `ErrorResponse`, `PageResponse` và Error Code Registry File 05. |
| R6 | Swagger/OpenAPI và Postman được cập nhật khi tạo endpoint mới. |
| R7 | Backend sở hữu BMI, BMR, TDEE, calories và macros; AI không được tự tính các giá trị chính thức. |
| R8 | AI và fallback đều phải qua JSON schema, whitelist và business validator dùng chung. |
| R9 | Recommendation, kích hoạt plan và ghi workout log phải kiểm tra subscription hợp lệ động. |
| R10 | Ngày code phải viết test cùng chức năng và chỉ chạy targeted unit/integration test cho phần vừa thay đổi; không bắt buộc full regression, production build hoặc test thủ công localhost. |
| R11 | Mỗi ngày coding phải có targeted test; Full Local QA M4+M5+M6 chỉ thực hiện sau ngày cuối M7, chạy toàn bộ Backend test, Frontend test/build, localhost và sửa lỗi đến khi pass. |
| R12 | Deploy web theo cụm trên hạ tầng demo $0: Frontend Vercel Hobby, Backend Render Free và MySQL Aiven Free; M1-M3 ngày 12/08, M4-M6 sau M7 tại Ngày 41, final sau Deploy Gate 2. |
| R13 | Không làm mobile app hoặc tối ưu giao diện mobile; chỉ kiểm tra desktop/laptop. |
| R14 | M6 source và targeted test pass là điều kiện bắt đầu M7; không cần chờ Full Local QA M4-M6. Quality Gate M4-M6 và tag chỉ được đóng sau M7 tại Ngày 41. Mỗi milestone vẫn phải có tài liệu, commit sạch và demo local. |
| R15 | Không thêm Should-have mới ngoài Landing Page và PT expiry view đã được chốt trong kế hoạch tăng tốc. |

## 4. Tổng quan milestone tăng tốc

| Milestone | Thời gian mới | Trọng tâm | Kết quả demo bắt buộc | Tag |
| --- | --- | --- | --- | --- |
| M1 | 27/07 - 01/08 - Hoàn thành local | Authentication, Security, OpenAPI, React shell | Register, Login, JWT, RBAC, khóa/mở khóa | `v0.1.0-m1-auth` |
| M2 | **03/08 - 06/08** | Member Profile, Calculator, Body Progress nền | Cập nhật profile, tính BMI/BMR/TDEE/macros, ghi cân nặng | `v0.2.0-m2-profile` |
| M3 | **07/08 - 11/08** | Landing Page, Membership, Renewal, SubscriptionGuard, expiry reminder | Guest xem Landing/gói; Member đăng ký/gia hạn; Admin duyệt; Admin/PT thấy thời hạn | `v0.3.0-m3-membership` |
| Deploy 1 | **12/08** | Aiven MySQL Free + Render Backend Free + Vercel Frontend Hobby; regression M1-M3 | Full M1-M3 pass local; Internet pass root/deep-link, health, Package, OpenAPI và CORS. Flow cần tài khoản được hoãn, chưa tuyên bố pass; Render cấu hình thủ công trên Dashboard, không yêu cầu `render.yaml` | `deploy-m1-m3` |
| M4 | **13/08 - 17/08** | Exercise Library và Workout Plan core | Hoàn thành source; local QA gộp sau M6 | `v0.4.0-m4-exercise-workout` |
| M5 | **18/08 - 22/08** | AI Hybrid Recommendation | Hoàn thành source; local QA gộp sau M6 | `v0.5.0-m5-ai-recommendation` |
| M6 | **23/08 - 26/08** | Workout Log và Progress Analytics | Hoàn thành toàn bộ source và targeted tests | `v0.6.0-m6-progress` |
| M7 | **27/08 - 31/08** | Docker, hardening, Member -> PT, Notification, tài liệu, slide, demo và đóng gói | Bắt đầu Ngày 36 sau M6 source + targeted test; hoàn thành toàn bộ source trước QA chung | `v1.0.0-final` |
| Quality Gate + Deploy 2 | **01/09** | Full local QA M4+M5+M6 sau M7 rồi deploy ngay trong cùng gate | Full Member journey M1-M6 pass trên web; chỉ sau đó đóng đồ án | `deploy-m4-m6` |

## 5. Kế hoạch chi tiết theo ngày

### M1 - Authentication, Security, OpenAPI và React shell

M1 đã hoàn thành local ngày 01/08/2026. Giữ nguyên toàn bộ kết quả, test và tag đã ghi trong `06-weekly-progress.md`. Không deploy riêng M1.

### M2 - Member Profile, Calculator và Body Progress nền

| Ngày | Trọng tâm | Backend | Frontend | Test/QA và đầu ra |
| --- | --- | --- | --- | --- |
| **Ngày 12 - 03/08** | Profile persistence | Chốt `PROF-001`; tạo enum, `MemberProfile`, repository, DTO, mapper và `GET /api/v1/member/profile`; ownership theo Principal; không trả Entity | Dành thời gian tự thiết kế Profile desktop/laptop; tạo Profile shell, route và empty state `PROF-001` | Viết và chạy targeted entity/repository/service/controller test; chưa chạy full M1 regression hoặc manual localhost |
| **Ngày 13 - 04/08** | Profile update và Calculator | `PUT /api/v1/member/profile` upsert; BR-23; sanitize collection; `BiometricCalculationService` cho BMI/BMR/TDEE/calories/macros | Form profile đầy đủ và khu vực `calculatedTargets`; loading/error/success state | Targeted test create/update, validation và toàn bộ công thức/boundary; chưa chạy full local QA |
| **Ngày 14 - 05/08** | Body Progress và tích hợp M2 | `POST /api/v1/member/body-progress`; atomic upsert theo `(member_id, record_date)`; Clock; OpenAPI và Postman | Widget cân nặng, hoàn thiện Profile desktop/laptop và kết nối GET/PUT/Progress | Targeted test upsert, ngày tương lai, không trùng dòng; hoàn thiện source M2 trước ngày QA |
| **Ngày 15 - 06–07/08** | **Local QA và fix M2** | Không thêm phân hệ mới; chạy full Backend regression M1-M2, kiểm tra Flyway/MySQL, sửa lỗi rồi chạy lại | Chạy full Frontend test/build; hoàn thiện Profile/Calculator/Body Progress trên localhost, gồm baseline cân nặng, khoảng cách mục tiêu và thành phần cơ/mỡ | Dành trọn ngày test/fix; cập nhật docs/ảnh/Postman; tag `v0.2.0-m2-profile` chỉ khi tất cả pass |

**Trạng thái đến cuối Ngày 14:** source M2 đã hoàn thành và nối với nền M1 qua
`AuthenticatedUserPrincipal`, RBAC, `AccountStatusGuard`, response/error
contract và Axios Bearer interceptor. Full regression đạt 271 Backend test và
75 Frontend test; production build pass; Postman có 29 request. Manual localhost
toàn M2 và tag `v0.2.0-m2-profile` vẫn là gate Ngày 15, chưa được ghi nhận hoàn
thành sớm.

**Trạng thái Ngày 15 (07/08/2026):** gate local M2 đã hoàn tất. Backend đạt
274/274 test, Flyway validate 10 migration trên schema version 10 và Hibernate
validate thành công. Frontend đạt 80/80 test, TypeScript và Vite production
build pass. Manual Profile/Calculator/Body Progress, Auth/RBAC, Swagger và
Postman đã được xác nhận thành công; không còn lỗi P0/P1. M2 đủ điều kiện commit,
push và gắn tag `v0.2.0-m2-profile`.

### M3 - Landing Page, Membership và SubscriptionGuard

| Ngày | Trọng tâm | Backend | Frontend | Test/QA và đầu ra |
| --- | --- | --- | --- | --- |
| **Ngày 16 - 07/08** | Landing Page và Package catalog | Package entity/repository/service; public GET; Admin CRUD, normalize name và soft inactive | Dành 2 giờ tự thiết kế Landing; tạo `/`, visual hero, package preview, CTA Login/Register và Admin Package UI | Targeted Package API/component tests; không chạy full local QA |
| **Ngày 17 - 08/08** | New subscription | Tạo/current subscription; package snapshot; chặn ACTIVE/PENDING trùng | Member chọn gói, xem trạng thái PENDING/ACTIVE và current subscription | Targeted BR-04, `SUB-004`, `SUB-006`, ownership và inactive package tests |
| **Ngày 18 - 09/08** | Approval, cancel và renewal | Admin list/approve/cancel; lock theo Member; `@Version`; thiết lập ngày; renewal request/approve và cộng dồn `endDate` | Admin duyệt/hủy; Member xem ngày và gửi gia hạn | Targeted transition, concurrency, renewal trùng và package mismatch tests |
| **Ngày 19 - 10/08** | Guard, expiry reminder và tích hợp M3 | `SubscriptionGuard`; query `1..30` ngày; quan hệ PT-Member tối thiểu; rà OpenAPI/Postman/query | Admin expiry list; PT read-only assigned member; hoàn thiện Landing/Membership desktop/laptop | Targeted guard, mốc 30/1/0 ngày và PT ownership tests; hoàn thiện source M3 |
| **Ngày 20 - 11/08** | **Local QA và fix M3** | Không thêm feature; full Backend regression M1-M3; Flyway, scheduler và query verification; sửa lỗi | Full Frontend test/build; test thủ công Landing/Auth/Profile/Membership/Admin/PT trên localhost; sửa lỗi | Dành trọn ngày test/fix; cập nhật docs/ảnh/Postman; tag `v0.3.0-m3-membership` khi pass |

**Kết quả thực tế Ngày 16 (07/08/2026):** Landing Page, public Package API,
Admin Package CRUD, normalize tên, soft inactive và targeted verification đã
hoàn thành. Backend đạt 29/29 targeted tests; Frontend đạt 21/21 targeted tests
và Vite production build pass. Full local QA M1-M3, Subscription lifecycle và
Deploy Gate vẫn chưa được tính là hoàn thành và tiếp tục theo các Ngày 17-21.

### Deploy Gate 1 - M1 đến M3

#### Kiến trúc deployment $0 đã chốt

```text
Browser
  -> HTTPS -> Vercel Hobby: React 19 + TypeScript + Vite, output `dist`
  -> HTTPS -> Render Free Web Service: Docker + Java 21 + Spring Boot 3.4.3
  -> TLS   -> Aiven Free: MySQL 8 demo tách khỏi MySQL local
```

Đây là môi trường demo đồ án, không phải production thương mại. Vercel chỉ chứa
static frontend và biến public `VITE_API_BASE_URL`; JWT secret và thông tin MySQL
chỉ đặt trong Render secrets. Render kết nối Aiven bằng JDBC/TLS. Flyway của
Backend tạo schema từ V1 đến **V17**, sau đó Hibernate chỉ `ddl-auto=validate`.

#### Hiện trạng phải xử lý trong Ngày 21

1. Frontend dùng Vite, `npm.cmd run build`, output `frontend/dist`, BrowserRouter
   và `VITE_API_BASE_URL`; chưa có SPA rewrite cho Vercel.
2. Backend dùng Java 21/Spring Boot/MySQL/Flyway; chưa có Dockerfile và
   `application.yml` chưa đọc `PORT` do Render cấp.
3. Database local đang ở Flyway V13; không có database Internet và không được
   đưa dữ liệu người dùng thật lên môi trường demo.
4. Repository chưa có Dockerfile, `.dockerignore`, `vercel.json`, Render Blueprint
   hoặc Docker Compose. Ngày 21 chỉ containerize Backend; Frontend để Vercel build
   trực tiếp. Docker Compose toàn hệ thống vẫn là NFR/local packaging Ngày 37.

#### File cần tạo hoặc cập nhật trong Ngày 21

| File | Thay đổi bắt buộc |
| --- | --- |
| `backend/Dockerfile` | Multi-stage build bằng Maven/JDK 21 và runtime Java 21; chạy JAR bằng user không đặc quyền; expose 8080 nhưng ứng dụng vẫn đọc `PORT`. |
| `backend/.dockerignore` | Loại `.env`, `target`, log, IDE và file không cần trong build context. |
| `backend/src/main/resources/application.yml` | Lịch sử Ngày 21 giữ Flyway enabled, V1-V13 và `ddl-auto=validate`; hiện trạng repository đã mở rộng lên V1-V17, vẫn `ddl-auto=validate`, không hardcode secret/host production. |
| `backend/.env.example`, `.env.example` | Bổ sung `PORT` và ví dụ JDBC TLS không chứa credential; giữ đúng các biến source đang dùng. |
| `frontend/vercel.json` | Rewrite mọi route SPA về `/index.html` để truy cập trực tiếp/refresh/bookmark không 404. |
| `frontend/.env.example` | Giữ local URL và thêm comment mẫu URL Render `/api/v1`; không thêm Backend secret. |
| `README.md` | Hướng dẫn Vercel/Render/Aiven, URL demo, cold start và cách chạy local. |
| `docs/06-weekly-progress.md`, `docs/graduation-report-draft.md` | Chỉ ghi kết quả thật sau deploy/test; lưu URL, commit, checklist, defect và mô tả minh chứng không chứa token/credential. |

Không tạo `frontend/Dockerfile` hoặc `frontend/nginx.conf` trong Ngày 21 vì Vercel
build Vite trực tiếp. Không tạo migration mới chỉ để deploy và tuyệt đối không sửa
V1-V13 đã áp dụng.

#### Environment variables đúng với source hiện tại

| Variable | Nơi dùng | Local | Production demo | Secret? |
| --- | --- | --- | --- | --- |
| `VITE_API_BASE_URL` | Vercel/Frontend | `http://localhost:8080/api/v1` | `https://<render-service>.onrender.com/api/v1` | Không |
| `PORT` | Render/Backend | `8080` hoặc bỏ trống | Render cấp tự động | Không |
| `DB_URL` | Render/Backend | Có thể bỏ để ghép từ `DB_HOST...` | Aiven JDBC URL có TLS, không chứa trong Git | Có |
| `DB_USER` | Render/Backend | QA local | Aiven service user | Có |
| `DB_PASSWORD` | Render/Backend | QA local | Aiven password | Có |
| `JWT_SECRET` | Render/Backend | Secret QA tối thiểu 32 byte | Secret riêng, tối thiểu 32 byte | Có |
| `JWT_ACCESS_TOKEN_EXPIRATION_MS` | Render/Backend | `3600000` | `3600000` | Không |
| `CORS_ALLOWED_ORIGINS` | Render/Backend | `http://localhost:5173` | URL Vercel chính xác, không dùng `*` | Không |
| `SUBSCRIPTION_EXPIRATION_CRON` | Render/Backend | `0 5 0 * * *` | Giữ cron đã chốt | Không |

`DB_HOST`, `DB_PORT` và `DB_NAME` chỉ là fallback local khi không đặt `DB_URL`;
production ưu tiên `DB_URL` do Aiven cấp. `AI_API_KEY` chưa được Backend M1-M3 sử
dụng nên không đưa vào Render ở Deploy Gate 1.

#### Ngày 21 - 12/08/2026 (8-10 giờ)

| Thời gian | Việc phải thực hiện | Gate/đầu ra |
| --- | --- | --- |
| 08:00-08:30 | Xác nhận branch `chore/day-21-deploy-gate-1`, tag `v0.3.0-m3-membership`, working tree sạch; kiểm tra tài khoản Vercel/Render/Aiven và region khả dụng | Không thao tác bằng credential trong source hoặc ảnh chụp |
| 08:30-10:00 | Tạo Backend Dockerfile/.dockerignore, thêm `PORT`, cập nhật env example; tạo `frontend/vercel.json` và rà `VITE_API_BASE_URL` | Docker image Backend build được; các route hiện có có SPA fallback |
| 10:00-11:15 | Production-like local: `mvnw.cmd clean verify`, Frontend test/build, chạy Backend từ image với MySQL local; kiểm tra startup/Flyway/Hibernate/JWT/CORS/API/Router | Full automation pass; origin hợp lệ được phép, origin lạ bị từ chối |
| 11:15-12:00 | Commit và push deployment preparation lên branch Ngày 21 | GitHub có source deploy, không có `.env`, token, password, `target` hoặc `dist` |
| 13:00-14:00 | Tạo **Aiven for MySQL Free**, chọn database demo rỗng, tải CA/thông tin TLS khi cần và đặt secrets trên Render | Database Internet tách local, không có dữ liệu thật |
| 14:00-15:15 | Lịch sử Deploy Gate 1 M1-M3: tạo Render Free Web Service từ GitHub, root directory `backend`, Docker runtime; đặt env; deploy và theo dõi log | Health/OpenAPI/public Package API hoạt động; Flyway V1-V13 pass; schema version 13 tại thời điểm M3 |
| 15:15-16:00 | Tạo Vercel Hobby project từ GitHub, root `frontend`, build `npm run build`, output `dist`, đặt `VITE_API_BASE_URL` | Landing/Login/Register mở được qua HTTPS; refresh route không 404 |
| 16:00-16:30 | Đặt `CORS_ALLOWED_ORIGINS=https://<vercel-domain>` trên Render rồi redeploy; không whitelist preview wildcard | Request từ domain chính pass; origin ngoài whitelist fail |
| 16:30-18:00 | Smoke test và functional regression M1-M3 trên Internet theo các stream dưới đây; ghi defect, ảnh và thời gian cold start | Không còn P0/P1; không tính deploy thành công chỉ vì build pass |
| 18:00-19:00 | Fix lỗi deployment nếu có, chạy lại targeted/full test theo ảnh hưởng, redeploy; cập nhật README/progress/evidence/phần báo cáo; commit/push/tag | `main` sạch, tag `deploy-m1-m3`; chỉ sau đó mới bắt đầu M4 |

#### Lệnh kiểm tra và Git trong Ngày 21

```powershell
cd backend
.\mvnw.cmd clean verify

cd ..\frontend
npm.cmd test
npm.cmd run build

cd ..
git status --short
git add backend/Dockerfile backend/.dockerignore `
  backend/src/main/resources/application.yml backend/.env.example .env.example `
  frontend/vercel.json frontend/.env.example
git commit -m "chore(deploy): prepare render vercel and aiven deployment"
git push -u origin chore/day-21-deploy-gate-1
```

Sau khi Internet regression pass và tài liệu đã cập nhật:

```powershell
git add README.md docs/06-weekly-progress.md docs/14-implementation-plan.md
git commit -m "docs(deploy): record m1-m3 free deployment gate"
git push

git switch main
git merge --no-ff chore/day-21-deploy-gate-1
git push origin main
git tag -a deploy-m1-m3 -m "Deploy Gate 1 passed on Vercel Render and Aiven"
git push origin deploy-m1-m3
```

Không merge/tag nếu smoke test chưa pass hoặc còn P0/P1.

#### Kế hoạch kiểm thử theo functional stream lớn

1. **Frontend/Public:** `/`, `/login`, `/register`; Landing và public package;
   truy cập trực tiếp, refresh, bookmark và route không tồn tại; không kiểm tra
   mobile. Route `/packages` độc lập chưa tồn tại nên không tự thêm vào gate.
2. **Authentication & Account:** Register, Login, restore session, JWT, `/users/me`,
   lock/unlock, unauthorized 401, forbidden 403 và điều hướng theo ROLE_MEMBER,
   ROLE_ADMIN, ROLE_PT.
3. **Member Profile & Calculation:** `/member/profile`, cập nhật Profile,
   BMI/BMR/TDEE/calories/macros và `/member/progress`; kiểm tra ownership.
4. **Membership:** public/Admin Package, Member tạo/hủy subscription, Admin
   approve/cancel, renewal, start/end date, SubscriptionGuard và trạng thái.
5. **Expiry & PT assignment:** Admin xem expiry 1-30 ngày; PT chỉ xem Member được
   gán tại `/pt/subscriptions/expiring`; Member thấy cảnh báo 30/5/1 ngày.
6. **Deployment/Security regression:** health, OpenAPI 29 operation, Flyway history
   V13, CORS allow/deny, TLS, không lộ secret/log nhạy cảm và cold-start recovery.

#### Free-tier và rủi ro vận hành

- **Vercel Hobby:** miễn phí cho dự án cá nhân/phi thương mại, có quota theo tháng;
  vượt quota có thể phải chờ chu kỳ khôi phục. Chỉ deploy static Vite, không đặt
  secrets Backend. `vercel.json` là bắt buộc vì BrowserRouter.
- **Render Free:** service sleep sau khoảng 15 phút không có inbound traffic và
  cold start có thể khoảng một phút; filesystem là ephemeral; giới hạn 750 free
  instance-hours/workspace/tháng cùng quota bandwidth/build. Trước demo phải gọi
  health trước 2-3 phút và không lưu file/database trong container.
- **Aiven Free MySQL:** không yêu cầu thẻ và không giới hạn thời gian theo tài liệu
  hiện hành, nhưng Aiven có quyền power off service không có sử dụng ban đầu hoặc
  không có hoạt động liên tục. Phải kiểm tra trạng thái database trước buổi demo và
  giữ script/seed demo có thể chạy lại; không tuyên bố miễn phí vĩnh viễn/SLA cao.
- **Kết nối Aiven:** dùng TLS, kiểm tra JDBC parameters/CA theo connection info thực
  tế; sai URL, user, password hoặc region sẽ làm Render startup/Flyway thất bại.
- **CORS/HTTPS:** chỉ whitelist domain Vercel production chính xác. Preview URL đổi
  theo deployment không tự được phép; test bằng production domain.
- **Flyway (lịch sử Deploy Gate 1 M1-M3):** database Aiven phải rỗng; Backend duy nhất chạy V1-V13; không dùng
  `ddl-auto=create/update`, không sửa migration cũ và không import schema draft.
- **JWT:** tạo secret production riêng; đổi secret làm mọi token cũ mất hiệu lực,
  đây là hành vi chấp nhận được khi redeploy demo nhưng phải đăng nhập lại.

**Gate bắt buộc sau điều chỉnh ngày 13/08/2026:** full M1-M3 pass trên local;
Internet pass cho root/deep-link, health, public Package, OpenAPI, CORS/TLS và
không lộ secret; URL/evidence được ghi nhận; tag `deploy-m1-m3` đã push. Các flow
Internet cần tài khoản Member/Admin/PT được chủ dự án chủ động hoãn, phải kiểm tra
sau và không được ghi là đã pass trước khi thực hiện. Chỉ sau gate hạ tầng này mới
chuyển M4.

### M4 - Exercise Library và Workout Plan core

| Ngày | Trọng tâm | Backend | Frontend | Test/QA và đầu ra |
| --- | --- | --- | --- | --- |
| **Ngày 22 - 13/08** | Exercise persistence và API | `Exercise`, metadata, seed 30-50 bài; list/detail/Admin CRUD/search/filter/page/sort | Tạo Exercise Library và Admin Exercise nền | Targeted Flyway/seed/API/soft inactive tests |
| **Ngày 23 - 14/08** | Exercise UI và Workout Plan persistence | Hoàn thiện Exercise query; tạo `WorkoutPlan`, `WorkoutDay`, `WorkoutPlanExercise`, current endpoint | Hoàn thiện Exercise UI; tạo Current Workout Plan shell | Targeted repository/service/controller tests; chưa chạy full local QA |
| **Ngày 24 - 15/08** | Plan activation | Activation transaction, ownership, archive ACTIVE cũ và chỉ một ACTIVE | Preview/current/activate plan flow | Targeted lifecycle, rollback và concurrency tests |
| **Ngày 25 - 16/08** | Fallback và tích hợp M4 | Rule-based generator, whitelist và planned-value validator; OpenAPI/query review | Preview fallback; hoàn thiện Exercise/Plan desktop/laptop | Targeted whitelist/day count/injury/no-duplicate tests; hoàn thiện source M4 |
| **Ngày 26 - 17/08** | Hoãn QA M4 | Không mở feature mới; giữ nguyên source M4 và danh sách kiểm thử | Không chạy manual gate riêng | QA M4 được gộp với M5+M6 sau M7 tại Ngày 41 - 01/09 |

### M5 - AI Hybrid Recommendation

| Ngày | Trọng tâm | Backend | Frontend | Test/QA và đầu ra |
| --- | --- | --- | --- | --- |
| **Ngày 27 - 18/08** | Pipeline và AI port | Recommendation pre-check; `AiRecommendationClient` và provider adapter | Recommendation shell, disclaimer và loading nền | Targeted `SUB-001`, profile completeness và port tests; hoàn thành source Ngày 27 |
| **Ngày 28 - 19/08** | Prompt và resilience | Sanitizer, prompt builder, JSON schema, timeout/retry/circuit breaker | Loading 30s và chống submit trùng | Targeted sanitizer/allowlist/secret tests |
| **Ngày 29 - 20/08** | Validator và fallback | Validator dùng chung, tái sinh tối đa một lần, warning code và fallback | Preview nguồn AI/fallback và warning state | Targeted timeout/429/5xx/invalid payload/whitelist tests |
| **Ngày 30 - 21/08** | Persist và frontend integration | Transaction lưu DRAFT plan/recommendation/nutrition; latest endpoint; OpenAPI | Generate, preview, targets, warning, latest và activate | Targeted rollback/`AI-001`/component integration tests; hoàn thiện source M5 |
| **Ngày 31 - 22/08** | **Hoãn quality gate M4+M5** | Không chạy full QA; rà checklist, test matrix, dữ liệu seed và danh sách evidence để chuẩn bị gate chung | Không chạy manual gate riêng; chỉ sửa blocker source nếu phát sinh | Không tạo tag M4/M5; toàn bộ QA và tag chuyển sau M7 sang Ngày 41 |

### Ghi nhận source Ngày 27 - 18/08/2026

Ngày 27 hoàn thành phạm vi coding Pipeline và AI port: pre-check theo principal,
provider adapter, Recommendation shell, disclaimer và loading nền. Đây mới là
source của Ngày 27, chưa phải nghiệm thu toàn bộ M5. Prompt/resilience,
validator/fallback, persist DRAFT và frontend integration tiếp tục ở Ngày 28-30.
Full QA M4+M5, provider-mock E2E, manual localhost, evidence và tag được gộp
với M6 vào quality gate sau M7 tại Ngày 41 - 01/09.

### Ghi nhận source Ngày 28 - 19/08/2026

Ngày 28 đã hoàn thiện prompt/resilience: sanitizer giới hạn text và collection,
prompt builder tạo JSON có whitelist và ràng buộc an toàn, provider gửi strict
JSON Schema, retry tối đa một lần cho lỗi tạm thời, TimeLimiter/Circuit Breaker
Resilience4j và giới hạn tổng thời gian AI 25 giây. Frontend dùng timeout 30 giây,
hiển thị countdown và chống submit trùng; contract generate/latest không thay đổi.
Automated regression Backend 494/494 và Frontend 219/219 pass, Vite build pass.
Provider-mock E2E, manual localhost, evidence và tag được dời sang quality gate
chung M4+M5+M6 tại Ngày 41 sau khi M7 hoàn thành.

### Ghi nhận source Ngày 29 - 20/08/2026

Ngày 29 đã hoàn thiện validator dùng chung cho AI và fallback, tái sinh response
AI sai nghiệp vụ tối đa một lần, warning code `AI_TIMEOUT`/`AI_RESPONSE_INVALID`,
fallback workout/nutrition theo whitelist và ràng buộc dietary/allergy/excluded
foods. Persistence được flush trong transaction và không lưu dữ liệu một phần khi
fallback hoặc constraint thất bại. Frontend đã hiển thị source, warning, preview
workout/nutrition và chặn luồng kích hoạt khi nhận `AI-001`.

Quality gate coding đạt targeted Backend **25/25**, targeted Frontend **44/44**,
full Backend **514/514**, full Frontend **225/225** và Vite build pass. Manual
localhost, provider-mock E2E, evidence, Postman và tag M4/M5 được dời sang gate
chung M4+M5+M6 tại Ngày 41 sau khi M7 hoàn thành;
Ngày 30 đã hoàn thiện persist/integration theo lịch.

### Trạng thái thực hiện Ngày 30 - 21/08/2026

Ngày 30 đã hoàn thiện transaction persist Workout Plan `DRAFT`,
`AiRecommendation` và nutrition meal suggestions; latest endpoint giữ ownership
theo principal và OpenAPI/API Draft đồng bộ với Frontend. Integration test MySQL
ép lỗi sau khi Workout Plan đã flush, sau đó kiểm tra trực tiếp năm bảng liên quan
để xác nhận rollback toàn bộ graph. Frontend đã hoàn thiện generate/latest,
preview targets, warning và chuyển sang Activate; generate thất bại không giữ
preview cũ hoặc cho phép Activate.

Quality gate coding đạt targeted Backend **22/22**, Recommendation integration
**5/5**, full Backend **518/518**, full Frontend **226/226** và Vite build pass;
Flyway validate **15 migration**. Manual localhost, provider-mock E2E,
Postman/evidence và tag M4/M5 được dời sang gate chung M4+M5+M6 tại Ngày 41 sau M7.

### Bổ sung Gemini provider cho M5 - 24/08/2026

AI provider thật được tích hợp qua abstraction `AiRecommendationTransport`, không
đưa SDK hoặc secret vào source. Khi `AI_PROVIDER=gemini`, backend gọi Gemini
`generateContent` bằng `GEMINI_API_KEY`, gửi prompt đã sanitizer cùng
`responseMimeType=application/json` và response schema nghiêm ngặt. Response được
đọc từ `candidates[].content.parts[].text`, chấp nhận JSON code fence nhưng vẫn
phải vượt JSON Schema và validator nghiệp vụ trước khi persist. Timeout, HTTP
429/5xx, authentication hoặc schema sai tiếp tục đi qua retry/circuit breaker và
fallback hiện hữu; nếu fallback thất bại, contract `AI-001`/HTTP 502 và rollback
transaction không thay đổi. OpenAPI/Postman không thêm operation vì đây là cấu
hình nội bộ của server.

### M6 - Workout Log và Progress Analytics

| Ngày | Trọng tâm | Backend | Frontend | Test/QA và đầu ra |
| --- | --- | --- | --- | --- |
| **Ngày 32 - 23/08** | Workout Log và history | Create/update-in-place log, session theo ngày, guard, history endpoints và inactive exercise projection | Form log, lịch sử và filter ngày | Targeted BR-09B/BR-19/BR-28, ownership, pagination và history tests |
| **Ngày 33 - 24/08** | Progress analytics API | Body Progress read, ISO-week frequency và max weight theo exercise/date | Biểu đồ cân nặng/tần suất/mức tạ nền | Targeted grouping/timezone/ownership/empty-data tests |
| **Ngày 34 - 25/08** | Dashboard và tích hợp M6 | Tối ưu query, OpenAPI và Postman | Hoàn thiện Member Dashboard, charts và full journey UI | Targeted API/component tests; hoàn thiện source M6 |
| **Ngày 35 - 26/08** | **Hoàn thành source và tích hợp M6** | Chốt Workout Log/Progress API, OpenAPI, query/N+1 review, targeted regression và lỗi source còn lại | Chốt Dashboard/charts/full Member journey UI, component tests và production build check | Không full QA, không tag; sau targeted test pass được chuyển sang M7 Ngày 36 |

### Quality Gate duy nhất và Deploy Gate 2 - M4 đến M6 sau M7

| Ngày | Công việc | Gate bắt buộc |
| --- | --- | --- |
| **Ngày 41 - 01/09** | **Full local QA M4+M5+M6 sau khi hoàn thành M7, sửa lỗi và Deploy Gate 2 ngay trong cùng quality gate** | Local pass toàn bộ rồi mới tạo tag M4/M5/M6; sau đó Render + Vercel + Aiven pass toàn bộ Member journey trên web |

Nội dung bắt buộc của quality gate Ngày 41:

- Backend full regression; Frontend full test và production build; Flyway/database validation, Hibernate startup và kiểm tra N+1.
- Manual localhost toàn bộ luồng: Landing -> Login/Register -> Profile -> Subscription -> Exercise -> Recommendation -> Activate Workout Plan -> Workout Log -> Progress Analytics.
- Provider mock cho AI success, timeout, invalid response và fallback; kiểm tra ownership, RBAC, `SubscriptionGuard`, transaction rollback và các error code 401/403/404/409/502.
- Sửa lỗi phát hiện được, chạy lại toàn bộ test liên quan đến khi pass; cập nhật tài liệu, Postman, ảnh evidence và các phần báo cáo được chỉ định, không viết báo cáo hoàn chỉnh trong ngày này.
- Chỉ khi local QA pass mới tạo và push tag `v0.4.0-m4-exercise-workout`, `v0.5.0-m5-ai-recommendation`, `v0.6.0-m6-progress`; không ghi nhận tag pass trước kiểm thử thực tế.
- Trong cùng ngày, deploy Backend lên Render, Frontend lên Vercel và dùng MySQL Aiven theo cấu hình free đã chốt; kiểm tra environment variables, CORS, JWT, Flyway startup và SPA deep-link.
- Kiểm thử web đã deploy toàn bộ Member journey, AI success/fallback, Admin/PT/Member RBAC, protected routes, ownership và lỗi 401/403/404/409/502. Chỉ xác nhận Deploy Gate 2 pass khi toàn bộ luồng M4-M6 chạy được trên web.

### M7 - Hardening, Docker, báo cáo và đóng gói

| Ngày | Trọng tâm | Công việc bắt buộc | Gate |
| --- | --- | --- | --- |
| **Ngày 36 - 27/08** | **Coding quản lý role Member → PT và Docker nền** | Backend API chuyển Member thành PT trên `user_roles`, audit log, JWT invalidation/version, bảo vệ Admin cuối cùng; Frontend action/dialog Admin User Management; Dockerfile/Compose/seed demo; targeted tests | Source role-management và Docker build hoàn tất; module local test riêng trong ngày |
| **Ngày 37 - 28/08** | **M7 producer, hardening và tích hợp** | Producer/scheduler Notification, expiry reminder, Membership/Renewal/PT assignment, transaction/recipient/dedup hardening; hoàn thiện Docker integration | Targeted unit/integration/component tests; localhost test từng module mới |
| **Ngày 38 - 29/08** | **Local QA riêng role-management và hardening** | Manual localhost riêng cho Member -> PT, JWT cũ, Admin cuối cùng, ownership/assignment; sửa lỗi module; kiểm tra Docker Compose và Notification | Role-management/local module QA pass độc lập; chưa Full QA M4-M6 |
| **Ngày 39 - 30/08** | **Tài liệu, tích hợp và rehearsal** | Cập nhật README, Swagger, Postman, ERD/API, screenshot, báo cáo, slide/video; tích hợp M7 vào Docker và kiểm tra full demo flow | Tài liệu/source M7 hoàn tất; không chạy Full QA M4-M6 |
| **Ngày 40 - 31/08** | **M7 completion và Feature Freeze** | Chốt toàn bộ source M7, Docker, hardening, Member -> PT, Notification producer/scheduler, tài liệu, backup; sửa blocker cuối và rehearsal demo | M7 hoàn thành; không deploy M4-M6, không tạo tag M4-M6 trước Ngày 41 |

## 6. Quality gate bắt buộc

| Gate | Áp dụng | Điều kiện đạt |
| --- | --- | --- |
| Coding Day Check | Ngày phát triển feature | Viết test cùng code và chạy targeted unit/integration/component test cho phần vừa thay đổi; không yêu cầu full regression hoặc manual localhost. |
| Module Local QA | Ngày 06, 11, 15, 20, 37-39 và Ngày 41 (01/09) | Sau từng module M7 vẫn test localhost riêng; Full Local QA M4+M5+M6 chỉ gộp tại Ngày 41 sau khi M7 hoàn thành. Chạy lại toàn bộ sau mỗi lỗi ảnh hưởng rộng. |
| API Contract | Endpoint mới | Prefix `/api/v1`, DTO đúng File 10, error/warning code đúng File 05, OpenAPI cập nhật. |
| Security | Endpoint bảo vệ | JWT, role, AccountStatus, subscription và ownership được kiểm tra đúng tầng. |
| Database | Persistence | Entity/Repository khớp Flyway; migration mới có test; không sửa migration cũ. |
| Landing | M3 | Guest thấy Landing trước Login/Register; authenticated user được chuyển dashboard; package API có loading/error/empty. |
| PT expiry | M3 | Admin thấy toàn bộ gói sắp hết hạn; PT chỉ thấy assigned member; cảnh báo khi `1 <= daysRemaining <= 30`. |
| AI | M5 trở đi | AI/fallback qua validator chung; timeout/invalid có fallback; không lưu dữ liệu một phần. |
| Role management | M7 - Ngày 36-40 | Đăng ký luôn tạo `ROLE_MEMBER`; chỉ Admin được chuyển Member → PT; không Member → Admin; không hạ quyền Admin/PT trong MVP; audit, JWT invalidation, user_roles unique và ownership phải pass trước Ngày 41. |
| Deploy 1 | 12/08 | M1-M3 pass trên web trước khi bắt đầu M4. |
| Deploy 2 | 01/09 | Sau khi M7 hoàn thành: Full local QA M4+M5+M6 pass trước, sau đó deploy Render/Vercel/Aiven và M1-M6 pass trên web; không deploy M4-M6 trước ngày này. |
| Final | 01/09 trở đi | Sau Deploy Gate 2 pass: chốt báo cáo, slide, video, backup và tag final; không ghi nhận đóng đồ án trước gate. |

## 7. Kiểm thử, báo cáo và Git theo milestone

### Ngày code

- Viết unit/integration/component test cùng chức năng, không dồn việc viết test sang ngày QA.
- Chỉ chạy test mục tiêu cho package, service, controller hoặc component vừa sửa.
- Có thể compile/build phần liên quan khi cần, nhưng không bắt buộc chạy full regression hoặc kiểm thử thủ công localhost.
- Commit và push phần source đã hoàn thành để tránh dồn thay đổi lớn vào ngày QA.

### Ngày local QA và fix cuối milestone

```powershell
cd backend
.\mvnw.cmd clean test

cd ..\frontend
npm.cmd test
npm.cmd run build
```

Sau full automation, khởi động Backend/Frontend và kiểm thử thủ công trên localhost toàn bộ module vừa hoàn thành cùng regression module cũ. Ngày QA không thêm feature mới; chỉ sửa bug, chạy lại test và hoàn thiện tài liệu/tag. Chỉ deploy ở ba gate đã quy định.

### Phần báo cáo cần cập nhật theo milestone

- M2: Chương 3 - thiết kế Profile/Calculator; Chương 4 - hiện thực và kiểm thử M2.
- M3: Chương 3 - Subscription lifecycle/Guard; Chương 4 - Landing Page, Membership và expiry reminder.
- M4: Chương 3 - Exercise/Workout domain; Chương 4 - hiện thực và kiểm thử M4.
- M5: Chương 3 - AI Hybrid/validator/fallback; Chương 4 - kết quả AI và fallback.
- M6: Chương 3 - Workout Log/Progress aggregation; Chương 4 - biểu đồ và full Member journey.
- M7: hoàn thiện Chương 4, Chương 5, Kết luận, phụ lục, slide và kịch bản demo.
- Role management: Chương 3 - RBAC và vòng đời role; Chương 4 - Admin chuyển Member → PT,
  audit, token invalidation và kiểm thử bảo mật.

### Git

- Chỉ `git add` đúng file thuộc nhiệm vụ; không dùng `git add .` khi còn file ngoài phạm vi.
- Tách commit Backend, Frontend và docs/test khi thay đổi đủ lớn.
- Push `main` sau mỗi nhóm source hoàn chỉnh; tạo tag chỉ sau ngày module local QA/fix vượt gate.
- Không commit `.env`, credential, JWT secret, AI key, log, `target/` hoặc `dist/`.

## 8. Bổ sung M7 - Quản lý chuyển Member thành PT

### Phạm vi nghiệp vụ

- Đăng ký trên website luôn gán `ROLE_MEMBER`; request đăng ký không nhận role tự chọn.
- Admin xem danh sách User và chỉ được chuyển tài khoản `ROLE_MEMBER` thành `ROLE_PT`.
- Không có thao tác Member → Admin trên giao diện hoặc API.
- Không chuyển `ROLE_ADMIN` thành PT/Member và không chuyển PT ngược về Member trong MVP.
- Tài khoản đích không được `DISABLED`; trạng thái `LOCKED` bị từ chối theo chính sách account-status hiện hành.
- Chỉ cập nhật quan hệ trong `user_roles`, không tạo User mới, không xóa Member Profile/lịch sử.
- Không tự tạo `pt_member_assignments`; Admin dùng luồng assignment riêng sau khi role đổi thành PT.
- Admin không được tự thay đổi role của chính mình và không được hạ quyền Admin cuối cùng.

### Ngày 36 - Coding source

Backend dự kiến cập nhật/tạo:

- `backend/src/main/java/com/thinh/smartgym/auth/controller/AdminUserController.java`
- `backend/src/main/java/com/thinh/smartgym/auth/service/AdminUserService.java`
- `backend/src/main/java/com/thinh/smartgym/auth/repository/UserRoleRepository.java`
- `backend/src/main/java/com/thinh/smartgym/auth/repository/RoleRepository.java`
- DTO request/response role transition trong `backend/src/main/java/com/thinh/smartgym/auth/dto/admin/`
- `backend/src/main/java/com/thinh/smartgym/auth/audit/` hoặc module audit hiện hữu
- `backend/src/main/java/com/thinh/smartgym/security/` cho role version/token invalidation
- `backend/src/main/java/com/thinh/smartgym/common/exception/ErrorCode.java`
- `backend/src/main/java/com/thinh/smartgym/common/config/OpenApiResponseSchemas.java`

API chính:

- `GET /api/v1/admin/users` dùng danh sách User hiện có.
- `PATCH /api/v1/admin/users/{id}/role` chỉ nhận `{ "targetRole": "ROLE_PT" }`.
- Response trả `userId`, email, role cũ, role mới, actor Admin, thời điểm và kết quả.

Transaction phải khóa User/role transition phù hợp, kiểm tra role hiện tại và
account status, chống duplicate `user_roles`, ghi audit thành công/thất bại và
đảm bảo JWT cũ không tiếp tục được dùng với role cũ. Tạo migration Flyway mới
sau V15 cho bảng audit role transition và `tokenVersion` hoặc cơ chế revoke tương
đương theo thiết kế bảo mật hiện hành; không tạo cột role mới trong `users`.

Frontend dự kiến cập nhật:

- `frontend/src/features/admin/pages/AdminUsersPage.tsx`
- `frontend/src/features/admin/pages/AdminUsersPage.test.tsx`
- API client/type/dialog component thuộc `frontend/src/features/admin/`
- Không thay đổi chức năng lock/unlock và chỉ hỗ trợ desktop/laptop.

UI phải chỉ hiển thị “Chuyển thành PT” cho `ROLE_MEMBER`, có dialog xác nhận,
role cũ/mới, loading, chống double-submit, success/error và refetch bảng sau khi
thành công. Không hiển thị action cho Admin hoặc PT.

### Ngày 38 - Local QA riêng module role-management

Chạy targeted Backend/Frontend test và manual localhost trước khi đưa vào final
regression. Bắt buộc kiểm thử Admin chuyển Member thành PT, Member/PT gọi API,
target không tồn tại, target đã là PT/Admin, target LOCKED/DISABLED, tự đổi role,
Admin cuối cùng, duplicate user_roles, rollback, JWT cũ, assignment và ownership.

Sau khi local QA pass mới cập nhật:

- `docs/03-functional-requirements.md`
- `docs/05-business-rules.md`
- `docs/07-actors-and-roles.md`
- `docs/10-api-draft.md`
- `docs/06-weekly-progress.md`
- `README.md`
- `postman/Smart-Gym.postman_collection.json`
- `docs/graduation-report-draft.md`

Không sửa migration cũ. Migration Flyway mới cho audit/token-version là bắt buộc;
seed PT demo chỉ bổ sung khi cần và không seed quyền Admin bằng cách nâng Member.

### Ngày 39 - M7 integration regression

Chỉ sau khi gate Ngày 38 pass, role-management mới được đưa vào Docker Compose và
M7 integration regression. Full Local QA M4+M5+M6 vẫn chờ Ngày 41 sau khi Ngày 40
hoàn thành. Không thêm Member → Admin vào MVP và không deploy riêng module này
trước Deploy Gate 2.

## 9. Nội dung không triển khai trước khi đóng MVP

| Không làm | Lý do |
| --- | --- |
| Refresh token/OAuth2 login | Không có trong phạm vi API hiện tại; tăng bề mặt bảo mật. |
| Payment gateway thật | MVP chỉ dùng luồng Admin xác nhận mô phỏng. |
| Module PT đầy đủ | Chỉ làm read-only expiry view cho assigned member; không làm dashboard/plan/chat PT. |
| Nutrition log chi tiết | Không nằm trong schema MVP. |
| Mobile app hoặc tối ưu mobile | Ngoài phạm vi; chỉ desktop/laptop. |
| Realtime chat, IoT, face recognition | Won't-have. |
| Microservice, Kafka/RabbitMQ, CQRS/Event Sourcing | Trái quyết định Modular Layered Monolith. |

## 10. Cảnh báo tiến độ

- Lịch mới yêu cầu trung bình **8-10 giờ làm việc tập trung mỗi ngày** và gần như không còn buffer.
- Nếu M2 chưa đóng ngày 06/08, phải cắt polish không bắt buộc để bảo vệ Deploy Gate 1 ngày 12/08.
- AI key/provider và môi trường deploy phải sẵn sàng trước ngày 18/08; không chờ đến M5/M7 mới chuẩn bị.
- Nếu trễ quá một ngày, chỉ được giảm trang trí hoặc Should-have chưa chốt; không cắt security, ownership, validation, test, Landing Page, expiry reminder hoặc luồng MVP chính.

### Trạng thái Ngày 19

- [x] `SubscriptionGuard` kiểm tra động theo `Asia/Ho_Chi_Minh`, độc lập scheduler và trả `SUB-001`.
- [x] Scheduler bulk-update `ACTIVE -> EXPIRED` theo cron môi trường, idempotent và không đổi trạng thái tài khoản.
- [x] Flyway V11 thêm `pt_member_assignments`; Admin quản lý assignment, PT chỉ đọc Member được gán.
- [x] Admin/PT expiry API và frontend dùng cùng contract 1-30 ngày, sắp xếp gần hết hạn trước.
- [x] Member hiển thị nhắc hạn tại mốc 30/5/1; mốc 0 không còn thuộc current/expiry do `endDate` exclusive.
- [x] Targeted backend/frontend và production build pass; full regression giữ cho Ngày 20.
- Feature Freeze bắt buộc từ Ngày 40 - 31/08; Ngày 41 - 01/09 dành cho Full Local QA M4+M5+M6 và Deploy Gate 2.
## Trạng thái Ngày 20 và backlog sau M3

- [x] Package theo tháng và migration V12-V13.
- [x] Member/Admin cancellation, ownership, guard, lock và error contract.
- [x] Frontend kết nối API mới, confirm/cache refresh, Việt hóa và desktop polish.
- [x] Backend 382 test, Frontend 165 test, Vite build pass.
- [x] Chạy nghiệm thu thủ công Postman và UI desktop theo kịch bản QA local trước
  khi commit backlog sau M3.
- [x] Tài liệu và Postman được đồng bộ.
- [x] Manual Postman + localhost QA trước commit/tag kế tiếp.
- [x] Flyway validate 13 migration; schema local version 13.
- [x] OpenAPI source có 29 operation; Postman collection có 55 request.

**Kết luận Ngày 20:** Full local QA M1-M3 và phần hardening cancellation đã
pass trên Backend, Frontend, Swagger, Postman và localhost. Không thêm feature
trong ngày QA. Deploy Gate 1 chuyển sang Ngày 21; chỉ sau deploy và smoke test
pass mới bắt đầu M4.

## Trạng thái Deploy Gate 1 — Ngày 21 (13/08/2026)

- [x] Cấu hình deploy Backend/Frontend/database đã được chuẩn bị trên branch
  `chore/day-21-deploy-gate-1`.
- [x] Regression local đạt 382 Backend test, 165 Frontend test và production
  build pass; evidence localhost M3 đã được lưu.
- [x] Vercel root, Render health/package/OpenAPI và CORS allowlist pass.
- [x] `VERCEL-SPA-404` đã đóng sau redeploy: truy cập trực tiếp
  `/member/profile` trả ứng dụng React và điều hướng về Login thay vì trang lỗi
  Vercel; console không có error.
- [x] Đủ điều kiện merge `main`, tạo/push tag deploy và bắt đầu M4.
- [x] Docker image build bằng Java 21, non-root user; các env example và README
  deploy đã đồng bộ với Aiven/Render/Vercel.
- [ ] Credentialed Internet regression cho Member/Admin/PT được chủ dự án hoãn;
  không nằm trong gate hạ tầng Ngày 21 sau điều chỉnh và chưa được tuyên bố pass.

**Gate status:** `PASS` ngày 13/08/2026. Root URL, deep-link SPA, Backend health,
package API, OpenAPI và CORS allowlist đều đạt smoke test.

## Trạng thái Ngày 22 — Exercise Persistence và API

- [x] `Exercise` và bốn collection metadata ánh xạ đúng schema; Flyway V14 seed
  36 bài, V15 hiệu chỉnh dữ liệu theo nguyên tắc append-only.
- [x] Public list/detail và Admin list/create/update/deactivate dùng cùng DTO,
  search/filter/page/sort ổn định; public chỉ đọc active, Admin đọc cả hai trạng thái.
- [x] Normalize/unique/race mapping dùng `EXR-002`; not-found dùng `EXR-001`;
  JWT, RBAC, `AccountStatusGuard`, `ACC-005` và `AUTH-002` giữ nguyên.
- [x] Frontend Member/PT/Admin đã kết nối Backend; Admin hiển thị inactive và
  không cho gọi soft inactive lần hai.
- [x] Targeted Backend 25/25, targeted Frontend 15/15; Flyway validate 15
  migration trên schema version 15.
- [x] Full regression bổ sung đạt 408 Backend test, 180 Frontend test và Vite
  production build pass; M4 final gate vẫn giữ đúng lịch Ngày 26.
- [x] README, API Draft, ER mapping, progress, báo cáo và Postman được đồng bộ;
  collection có 66 request, folder Ngày 22 có 11 request.
- [ ] Full M1-M4 regression vẫn thuộc Local QA Ngày 26; Ngày 22 không đóng tag M4.

**Kết luận Ngày 22:** Hoàn thành persistence/API/UI nền của Exercise Library và
đủ điều kiện chuyển Ngày 23 sang Workout Plan persistence theo kế hoạch.

### Trạng thái thực hiện Ngày 23 - 15/08/2026

Ngày 23 đã hoàn thành ba Entity Workout Plan trên schema V5, current repository
owner-scoped không N+1, API `GET /api/v1/member/workout-plans/current`, frontend
shell `/member/workout`, OpenAPI và `WRK-001`. Backend đạt 430/430 test, frontend
đạt 190/190 test và production build pass; Flyway giữ nguyên 15 migration.
Activation transaction và archive plan cũ không được đưa sớm vào Ngày 23, tiếp
tục thực hiện trong Ngày 24. Full local QA và tag M4 vẫn thuộc Ngày 26.

### Trạng thái thực hiện Ngày 24 - 16/08/2026

Ngày 24 đã hoàn thành activation transaction owner-scoped, cấu trúc DRAFT,
SubscriptionGuard, archive/flush/activate trong một transaction và UTC business
clock. Repository khóa pessimistic toàn bộ plan của Member, kết hợp `@Version`
và aggregate snapshot để bảo đảm một winner khi có hai request đồng thời; request
còn lại nhận `CON-001`. Integration test MySQL chứng minh rollback khôi phục cả
plan cũ và plan mới khi transaction thất bại sau activation.

Frontend đã nối đúng `PATCH /member/workout-plans/{id}/activate`, không gửi
`memberId`, có dialog, pending/disabled state, refresh current query và error
state theo contract. Preview DRAFT được nhận qua navigation state để sẵn sàng
nối Recommendation Ngày 25, không tạo API sớm. Regression đạt 455 Backend test,
200 Frontend test và production build pass; Flyway giữ 15 migration. Full local
QA, evidence và tag M4 vẫn thuộc Ngày 26. Backend quality gate được chạy lại bằng
lệnh chuẩn `mvnw.cmd clean test`; test-scope config import optional `.env` local
nên không cần shell nạp DB credential thủ công và không ảnh hưởng runtime deploy.

### Trạng thái thực hiện Ngày 25 - 16/08/2026

Backend đã có Exercise whitelist theo active/equipment/injury, rule-based
generator xác định được và validator dùng giới hạn BR-09A/BR-10. Kết quả chỉ là
draft nội bộ `FALLBACK_TEMPLATE`; whitelist rỗng trả unavailable, không persist
một phần và không mở Recommendation API trước M5.

Frontend đã có preview fallback desktop/laptop, hiển thị nguồn, DRAFT, lịch tập,
sets/reps/rest và thiết bị, đồng thời tái sử dụng activation dialog Ngày 24.
Fixture chỉ nằm trong test; production nhận preview qua navigation state nên
không có dữ liệu giả chạy thật. Backend targeted đạt 17/17, full 467/467;
Frontend workout đạt 24/24, full 204/204 và production build pass. Flyway giữ
15 migration, Postman không đổi vì không có endpoint mới. Ngày 26 vẫn dành riêng
cho full manual QA, evidence và tag M4.

## Kế hoạch bổ sung Notification Center sau M3

Không sửa trạng thái M1-M3. Notification phụ thuộc Auth/RBAC M1, Profile M2 và
Membership/Renewal/expiry/PT assignment M3; nền được đặt sau M4-M5 để tránh
producer tham chiếu các luồng Workout/AI chưa ổn định.

### Phân bổ ngày đã phê duyệt

| Ngày | Milestone | Phạm vi Notification | File source dự kiến | Test và gate |
|---|---|---|---|---|
| **Ngày 34 - 25/08** | M6 Dashboard/integration | Thiết kế runtime nền: migration mới sau version hiện hành, `Notification`/repository/service/controller, list/count/read/read-all; bell/dropdown/page dùng chung cho 3 layout; REST polling 45s | `backend/.../notification/**`, `frontend/src/features/notifications/**`, Admin/Member/PT layouts | Ownership, page/size/sort, count, mark idempotent, AccountStatusGuard; bell/badge/dropdown/cache/route tests. Chưa tích hợp toàn bộ producer |
| **Ngày 35 - 26/08** | M6 source completion | Chốt notification foundation và targeted tests nếu có trong phạm vi source M6 | Chốt UI foundation, component tests và build check | Không full QA, không tag; targeted pass thì bắt đầu M7 Ngày 36 |
| **Ngày 36 - 27/08** | M7 role-management + Docker | Member -> PT, audit/JWT hardening, Docker source và role contract | Admin User Management action/dialog | Targeted unit/integration/component tests |
| **Ngày 37 - 28/08** | M7 producer/scheduler | Producer Membership/Renewal/PT assignment, expiry 30/5/1/expired; Docker integration | Notification UI integration | Targeted notification tests; local module test |
| **Ngày 38 - 29/08** | M7 local QA + hardening | QA riêng Member -> PT, JWT cũ, Admin cuối, ownership/assignment; sửa lỗi; hoàn thiện notification producer/scheduler | QA role UI, Docker Compose và notification UI | Module local QA pass; chưa Full QA M4-M6 |
| **Ngày 39 - 30/08** | M7 documentation/integration | Screenshot, OpenAPI/Postman, diagram, báo cáo, slide; tích hợp toàn bộ M7 vào demo | Chốt route, evidence và presentation flow | Targeted integration pass; không deploy M4-M6 |
| **Ngày 40 - 31/08** | M7 completion + Feature Freeze | Chốt source, Docker, hardening, Member -> PT, Notification và tài liệu; backup, rehearsal | Bản final candidate sẵn sàng cho Ngày 41 | M7 hoàn thành; chưa QA/tag/deploy M4-M6 |
| **Ngày 41 - 01/09** | Full Local QA + Deploy Gate 2 | Full QA M4+M5+M6 sau M7; sửa lỗi; tag sau local pass; deploy Render/Vercel/Aiven | Full Member journey trên web deploy, Admin/PT/Member và evidence | Chỉ sau gate này mới xác nhận Deploy Gate 2 và đóng đồ án |

### Điều kiện nghiệm thu

- Chuông ở Admin/Member/PT, badge 0/1-99/99+, dropdown gần nhất và trang tất cả.
- List/count/read/read-all owner-scoped, AccountStatusGuard, transaction rõ,
  internal route allowlist và plain text.
- Event matrix File 03 đầy đủ; rollback không tạo record; expiry không duplicate.
- Không WebSocket/SSE/broker/push/email/SMS. Real-time chỉ ở backlog sau MVP.
- M6/M7 chỉ được đánh dấu hoàn thành sau test thực tế. Source M7 và module
  verification đã hoàn thành; Full Local QA M4-M6 và Deploy Gate 2 vẫn chờ Ngày 41.

### File và test đã triển khai

Backend đã có `notification/entity/Notification.java`,
`NotificationType.java`, repository, DTO, `NotificationService`,
`NotificationController`, event records/listeners và expiry producer; migration
mới lấy version kế tiếp tại thời điểm coding, không ghi cứng trong kế hoạch.
Frontend đã có `features/notifications/{api,types,components,pages}` với
`NotificationBell`, `NotificationBadge`, `NotificationDropdown`,
`NotificationList`, `NotificationItem`, `NotificationsPage`, rồi gắn vào ba
layout mà không thay đổi route protection.

Backend test bắt buộc: principal ownership; không đọc user khác; unread count;
mark-read/mark-all idempotent và owner-scoped; pagination/sort/size 1-100;
AccountStatusGuard và 401/403/404; không N+1; event approve/cancel/request/
renewal/assignment đúng recipient; rollback không tạo record; expiry 30/5/1/
expired dùng Business Clock và không duplicate.

Frontend test bắt buộc: badge 0/1-99/99+; dropdown open/close, Escape và click
ngoài; loading/error/empty/unread; mark cache; mark-all; click mark rồi navigate;
allowlist route; không render HTML; polling cleanup và không loop; role routes;
không overflow tại 1366x768, 1440x900 và 1920x1080. Integration phải chạy các
luồng approve -> Member, renewal request -> Admin, renewal result -> Member,
assignment -> PT/Member và expiry job -> đúng recipient/no duplicate.

### Cập nhật thực hiện M7 tăng tốc - Ngày 38

- Member -> PT, audit và JWT role version đã hiện thực bằng Flyway V17.
- Notification producer dùng `AFTER_COMMIT` cho subscription, renewal và PT
  assignment; scheduler phát mốc 30/5/1/expired với deduplication theo recipient.
- Targeted Backend M7 đạt 70/70; Frontend Admin + Notification đạt 68/68; Vite
  build, Flyway V17 và Docker Compose config pass.
- Full Backend 581/581, full Frontend 278/278, production build và npm production
  audit đều pass. Docker build/up/health/SPA deep-link smoke chạy lại ngày 01/09
  đều pass trên MySQL schema sạch; Backend và Nginx frontend đều chạy non-root.
- Hardening trước gate bổ sung direct Admin Dashboard, navigation Exercise theo
  role, Workout Log exercise filter, meal/recovery contract và archive giáo án;
  đã chạy lại full regression và đạt PASS. Full Newman 120 request được chủ dự án
  chấp nhận bỏ qua vì từng folder cần fixture trạng thái độc lập; các lượt Newman
  targeted đã chạy vẫn được ghi tách biệt, không gọi là full-run PASS.
- Audit cuối bổ sung UI Admin PT Assignment và Postman Admin Package CRUD, đưa
  collection lên 120 request; schema draft/ERD được đồng bộ 29 bảng V1-V17.
- Render deployment tiếp tục dùng cấu hình thủ công qua Dashboard; không tạo
  `render.yaml` vì đây không phải điều kiện bắt buộc của Deploy Gate 2.
