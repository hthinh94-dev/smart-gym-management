# Smart Gym Management

Smart Gym Management là hệ thống quản lý phòng gym tích hợp trí tuệ nhân tạo (AI) hỗ trợ đề xuất lịch tập luyện và chế độ dinh dưỡng cá nhân hóa theo từng hội viên. Hệ thống được thiết kế theo kiến trúc phân lớp hướng module (Modular Layered Monolith), đảm bảo quy trình vận hành khép kín và an toàn dữ liệu giữa Ban quản trị (Administrator), Huấn luyện viên cá nhân (Personal Trainer - PT) và Hội viên (Member).

Trong hệ thống, **AI chỉ đóng vai trò là công cụ hỗ trợ đề xuất (Recommendation Assistant)**. Tầng Backend giữ quyền kiểm soát tối cao và chịu trách nhiệm toàn bộ về:
- Tính toán định lượng các chỉ số thể trạng và dinh dưỡng (BMI, BMR, TDEE, tổng lượng calo mục tiêu, tỷ lệ phân bổ macros: Protein, Carbohydrate, Fat).
- Kiểm duyệt tính hợp lệ và an toàn của bài tập thông qua cơ chế Whitelist từ thư viện bài tập gốc đã được kích hoạt.
- Hậu kiểm giới hạn an toàn bài tập (số hiệp, số lần lặp, thời gian nghỉ, chỉ số cảm nhận lực RPE theo thang Borg).
- Kiểm soát quyền sở hữu dữ liệu người dùng (Principal Ownership) và thực thi các quy tắc nghiệp vụ hệ thống.

---

## 1. Phạm vi các mốc phát triển (Milestone M1 - M7)

Quá trình phát triển hệ thống được thực hiện theo phương pháp cuốn chiếu qua 7 mốc nghiệp vụ (M1 - M7):

| Milestone | Tên phân hệ / Trọng tâm | Phạm vi kỹ thuật & Nghiệp vụ |
| :--- | :--- | :--- |
| **M1** | **Authentication, Security & Account Guard** | Xác thực JWT stateless, mã hóa mật khẩu bằng BCrypt (strength 12), phân quyền RBAC (`ROLE_ADMIN`, `ROLE_MEMBER`, `ROLE_PT`), bảo vệ trạng thái tài khoản bằng `AccountStatusGuard` (`ACTIVE`, `LOCKED`, `DISABLED`), giao diện đăng ký/đăng nhập và quản lý người dùng phía Admin. |
| **M2** | **Member Profile, Calculator & Body Progress** | Quản lý hồ sơ thể trạng cá nhân (chiều cao, cân nặng ban đầu, mục tiêu thể hình, hạn chế vận động, dị ứng thực phẩm); công thức tính tự động BMI, BMR, TDEE, calo và macros; ghi nhận lịch sử chỉ số cơ thể (Body Progress: cân nặng, khối lượng cơ/mỡ) với cơ chế atomic upsert theo ngày. |
| **M3** | **Membership, Subscription & PT Assignment** | Danh mục gói tập công khai; quy trình đăng ký gói tập và gia hạn gói tập; Admin duyệt, từ chối và hủy gói với pessimistic lock; tính thời hạn gói tập theo tháng (`durationMonths`); `SubscriptionGuard` kiểm tra hiệu lực gói tập động; phân công PT cho Member; scheduler đồng bộ gói quá hạn sang `EXPIRED`. |
| **M4** | **Exercise Library & Workout Plan Core** | Thư viện bài tập chuẩn (36 bài tập gốc gieo mầm qua migration V14/V15) với bộ lọc đa chiều (nhóm cơ, thiết bị, độ khó); cấu trúc giáo án tập luyện đa tầng (`WorkoutPlan` -> `WorkoutDay` -> `WorkoutPlanExercise`); API xem giáo án hiện hành; vòng đời giáo án (`DRAFT`, `ACTIVE`, `ARCHIVED`). |
| **M5** | **AI Recommendation & Resilience Fallback** | Tích hợp Google Gemini API (REST `generateContent`) thông qua prompt đã làm sạch dữ liệu; thẩm định cấu hình phản hồi JSON Schema nghiêm ngặt; cơ chế dự phòng nội bộ (`FALLBACK_TEMPLATE`) khi AI lỗi hoặc timeout; lưu giáo án ở trạng thái `DRAFT` và quy trình kích hoạt giáo án sang `ACTIVE`. |
| **M6** | **Workout Log, Analytics & Statistics** | Ghi nhật ký tập luyện thực tế cho từng bài tập theo ngày (sets, reps, weight, RPE thực tế 1-10); phân tích tần suất tập luyện theo tuần ISO; bảng tổng quan quản trị (Admin Dashboard) tổng hợp số lượng hội viên, gói tập hoạt động, yêu cầu chờ duyệt và tổng doanh số gói tập mô phỏng. |
| **M7** | **PT Transition, Notification, Docker & Hardening** | Chuyển đổi vai trò Member thành PT (`ROLE_PT`) kèm cơ chế tăng `role_version` vô hiệu hóa token cũ; trung tâm thông báo (Notification Center) hoạt động theo cơ chế REST polling với sự kiện sau commit (`AFTER_COMMIT`) và scheduler nhắc hạn gói (30/5/1 ngày); đóng gói Docker Compose và hoàn thiện kiểm thử hồi quy. |

### Hiện trạng kiểm thử và xác nhận thực tế

Căn cứ theo tài liệu tiến độ [06-weekly-progress.md](./docs/06-weekly-progress.md) và cấu hình mã nguồn hiện tại:
- **Backend Test Suite:** Đạt **581/581** test tự động thực thi thành công qua Maven Wrapper.
- **Frontend Test Suite:** Đạt **278/278** test tự động thực thi thành công qua Vitest và Testing Library; lệnh build production bằng Vite đạt trạng thái thành công.
- **Cơ sở dữ liệu:** Gồm **17 bản ghi Flyway migration** (từ V1 đến V17) được áp dụng và kiểm tra tính toàn vẹn (validate) thành công trên MySQL 8.
- **Postman API Collection:** Bộ sưu tập gồm **120 requests** bao phủ toàn bộ các nhóm API từ M1 đến M7. Kiểm thử Newman tự động từng phần (targeted) đã xác nhận các luồng cốt lõi; việc chạy toàn bộ 120 requests yêu cầu chuẩn bị dữ liệu fixture độc lập trên môi trường kiểm thử chuyên biệt.

---

## 2. Tác nhân và Phân quyền hệ thống (Actors & Permissions)

Hệ thống áp dụng mô hình kiểm soát quyền truy cập dựa trên vai trò (Role-Based Access Control - RBAC):

```text
                  +-----------------------+
                  |    Anonymous Guest    | (Chưa xác thực, xem Landing Page & Packages)
                  +-----------+-----------+
                              | Đăng ký tài khoản
                              v
                  +-----------------------+
                  |      ROLE_MEMBER      | (Hội viên: Profile, Subscriptions, AI Plan, Logs)
                  +-----------+-----------+
                              | Admin chuyển vai trò (M7 Role Transition)
                              v
                  +-----------------------+
                  |        ROLE_PT        | (Huấn luyện viên: Theo dõi hạn gói Member được giao)
                  +-----------------------+

                  +-----------------------+
                  |       ROLE_ADMIN      | (Quản trị viên: Quản trị hệ thống, duyệt gói, CRUD)
                  +-----------------------+

                  +-----------------------+
                  |  Gemini AI Provider   | (Dịch vụ bên thứ ba: Đề xuất lịch tập & bữa ăn)
                  +-----------------------+
```

### Chi tiết các tác nhân

1. **Khách vãng lai (Anonymous Guest):**
   - Là người dùng chưa đăng nhập vào hệ thống.
   - **Lưu ý quan trọng:** Hệ thống **không có `ROLE_GUEST`** trong cơ sở dữ liệu. Đây là trạng thái chưa xác thực (Unauthenticated).
   - Quyền hạn: Xem trang giới thiệu (Landing Page), xem danh mục gói tập công khai đang ở trạng thái kích hoạt, thực hiện đăng ký tài khoản mới (`POST /api/v1/auth/register`).

2. **Hội viên (Member - `ROLE_MEMBER`):**
   - Là tài khoản mặc định được cấp sau khi đăng ký thành công.
   - Quyền hạn: Quản lý hồ sơ thể chất cá nhân; xem các chỉ số tính toán tự động; ghi nhật ký chỉ số cơ thể; đăng ký mua mới hoặc gia hạn gói tập; hủy yêu cầu gói tập khi còn chờ duyệt (`PENDING`); yêu cầu AI tạo lộ trình tập luyện và dinh dưỡng; xem trước, kích hoạt hoặc lưu trữ giáo án; ghi chép nhật ký tập luyện thực tế; theo dõi biểu đồ tiến độ cá nhân; nhận thông báo liên quan đến tài khoản.
   - **Ràng buộc sở hữu (Principal Ownership):** Member chỉ được phép truy xuất, sửa đổi và xem dữ liệu thuộc quyền sở hữu của chính mình.

3. **Huấn luyện viên cá nhân (Personal Trainer - `ROLE_PT`):**
   - Được chuyển đổi từ tài khoản Member đang hoạt động bởi Quản trị viên (`PATCH /api/v1/admin/users/{id}/role`).
   - **Phạm vi trong hệ thống:** PT được triển khai theo phạm vi nghiệp vụ tinh gọn, **không phải là một phân hệ quản lý đầy đủ** (không hỗ trợ tạo giáo án thủ công độc lập, không có tính năng chat thời gian thực, không có quản lý chấm công).
   - Quyền hạn: Đăng nhập vào khu vực dành cho PT; xem danh sách các gói tập sắp hết hạn (trong cửa sổ 1-30 ngày) của đúng các hội viên được phân công phụ trách; xem thư viện bài tập công khai; nhận thông báo khi được phân công hội viên mới hoặc khi gói tập của hội viên sắp hết hạn.

4. **Quản trị viên (Administrator - `ROLE_ADMIN`):**
   - Là người chịu trách nhiệm vận hành hệ thống.
   - Quyền hạn: Xem danh sách tài khoản người dùng, tìm kiếm, lọc và thực hiện khóa (`LOCK`) hoặc mở khóa (`UNLOCK`) tài khoản; chuyển đổi vai trò Member thành PT; quản lý danh mục gói tập (thêm, sửa, ngưng kích hoạt); phê duyệt, hủy yêu cầu đăng ký hoặc gia hạn gói tập; hủy gói tập đang hoạt động; phân công hoặc ngừng phân công hội viên cho PT; quản lý thư viện bài tập gốc (thêm, sửa, ngưng kích hoạt); xem bảng điều khiển thống kê vận hành.

5. **Nhà cung cấp trí tuệ nhân tạo (Gemini AI Provider):**
   - Là dịch vụ bên thứ ba (Google Generative AI REST API).
   - **Ràng buộc an toàn:** Gemini AI **tuyệt đối không có quyền truy cập trực tiếp vào Cơ sở dữ liệu**. Toàn bộ dữ liệu đầu vào gửi tới AI được lọc bỏ thông tin nhạy cảm và tổng hợp bởi tầng Backend. Kết quả từ AI được kiểm duyệt nghiêm ngặt trước khi lưu trữ.

---

## 3. Các tính năng chính và Trạng thái nghiệp vụ

### Nhóm chức năng cốt lõi

- **Authentication & Account:** Đăng ký tài khoản mới; đăng nhập nhận mã thông báo JWT; lấy thông tin phiên làm việc hiện tại (`/users/me`); đăng xuất phía client; quản trị viên khóa/mở khóa tài khoản; chuyển đổi vai trò hội viên thành PT kèm kiểm soát phiên bản vai trò (`role_version`).
- **Profile & Body Progress:** Cập nhật thông tin thể chất (chiều cao, cân nặng, tỷ lệ mỡ, mục tiêu, mức độ hoạt động, bệnh lý/hạn chế vận động, dị ứng thực phẩm); Backend tự động tính BMI, BMR, TDEE, lượng calo và macros mục tiêu; ghi nhận số đo cơ thể theo từng ngày với cơ chế chống trùng lặp ngày và chặn ngày tương lai.
- **Membership & Subscription:** Xem danh mục gói tập kích hoạt; gửi yêu cầu đăng ký gói tập mới; gửi yêu cầu gia hạn gói tập; hội viên hủy yêu cầu khi còn chờ xử lý; quản trị viên xét duyệt hoặc từ chối yêu cầu; tính toán thời hạn gói tập chính xác theo tháng (`durationMonths`, từ 1 đến 36 tháng); bảo vệ tài nguyên yêu cầu gói tập hoạt động thông qua `SubscriptionGuard`.
- **Exercise Library:** Danh mục 36 bài tập thể hình chuẩn hóa; tìm kiếm theo từ khóa; lọc theo nhóm cơ chính, nhóm cơ phụ, phân loại bài tập, trang thiết bị yêu cầu và cấp độ khó; quản trị viên thêm mới, cập nhật và ngưng kích hoạt bài tập (soft deactivation).
- **Workout Plan:** Quản lý giáo án tập luyện phân chia theo từng ngày và từng bài tập (số hiệp, số lần lặp, mức tạ gợi ý, thời gian nghỉ, chỉ số RPE dự kiến); kích hoạt giáo án dự thảo thành giáo án chính thức (tự động lưu trữ giáo án cũ đang chạy); hội viên cập nhật thông số bài tập an toàn; lưu trữ giáo án không còn sử dụng.
- **AI Recommendation:** Tạo đề xuất giáo án và chế độ dinh dưỡng cá nhân hóa qua Google Gemini; cơ chế kiểm tra tính hợp lệ của bài tập theo danh sách cho phép (Whitelist); tự động chuyển đổi sang giáo án mẫu nội bộ (`FALLBACK_TEMPLATE`) khi AI mất kết nối hoặc phản hồi sai định dạng; lưu giáo án dưới dạng bản nháp để hội viên duyệt trước khi kích hoạt.
- **Workout Log & Analytics:** Ghi nhận kết quả tập luyện thực tế sau mỗi buổi tập (số hiệp thực tế, số lần lặp thực tế, mức tạ đã nâng, chỉ số RPE thực tế theo thang 1-10, ghi chú); xem lịch sử tập luyện có bộ lọc theo bài tập và khoảng thời gian; thống kê tần suất tập luyện theo từng tuần trong năm (ISO Week).
- **Admin Dashboard:** Cung cấp số liệu tổng quan về tình hình vận hành phòng gym: tổng số lượng tài khoản hội viên, số lượng gói tập đang có hiệu lực, số lượng yêu cầu đăng ký/gia hạn chờ phê duyệt, tổng giá trị gói tập đã xác nhận mô phỏng.
- **Notification Center:** Chuông thông báo hiển thị số lượng tin chưa đọc; danh sách thông báo phân trang; đánh dấu đã đọc hoặc đọc tất cả; tự động phát sinh thông báo sau khi giao dịch cơ sở dữ liệu hoàn tất thành công (`AFTER_COMMIT`) cho các sự kiện duyệt gói, hủy gói, phân công PT; scheduler tự động quét và gửi cảnh báo hết hạn gói tập trước 30 ngày, 5 ngày, 1 ngày và khi gói chính thức hết hạn; cơ chế khóa chống trùng lặp tin (`deduplication_key`).
- **PT Assignment & Expiry:** Quản trị viên phân công hội viên cho PT phụ trách; hủy phân công; PT theo dõi danh sách các hội viên được phân công có gói tập sắp hết hạn trong vòng 1 đến 30 ngày; tiến trình nền tự động chuyển trạng thái gói tập sang hết hiệu lực mà không khóa tài khoản hội viên.

### Trạng thái nghiệp vụ chuẩn hóa trong hệ thống

Hệ thống quản lý trạng thái đồng bộ xuyên suốt từ Database, JPA Entity, Business Policy đến Frontend:

```text
1. Trạng thái tài khoản (Account Status):
   [ACTIVE] ------------> [LOCKED] ------------> [DISABLED]
   (Hoạt động bình thường)  (Bị Admin tạm khóa)   (Vô hiệu hóa vĩnh viễn)

2. Trạng thái gói tập hội viên (Subscription Status):
   [PENDING] -----------> [ACTIVE] ------------> [EXPIRED]
   (Chờ Admin duyệt)        (Đang có hiệu lực)     (Đã hết thời hạn sử dụng)
      |                       |
      +---> [CANCELLED] <-----+ (Bị hủy bởi Member khi PENDING hoặc bởi Admin)

3. Trạng thái yêu cầu gia hạn (Renewal Request Status):
   [PENDING] -----------> [PROCESSED]
   (Chờ xử lý)              (Đã duyệt cộng dồn ngày kết thúc)
      |
      +---> [CANCELLED] (Bị hủy bởi Member khi PENDING hoặc bởi Admin)

4. Vòng đời giáo án tập luyện (Workout Plan Lifecycle):
   [DRAFT] -------------> [ACTIVE] ------------> [ARCHIVED]
   (Bản nháp do AI tạo)     (Giáo án đang áp dụng) (Đã lưu trữ khi kích hoạt plan mới)
```

---

## 4. Kiến trúc hệ thống (System Architecture)

Dự án được xây dựng theo mô hình **Modular Layered Monolith**, bảo đảm tính module hóa cao, dễ dàng kiểm thử và bảo trì:

```text
+-------------------------------------------------------------------------------+
|                             CLIENT APPLICATION                                |
|          React 19 + TypeScript + Vite (SPA) / Nginx Web Server               |
+---------------------------------------+---------------------------------------+
                                        | HTTPS / REST API (/api/v1)
                                        | JSON Web Token (Bearer Auth)
                                        v
+-------------------------------------------------------------------------------+
|                       BACKEND APPLICATION (Spring Boot 3)                     |
|                                                                               |
|  +--------------------+   +---------------------+   +---------------------+   |
|  |     API Layer      |-->|    Service Layer    |-->|  Persistence Layer  |   |
|  |  (REST Controllers)|   |  (Business & Policy)|   |  (Spring Data JPA)  |   |
|  +--------------------+   +---------------------+   +---------------------+   |
|            |                         |                         |              |
|            v                         v                         v              |
|  [Security Filter Chain]     [Subscription Guard]     [Resilience4j Circuit]  |
|  [JWT Token Validator ]     [Account Status Guard]    [Gemini REST Adapter ]  |
+---------------------------------------+---------------------------------------+
                                        | JDBC Connection Pool (HikariCP)
                                        v
+-------------------------------------------------------------------------------+
|                           DATABASE & DATA STORAGE                             |
|             MySQL 8 (InnoDB Engine) / Flyway Migration Engine                 |
+-------------------------------------------------------------------------------+
```

### Các nguyên tắc thiết kế kiến trúc chính:
- **Tầng Controller:** Chỉ đóng vai trò tiếp nhận HTTP request, ánh xạ DTO (Data Transfer Object), gọi Bean Validation và trả về định dạng chuẩn (`ApiResponse`, `ErrorResponse`, `PageResponse`). Controller không chứa logic nghiệp vụ và không trực tiếp truy xuất Repository.
- **Tầng Service & Policy:** Quản lý logic nghiệp vụ và ranh giới giao dịch (`@Transactional`). Các kiểm tra bảo mật chuyên sâu như trạng thái tài khoản (`AccountStatusGuard`) và thời hạn gói tập (`SubscriptionGuard`) được thực thi độc lập tại đây.
- **Tầng Repository:** Sử dụng Spring Data JPA và Hibernate để tương tác với MySQL. Cơ sở dữ liệu áp dụng nguyên tắc toàn vẹn tham chiếu, ràng buộc khóa ngoại, chỉ mục tìm kiếm và khóa bi quan (`Pessimistic Lock`) cho các giao dịch cần kiểm soát tương tranh.
- **Quản lý Schema:** Flyway là nguồn kiểm soát phiên bản schema duy nhất khi ứng dụng chạy. Schema vật lý được tự động nâng cấp đồng bộ thông qua các file migration có tiền tố `V1` đến `V17`.
- **Cơ chế thông báo:** Được triển khai dựa trên bảng dữ liệu vật lý `notifications` và kỹ thuật gọi định kỳ REST Polling (chu kỳ 45 giây) từ giao diện người dùng kèm cơ chế kích hoạt lại khi cửa sổ trình duyệt lấy lại tiêu điểm (focus). Hệ thống không sử dụng WebSocket, SSE hay các hệ thống Message Broker phức tạp (Kafka, RabbitMQ) nhằm tối ưu độ phức tạp cho đồ án.

---

## 5. Bảng công nghệ sử dụng (Technology Stack)

Toàn bộ phiên bản công nghệ được đối chiếu chính xác từ [backend/pom.xml](./backend/pom.xml), [frontend/package.json](./frontend/package.json) và cấu hình Docker thực tế:

| Phân nhóm | Công nghệ | Phiên bản | Vai trò & Mục đích sử dụng |
| :--- | :--- | :--- | :--- |
| **Backend Runtime** | Java | 21 | Ngôn ngữ lập trình chính, khóa compiler ở Java Release 21 |
| **Framework** | Spring Boot | 3.4.3 | Nền tảng phát triển ứng dụng Backend |
| **Build Tool** | Apache Maven | Maven Wrapper | Quản lý phụ thuộc và quy trình đóng gói Backend |
| **Web & REST** | Spring Web (MVC) | 3.4.3 | Xây dựng hệ thống RESTful API với tiền tố `/api/v1` |
| **API Documentation**| SpringDoc OpenAPI | 2.8.8 | Tự động sinh tài liệu Swagger UI và OpenAPI Specification |
| **Data Access** | Spring Data JPA / Hibernate | 3.4.3 | Tương tác cơ sở dữ liệu quan hệ theo chuẩn ORM |
| **Database Migration**| Flyway Core & Flyway MySQL | 10.x / 3.4.3 | Quản lý và thực thi các bản cập nhật lược đồ CSDL tự động |
| **Database Driver** | MySQL Connector/J | 9.1.0 | Trình điều khiển kết nối ứng dụng Spring Boot với MySQL |
| **Validation** | Spring Boot Validation | 3.4.3 | Kiểm tra ràng buộc dữ liệu đầu vào (Hibernate Validator) |
| **Security** | Spring Security | 3.4.3 | Kiểm soát xác thực, bảo mật tầng web và phân quyền RBAC |
| **Token Handling** | JJWT (Java JWT) | 0.12.6 | Tạo, giải mã và xác thực chữ ký số JSON Web Token |
| **Fault Tolerance** | Resilience4j | 2.3.0 | Circuit Breaker và TimeLimiter bảo vệ kết nối khi gọi AI |
| **JSON Schema** | Networknt Schema Validator| 1.5.6 | Thẩm định cấu trúc dữ liệu JSON trả về từ mô hình AI |
| **Boilerplate** | Project Lombok | 1.18.36 | Tự động sinh Getter, Setter, Builder và Constructor |
| **Testing Backend** | JUnit 5 & Mockito | 5.11.4 / 5.14.2| Kiểm thử đơn vị (Unit Test) và kiểm thử tích hợp API |
| **Frontend Core** | React | 19.2.8 | Thư viện xây dựng giao diện người dùng dạng Single Page App |
| **Language** | TypeScript | 5.9.3 | Ngôn ngữ lập trình kiểm soát kiểu tĩnh cho Frontend |
| **Build & Tooling** | Vite | 8.1.5 | Công cụ đóng gói mã nguồn và môi trường phát triển cục bộ |
| **Routing** | React Router DOM | 7.18.3 | Quản lý định tuyến trang, bảo vệ Route theo phiên và vai trò |
| **State & Fetching**| TanStack React Query | 5.101.4 | Đồng bộ dữ liệu máy chủ, quản lý bộ nhớ đệm và polling |
| **Form Handling** | React Hook Form | 7.83.0 | Quản lý trạng thái biểu mẫu hiệu năng cao |
| **Validation Client**| Zod | 4.4.3 | Khai báo và thẩm định cấu trúc dữ liệu phía Client |
| **HTTP Client** | Axios | 1.18.1 | Thư viện gửi HTTP Request có tích hợp interceptor gắn JWT |
| **Testing Frontend**| Vitest & Testing Library | 4.1.10 / 16.3.2| Kiểm thử giao diện và kiểm tra tương tác thành phần React |
| **Database Server** | MySQL | 8.4 (Docker) / 8.x | Hệ quản trị cơ sở dữ liệu quan hệ lưu trữ dữ liệu chính |
| **Containerization**| Docker & Docker Compose | Compose V2 | Đóng gói và chạy môi trường giả lập đa container |

---

## 6. Cấu trúc thư mục Repository

Cấu trúc tổ chức mã nguồn và tài liệu trong kho lưu trữ:

```text
smart-gym-management/
├── backend/                 # Ứng dụng Spring Boot API, cấu hình Flyway migration và test suite
│   ├── src/main/java/       # Mã nguồn Java (Controller, Service, Repository, Entity, Security)
│   ├── src/main/resources/  # Cấu hình application.yml, schema JSON AI và migration Flyway (db/migration)
│   ├── src/test/            # Test suite tự động (Unit Test, Integration Test)
│   ├── Dockerfile           # Đóng gói Backend multi-stage build sử dụng Eclipse Temurin 21 JRE
│   ├── mvnw.cmd / mvnw      # Maven Wrapper cho môi trường Windows và Linux/macOS
│   └── pom.xml              # Khai báo phụ thuộc Maven và cấu hình build plugin
├── frontend/                # Ứng dụng React Single Page Application (SPA)
│   ├── src/                 # Mã nguồn React + TypeScript (components, features, layouts, pages)
│   ├── nginx.conf           # Cấu hình máy chủ web Nginx phục vụ SPA và điều hướng deep-link
│   ├── Dockerfile           # Đóng gói Frontend multi-stage build với Nginx unprivileged
│   ├── package.json         # Danh mục thư viện phụ thuộc và kịch bản npm
│   └── vite.config.ts       # Cấu hình máy chủ Vite dev server và cấu hình kiểm thử Vitest
├── docs/                    # Hồ sơ tài liệu kỹ thuật, đặc tả nghiệp vụ và báo cáo tiến độ đồ án
│   ├── 01-project-overview.md              # Tổng quan dự án và bài toán
│   ├── 02-mvp-scope.md                     # Phạm vi sản phẩm khả dụng tối thiểu (MoSCoW)
│   ├── 03-functional-requirements.md       # Yêu cầu chức năng và luồng AI Hybrid
│   ├── 04-non-functional-requirements.md   # Yêu cầu phi chức năng (hiệu năng, an toàn, Docker)
│   ├── 05-business-rules.md                # 28 quy tắc nghiệp vụ và danh mục mã lỗi chuẩn
│   ├── 06-weekly-progress.md               # Nhật ký tiến độ chi tiết và kết quả kiểm thử qua các ngày
│   ├── 07-actors-and-roles.md              # Đặc tả các vai trò và ma trận phân quyền
│   ├── 08-functional-requirements-detail.md# Đặc tả chi tiết 44 yêu cầu chức năng (FR-01 đến FR-44)
│   ├── 09-use-case-specification.md        # Đặc tả 10 Use Case trọng tâm và tiêu chí nghiệm thu BDD
│   ├── 10-api-draft.md                     # Bản thiết kế chi tiết hợp đồng REST API
│   ├── 11-database-design.md               # Thiết kế cơ sở dữ liệu vật lý và ràng buộc
│   ├── 12-entity-relationship-mapping.md   # Ánh xạ thực thể quan hệ sang JPA/Hibernate
│   ├── 13-architecture-decision.md         # Quyết định kiến trúc hệ thống và quy ước triển khai
│   ├── 14-implementation-plan.md           # Kế hoạch thực thi chi tiết từ M1 đến M7
│   ├── 15-diagram-specification.md         # Danh mục đặc tả và mã nguồn các sơ đồ PlantUML/Mermaid
│   └── graduation-report-draft.md          # Bản thảo báo cáo tổng kết đồ án tốt nghiệp
├── database/                # Tài liệu cơ sở dữ liệu bổ trợ
│   └── schema-draft.sql     # Bản DDL thiết kế tham khảo (không dùng để chạy trực tiếp lúc runtime)
├── diagrams/                # Sơ đồ kiến trúc Mermaid (.mmd) và PlantUML (.puml)
│   └── erd-gym-management.mmd # Sơ đồ quan hệ thực thể mức thiết kế
├── postman/                 # Bộ sưu tập kiểm thử API Postman
│   └── Smart-Gym.postman_collection.json # 120 requests kiểm thử phân theo từng mốc phát triển
├── scripts/                 # Kịch bản PowerShell tiện ích vận hành
│   ├── export-demo-database.ps1 # Kịch bản xuất dữ liệu từ MySQL container ra file dump
│   └── import-demo-database.ps1 # Kịch bản nhập dữ liệu từ file dump vào MySQL container
├── docker-compose.yml       # Cấu hình chạy toàn bộ hệ thống gồm MySQL 8.4, Backend và Frontend
├── .env.example             # Mẫu khai báo các biến môi trường cho ứng dụng
└── README.md                # Tài liệu hướng dẫn chuẩn cho toàn bộ dự án
```

### Lưu ý quan trọng về mã nguồn và tệp tin:
- File `.env` chứa thông tin cấu hình môi trường cục bộ và **tuyệt đối không được commit** vào hệ thống Git (đã được cấu hình trong `.gitignore`).
- Các thư mục sinh tự động trong quá trình biên dịch như `backend/target/`, `frontend/dist/`, `node_modules/`, file log và khóa bí mật không được phép đưa lên Git.
- **Flyway migration (`backend/src/main/resources/db/migration/`) là nguồn thực thi schema duy nhất** khi ứng dụng hoạt động. Các tệp trong `database/` và `diagrams/` chỉ phục vụ mục đích thiết kế, tài liệu hóa và đối chiếu.

---

## 7. Yêu cầu môi trường cài đặt

Trước khi tiến hành cài đặt và khởi chạy dự án, máy tính cần đáp ứng các công cụ sau:

- **Git:** Phiên bản 2.30 trở lên để sao chép mã nguồn.
- **Java Development Kit (JDK):** JDK 21 (khuyến nghị OpenJDK 21 hoặc Eclipse Temurin 21). Trình biên dịch của dự án được cấu hình cố định ở phiên bản Java 21.
- **Node.js & npm:** Node.js phiên bản LTS (từ v20 trở lên) và npm phiên bản 10 trở lên.
- **MySQL Database Server:** Phiên bản 8.0 trở lên (nếu chọn phương án chạy trực tiếp trên máy không thông qua Docker).
- **Docker & Docker Compose:** Docker Desktop (Windows/macOS) hoặc Docker Engine kết hợp Docker Compose Plugin V2 (nếu chọn phương án chạy container).

> **Lưu ý bảo mật:** Tuyệt đối không gửi hoặc cung cấp các khóa bảo mật, mật khẩu hoặc JWT secret vào các kênh trao đổi công khai hay gửi vào cửa sổ chat.

---

## 8. Cấu hình biến môi trường (Environment Variables)

Hệ thống quản lý cấu hình thông qua tệp `.env`. Tại thư mục gốc của dự án, tạo tệp cấu hình từ mẫu:

```powershell
Copy-Item .env.example .env
```

Nếu sử dụng môi trường Linux/macOS hoặc Bash:

```bash
cp .env.example .env
```

### Danh mục các biến cấu hình:

| Tên biến | Bắt buộc | Giá trị mặc định gợi ý | Mô tả mục đích sử dụng |
| :--- | :---: | :--- | :--- |
| `PORT` | Không | `8080` | Cổng lắng nghe của ứng dụng Spring Boot Backend |
| `DB_HOST` | Không | `localhost` (local) / `mysql` (docker) | Địa chỉ máy chủ cơ sở dữ liệu MySQL |
| `DB_PORT` | Không | `3306` | Cổng kết nối dịch vụ MySQL |
| `DB_NAME` | Không | `smart_gym_management` | Tên cơ sở dữ liệu lưu trữ |
| `DB_USER` | **Có** | *Tài khoản MySQL local* | Tên tài khoản kết nối cơ sở dữ liệu |
| `DB_PASSWORD` | **Có** | *Mật khẩu MySQL local* | Mật khẩu tài khoản kết nối cơ sở dữ liệu |
| `MYSQL_ROOT_PASSWORD`| Khi dùng Docker | *Mật khẩu root tự đặt* | Mật khẩu tài khoản `root` chỉ dùng bên trong MySQL container |
| `MYSQL_HOST_PORT` | Không | `3307` | Cổng MySQL publish ra máy chủ host khi chạy Docker |
| `DB_URL` | Không | *(Tự động ghép từ các biến trên)* | Cho phép ghi đè toàn bộ chuỗi JDBC URL nếu kết nối Cloud DB |
| `JWT_SECRET` | **Có** | *Chuỗi ngẫu nhiên tối thiểu 32 bytes* | Khóa bí mật dùng để ký và xác thực JSON Web Token |
| `JWT_ACCESS_TOKEN_EXPIRATION_MS` | Không | `3600000` (1 giờ) | Thời gian tồn tại của mã truy cập JWT tính bằng mili-giây |
| `SUBSCRIPTION_EXPIRATION_CRON` | Không | `0 5 0 * * *` | Biểu thức Cron kiểm tra hết hạn gói hằng ngày (00:05 sáng) |
| `CORS_ALLOWED_ORIGINS` | Không | `http://localhost:5173,http://localhost:8081` | Danh sách tên miền được phép gọi API (phân tách bởi dấu phẩy) |
| `AI_PROVIDER_ENABLED` | Không | `false` | Bật/tắt kết nối tới dịch vụ AI bên ngoài (`true`/`false`) |
| `AI_PROVIDER` | Không | `disabled` | Định danh nhà cung cấp AI (`disabled` hoặc `gemini`) |
| `GEMINI_BASE_URL` | Không | `https://generativelanguage.googleapis.com/v1beta/models` | Địa chỉ Endpoint gọi REST API của Google Gemini |
| `GEMINI_MODEL` | Không | `gemini-3.5-flash-lite` | Tên mô hình AI được sử dụng để tối ưu tốc độ xử lý |
| `GEMINI_API_KEY` | Khi bật AI | *API Key từ Google AI Studio* | Khóa truy cập Google Gemini REST API |
| `AI_TIMEOUT_MS` | Không | `25000` (25 giây) | Thời gian chờ tối đa cho một yêu cầu gọi AI |
| `AI_MAX_RETRIES` | Không | `2` | Số lần thử lại tối đa khi yêu cầu AI gặp sự cố kết nối |
| `VITE_API_BASE_URL` | Không | `http://localhost:8080/api/v1` | Địa chỉ gốc của Backend API mà Frontend gọi tới |

### Cơ chế hoạt động của các biến cấu hình:
1. **Chế độ hoạt động của AI:** Khi cấu hình `AI_PROVIDER_ENABLED=false` và `AI_PROVIDER=disabled`, hệ thống hoàn toàn độc lập và sử dụng thuật toán nội bộ dựa trên tập mẫu (`FALLBACK_TEMPLATE`). Điều này giúp kiểm thử đầy đủ toàn bộ luồng nghiệp vụ mà không cần đăng ký API Key. Khi cấu hình `true`, hệ thống sẽ gọi trực tiếp mô hình Gemini qua REST API và tự động chuyển sang fallback nếu gặp sự cố.
2. **Cấu hình Frontend API:** Khi chạy Frontend ở chế độ dev trên máy tính cá nhân, ứng dụng kết nối tới `http://localhost:8080/api/v1`. Khi chạy thông qua Docker Compose, Frontend được dựng thông qua tham số `build.args` và trình duyệt sẽ gọi tới cổng `8080` của Backend đã publish trên máy host.

---

## 9. Hướng dẫn chạy cục bộ không sử dụng Docker (Local Development)

Phương án này phù hợp cho việc phát triển tính năng, sửa lỗi và chạy kiểm thử tự động trực tiếp trên IDE.

### Bước 1: Khởi động Cơ sở dữ liệu
- Đảm bảo dịch vụ MySQL Server trên máy tính đang chạy tại cổng `3306`.
- Tạo cơ sở dữ liệu trống có tên `smart_gym_management` với bảng mã UTF-8:
  ```sql
  CREATE DATABASE smart_gym_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
  ```
- Cập nhật thông tin `DB_USER` và `DB_PASSWORD` chính xác trong file `.env`.

### Bước 2: Khởi động Backend (Spring Boot)
Mở một cửa sổ dòng lệnh (Terminal/PowerShell) tại thư mục gốc của dự án:

```powershell
# Chuyển vào thư mục backend
cd backend

# Chạy kiểm thử tự động (Unit test và Integration test)
.\mvnw.cmd clean test

# Khởi chạy ứng dụng Spring Boot
.\mvnw.cmd spring-boot:run
```

*(Trên môi trường Linux/macOS, thay `.\mvnw.cmd` bằng `./mvnw`)*

Sau khi khởi động thành công:
- **Địa chỉ ứng dụng:** `http://localhost:8080`
- **Kiểm tra trạng thái sức khỏe:** `http://localhost:8080/actuator/health`
- **Tài liệu Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **Tài liệu OpenAPI Spec:** `http://localhost:8080/v3/api-docs`
- **Lưu ý về Flyway:** Khi ứng dụng bắt đầu khởi chạy, Flyway sẽ tự động kiểm tra và áp dụng tuần tự 17 migration từ `V1` đến `V17`. Bạn không cần chạy các file SQL thủ công.

### Bước 3: Khởi động Frontend (Vite + React)
Mở một cửa sổ Terminal thứ hai tại thư mục gốc của dự án:

```powershell
# Chuyển vào thư mục frontend
cd frontend

# Cài đặt các gói phụ thuộc
npm.cmd install

# Khởi chạy máy chủ phát triển Vite
npm.cmd run dev
```

*(Trên môi trường Linux/macOS, thay `npm.cmd` bằng `npm`)*

Sau khi khởi động thành công:
- **Địa chỉ giao diện Frontend:** `http://localhost:5173`
- Truy cập trình duyệt vào `http://localhost:5173` để trải nghiệm giao diện người dùng. Đảm bảo Backend đang chạy để không phát sinh lỗi kết nối mạng (Network Error) hoặc lỗi chặn tên miền (CORS policy).

### Bước 4: Chạy kiểm thử tự động toàn diện trên máy cục bộ
Để xác minh tính toàn vẹn của mã nguồn mà không cần khởi động giao diện:

```powershell
# 1. Kiểm thử toàn bộ Backend suite
cd backend
.\mvnw.cmd clean test

# 2. Kiểm thử Frontend suite và kiểm tra build production
cd ..\frontend
npm.cmd test -- --run
npm.cmd run build
```

*(Số lượng ca kiểm thử hồi quy được ghi nhận tại tài liệu tiến độ: 581 Backend tests và 278 Frontend tests đều hoàn thành không có lỗi).*

---

## 10. Hướng dẫn chạy bằng Docker Compose

Phương án sử dụng Docker Compose giúp khởi chạy toàn bộ ngăn xếp dịch vụ (MySQL 8.4, Spring Boot Backend, React Nginx Frontend) trên các container độc lập chỉ với một vài câu lệnh.

### Bước 1: Chuẩn bị tệp cấu hình
Đảm bảo đã tạo tệp `.env` từ `.env.example` và cấu hình các giá trị mật khẩu (ít nhất cấu hình `DB_PASSWORD`, `MYSQL_ROOT_PASSWORD` và `JWT_SECRET`):

```powershell
Copy-Item .env.example .env
```

### Bước 2: Kiểm tra cấu hình và biên dịch container
Tại thư mục gốc của dự án:

```powershell
# Kiểm tra tính hợp lệ của tệp compose sau khi nạp biến môi trường
docker compose config

# Biên dịch hình ảnh (Images) cho Backend và Frontend
docker compose build

# Khởi chạy toàn bộ hệ thống ở chế độ nền (detached mode)
docker compose up -d

# Kiểm tra trạng thái hoạt động của các container
docker compose ps
```

### Bước 3: Giám sát nhật ký hoạt động (Logs)
Nếu cần theo dõi quá trình khởi động hoặc điều tra lỗi:

```powershell
# Xem nhật ký của dịch vụ Backend
docker compose logs -f backend

# Xem nhật ký của dịch vụ Frontend
docker compose logs -f frontend

# Xem nhật ký của dịch vụ MySQL
docker compose logs -f mysql
```

### Danh mục cổng truy cập khi chạy Docker Compose:
Các cổng dịch vụ được cấu hình chính xác theo tệp `docker-compose.yml`:
- **Giao diện người dùng (Frontend):** `http://localhost:8081` *(Container lắng nghe cổng 8080 và được ánh xạ ra cổng 8081 trên máy chủ host)*
- **Ứng dụng máy chủ (Backend):** `http://localhost:8080`
- **Tài liệu Swagger UI:** `http://localhost:8080/swagger-ui/index.html`
- **Đặc tả OpenAPI Spec:** `http://localhost:8080/v3/api-docs`
- **Điểm kiểm tra sức khỏe (Health Check):** `http://localhost:8080/actuator/health`
- **Cơ sở dữ liệu MySQL:** `localhost:3307` *(Ánh xạ từ cổng 3306 của container ra cổng 3307 trên host để tránh xung đột với MySQL cài trực tiếp trên máy)*

### Bước 4: Dừng và dọn dẹp môi trường Docker

- **Dừng hệ thống và giữ nguyên dữ liệu:**
  ```powershell
  docker compose down
  ```
  *Lệnh này sẽ dừng và xóa các container nhưng giữ nguyên dữ liệu trong Docker Volume `smartgym_mysql_data`.*

- **Dừng hệ thống và xóa sạch dữ liệu:**
  ```powershell
  docker compose down -v
  ```
  > [!WARNING]
  > Cờ `-v` sẽ xóa hoàn toàn Docker Volume chứa dữ liệu MySQL. Toàn bộ tài khoản và thông tin đã tạo trong quá trình thử nghiệm sẽ bị mất. Tuyệt đối không dùng cờ này nếu muốn bảo lưu dữ liệu kiểm thử.

---

## 11. Kịch bản kiểm tra luồng nghiệp vụ nhanh (Manual Smoke Test Flow)

Dưới đây là kịch bản gồm 16 bước kiểm thử thủ công giúp người mới kiểm tra tính thông suốt của toàn bộ quy trình nghiệp vụ:

1. **Mở Landing Page:** Truy cập `http://localhost:5173/` (local) hoặc `http://localhost:8081/` (Docker), xác nhận trang chủ hiển thị đầy đủ thông tin giới thiệu.
2. **Xem danh mục gói tập công khai:** Kiểm tra danh sách các gói tập đang ở trạng thái `ACTIVE` hiển thị đúng giá tiền và thời hạn sử dụng.
3. **Đăng ký tài khoản hội viên:** Điều hướng tới `/register`, nhập thông tin để tạo tài khoản Member mới.
4. **Đăng nhập hệ thống:** Điều hướng tới `/login`, đăng nhập bằng tài khoản vừa tạo để nhận mã thông báo JWT và chuyển hướng vào khu vực Member.
5. **Cập nhật hồ sơ thể chất:** Truy cập `/member/profile`, nhập chiều cao, cân nặng, tỷ lệ mỡ, mục tiêu tập luyện, dị ứng thực phẩm và bấm lưu. Xác nhận hệ thống trả về các chỉ số tính toán tự động (BMI, BMR, TDEE, Calo, Macros).
6. **Ghi nhận chỉ số cơ thể:** Điều hướng tới `/member/progress`, ghi nhận số đo cân nặng trong ngày và xác nhận biểu đồ hiển thị điểm dữ liệu mới.
7. **Đăng ký gói tập:** Điều hướng tới `/member/subscription`, chọn một gói tập mong muốn và gửi yêu cầu đăng ký mới (trạng thái lúc này là `PENDING`).
8. **Quản trị viên duyệt gói tập:** Đăng nhập bằng tài khoản Admin, truy cập `/admin/subscriptions`, tìm yêu cầu vừa tạo và bấm phê duyệt (chuyển sang `ACTIVE`).
9. **Tra cứu thư viện bài tập:** Đăng nhập lại tài khoản Member, truy cập `/member/exercises`, thực hiện tìm kiếm và lọc bài tập theo nhóm cơ và thiết bị.
10. **Tạo đề xuất giáo án thông minh:** Truy cập `/member/recommendations`, gửi yêu cầu tạo đề xuất lộ trình tập luyện và dinh dưỡng cá nhân hóa từ AI.
11. **Xem trước giáo án dự thảo:** Kiểm tra bản giáo án vừa tạo ở trạng thái `DRAFT`, xem chi tiết các buổi tập và bài tập được phân bổ.
12. **Kích hoạt giáo án chính thức:** Bấm nút chấp nhận kích hoạt giáo án. Xác nhận giáo án chuyển sang trạng thái `ACTIVE` và điều hướng sang `/member/workout`.
13. **Ghi nhật ký tập luyện:** Điều hướng tới `/member/workout-log`, chọn bài tập đã hoàn thành trong ngày, nhập số hiệp, số rep, mức tạ và chỉ số RPE thực tế rồi bấm lưu.
14. **Xem thống kê tiến trình:** Truy cập mục tiến trình tập luyện để xem biểu đồ phân tích tần suất luyện tập theo tuần.
15. **Kiểm tra Trung tâm thông báo:** Bấm vào biểu tượng chuông thông báo trên thanh điều hướng hoặc truy cập `/member/notifications` để xem các thông báo được tạo tự động (thông báo duyệt gói tập).
16. **Kiểm tra phân công và theo dõi hạn gói của PT:** Nếu có tài khoản PT được phân công, đăng nhập tài khoản PT và truy cập `/pt/subscriptions/expiring` để kiểm tra danh sách hội viên sắp hết hạn được hiển thị chính xác.

> **Ghi chú:** Đây là kịch bản hướng dẫn các bước kiểm tra thủ công. Kết quả thực tế phụ thuộc vào việc thao tác chính xác và dữ liệu sẵn có trên môi trường chạy thử của bạn.

---

## 12. Danh mục tài liệu kỹ thuật và API Reference

Toàn bộ tài liệu chi tiết của dự án được lưu trữ trong thư mục `docs/` với các liên kết tương đối:

- **Tài liệu API tương tác trực tiếp:**
  - [Swagger UI Local](http://localhost:8080/swagger-ui/index.html) *(Khả dụng khi Backend đang hoạt động)*
  - [OpenAPI 3.0 Specification JSON](http://localhost:8080/v3/api-docs)
  - [Postman Collection](./postman/Smart-Gym.postman_collection.json) *(Tập tin JSON chứa 120 requests kiểm thử)*
- **Tài liệu phân tích và kiến trúc:**
  - [01. Tổng quan dự án (Project Overview)](./docs/01-project-overview.md)
  - [02. Phạm vi sản phẩm MVP (MVP Scope)](./docs/02-mvp-scope.md)
  - [03. Yêu cầu chức năng và luồng AI Hybrid](./docs/03-functional-requirements.md)
  - [04. Yêu cầu phi chức năng (NFR)](./docs/04-non-functional-requirements.md)
  - [05. Quy tắc nghiệp vụ và Registry mã lỗi](./docs/05-business-rules.md)
  - [06. Nhật ký tiến độ và Kết quả kiểm thử](./docs/06-weekly-progress.md)
  - [07. Vai trò người dùng và Ma trận phân quyền (RBAC)](./docs/07-actors-and-roles.md)
  - [08. Đặc tả chi tiết 44 yêu cầu chức năng](./docs/08-functional-requirements-detail.md)
  - [09. Đặc tả 10 Use Case trọng tâm và tiêu chí BDD](./docs/09-use-case-specification.md)
  - [10. Bản thiết kế chi tiết REST API](./docs/10-api-draft.md)
  - [11. Thiết kế Cơ sở dữ liệu vật lý](./docs/11-database-design.md)
  - [12. Ánh xạ thực thể ORM (JPA/Hibernate)](./docs/12-entity-relationship-mapping.md)
  - [13. Quyết định kiến trúc hệ thống (ADR)](./docs/13-architecture-decision.md)
  - [14. Kế hoạch thực thi chi tiết (M1 - M7)](./docs/14-implementation-plan.md)
  - [15. Danh mục đặc tả sơ đồ hệ thống](./docs/15-diagram-specification.md)
  - [Sơ đồ thiết kế CSDL (Mermaid ERD)](./diagrams/erd-gym-management.mmd)

---

## 13. Hướng dẫn Sao lưu và Phục hồi dữ liệu Demo (Backup & Restore)

Dự án cung cấp sẵn hai kịch bản PowerShell trong thư mục `scripts/` nhằm hỗ trợ sao lưu và phục hồi nhanh dữ liệu chạy thử trên môi trường Docker:

### 1. Xuất dữ liệu từ MySQL Docker (Export)
Lệnh này sẽ trích xuất toàn bộ dữ liệu hiện có trong container MySQL và lưu vào tệp dump SQL:

```powershell
.\scripts\export-demo-database.ps1
```
*Theo mặc định, tệp kết xuất sẽ được ghi vào đường dẫn: `backups/local-demo/smart_gym_management.sql`.*

### 2. Nạp dữ liệu vào MySQL Docker (Import)
Lệnh này sẽ khởi động dịch vụ MySQL trong Docker và nạp toàn bộ cấu trúc cùng dữ liệu từ tệp dump:

```powershell
.\scripts\import-demo-database.ps1 -InputPath "backups/local-demo/smart_gym_management.sql"
```

### Các nguyên tắc an toàn dữ liệu:
- Các kịch bản này **chỉ áp dụng cho môi trường kiểm thử cục bộ sử dụng Docker Compose**.
- Thư mục `backups/` đã được cấu hình loại trừ trong `.gitignore`. **Tuyệt đối không commit tệp dump chứa dữ liệu cá nhân thật hoặc mật khẩu thật lên kho lưu trữ**.
- Tuyệt đối không ghi mật khẩu hay token vào trong mã kịch bản hoặc tệp README.
- Sau khi thực hiện phục hồi dữ liệu từ bản sao lưu cũ, hãy kiểm tra bảng `flyway_schema_history` trong cơ sở dữ liệu để đảm bảo các phiên bản migration tương thích với mã nguồn Backend hiện hành.

---

## 14. Giới hạn phạm vi phiên bản MVP (MVP Limitations)

Nhằm đảm bảo tính khả thi và hoàn thành đúng mục tiêu học thuật của đồ án trong thời gian quy định, các giới hạn kỹ thuật sau được xác định rõ:

- **Thanh toán dịch vụ:** Hệ thống áp dụng quy trình Quản trị viên duyệt thanh toán mô phỏng sau khi nhận được yêu cầu từ hội viên; chưa tích hợp cổng thanh toán trực tuyến thực tế (như VNPAY, MoMo, ZaloPay, Stripe hay PayPal).
- **Cơ chế thông báo:** Trung tâm thông báo sử dụng kỹ thuật gọi định kỳ REST Polling (chu kỳ 45 giây) và làm mới khi cửa sổ trình duyệt lấy lại tiêu điểm; chưa triển khai kết nối hai chiều WebSocket, Server-Sent Events (SSE), dịch vụ gửi Email thông báo tự động hay tin nhắn SMS/Push Notification trên di động.
- **Phân hệ Huấn luyện viên (PT):** Được xây dựng ở mức tinh gọn phục vụ mục tiêu theo dõi hạn gói của hội viên được phân công, xem thư viện bài tập và nhận thông báo; chưa bao gồm các tính năng nâng cao như PT tự soạn giáo án riêng cho hội viên, chấm công ca trực hay trao đổi tin nhắn trực tiếp giữa PT và Member.
- **Tích hợp Trí tuệ nhân tạo (AI):** Khả năng sinh đề xuất phụ thuộc vào tính khả dụng, độ trễ và hạn mức yêu cầu (quota) của dịch vụ Google Gemini API. AI chỉ đóng vai trò hỗ trợ gợi ý; không thể và không thay thế cho các chỉ định y khoa chuyên sâu, bác sĩ chuyên khoa hay huấn luyện viên cá nhân chuyên nghiệp.
- **Nền tảng ứng dụng:** Ứng dụng tập trung tối ưu trải nghiệm Web Responsive trên trình duyệt máy tính và máy tính bảng; chưa phát triển ứng dụng di động bản địa (Native iOS/Android) và chưa hỗ trợ kết nối phần cứng thông minh (Smartwatch, vòng đeo tay IoT).
- **Hạ tầng triển khai:** Cấu hình Docker Compose hướng tới việc chạy thử nghiệm độc lập trên một máy đơn (Single-node Local/Demo); chưa cấu hình cho cụm máy chủ phân tán quy mô lớn (Kubernetes cluster, bộ cân bằng tải phân tán hay cơ sở dữ liệu phân mảnh).
- **Kiểm thử phi chức năng:** Dự án tập trung vào kiểm thử đơn vị, kiểm thử tích hợp và kiểm soát chất lượng mã nguồn; chưa bao gồm các bài kiểm thử tải quy mô lớn hàng chục nghìn người dùng đồng thời (Stress Test / Load Test) hoặc kiểm thử xâm nhập bảo mật chuyên sâu (Penetration Test).

---

## 15. Quy định an toàn và Hướng dẫn bảo mật (Security Guidelines)

- **Bảo vệ biến môi trường:** Tuyệt đối không commit tệp `.env` hoặc bất kỳ tệp cấu hình chứa giá trị nhạy cảm vào kho lưu trữ mã nguồn.
- **Quản lý mật khẩu và khóa bí mật:** Tuyệt đối không commit mật khẩu cơ sở dữ liệu thật, khóa bí mật JWT (`JWT_SECRET`) hay khóa Google Gemini API Key vào mã nguồn hoặc tài liệu công khai.
- **Tạo lập chuỗi bí mật an toàn:** Đối với mỗi môi trường cài đặt mới, người vận hành phải tự tạo một chuỗi ngẫu nhiên có độ dài tối thiểu 32 bytes (256 bits) cho biến `JWT_SECRET` để đảm bảo an toàn cho thuật toán HMAC-SHA.
- **Chính sách CORS nghiêm ngặt:** Biến `CORS_ALLOWED_ORIGINS` phải liệt kê chính xác các địa chỉ nguồn được phép truy cập (ví dụ: `http://localhost:5173,http://localhost:8081`). Tuyệt đối không sử dụng ký tự đại diện `*` (wildcard) khi triển khai trên các môi trường thử nghiệm công khai hoặc sản xuất.
- **Mã hóa mật khẩu người dùng:** Toàn bộ mật khẩu của người dùng được băm một chiều an toàn bằng thuật toán BCrypt với độ phức tạp cao (`strength = 12`) trước khi lưu trữ vào cơ sở dữ liệu. Hệ thống tuyệt đối không lưu mật khẩu ở dạng văn bản thuần.
- **Bảo vệ quyền sở hữu dữ liệu:** Mọi tài nguyên thuộc về cá nhân (Hồ sơ thể chất, Gói tập, Đề xuất AI, Giáo án, Nhật ký tập luyện, Thông báo) đều được kiểm soát nghiêm ngặt theo danh tính của người dùng đang đăng nhập (`AuthenticatedUserPrincipal`). Người dùng không thể xem hoặc thao tác trên dữ liệu của người khác bằng cách thay đổi ID trên URL hay payload.
- **Vô hiệu hóa phiên đăng nhập tức thì:** Khi Quản trị viên thực hiện chuyển đổi vai trò của một tài khoản từ Member sang PT, trường `role_version` trong cơ sở dữ liệu sẽ tự động tăng lên. Bộ lọc xác thực sẽ so khớp phiên bản này và lập tức từ chối các mã thông báo JWT cũ có phiên bản vai trò không khớp, buộc người dùng phải đăng nhập lại để nhận quyền hạn mới.

---

## 16. Hướng dẫn Khắc phục sự cố thường gặp (Troubleshooting)

| Vấn đề / Thông báo lỗi | Nguyên nhân phổ biến | Hướng dẫn khắc phục an toàn |
| :--- | :--- | :--- |
| **Xung đột cổng (Port conflict: 3306, 3307, 8080, 8081, 5173)** | Một cổng dịch vụ yêu cầu đang bị chiếm dụng bởi ứng dụng khác đang chạy ngầm trên máy. | Kiểm tra tiến trình đang chiếm cổng bằng lệnh `Get-Process -Id (Get-NetTCPConnection -LocalPort <port>).OwningProcess` trên PowerShell và đóng tiến trình đó; hoặc thay đổi cổng công bố trong file `.env` (ví dụ đổi `MYSQL_HOST_PORT` hoặc `PORT`). |
| **Backend không kết nối được MySQL (`CommunicationsException`)** | Dịch vụ MySQL chưa được khởi động hoặc thông tin tài khoản `DB_USER`/`DB_PASSWORD` trong `.env` bị sai. | 1. Kiểm tra dịch vụ MySQL đang chạy.<br>2. Thử đăng nhập MySQL qua dòng lệnh bằng thông tin trong `.env`.<br>3. Nếu dùng Docker, kiểm tra container MySQL đã `healthy` chưa qua `docker compose ps`. |
| **Flyway kiểm tra lỗi (`Migration checksum mismatch`)** | Một tệp migration cũ đã từng được chạy vào cơ sở dữ liệu trước đây đã bị sửa đổi nội dung. | **Tuyệt đối không sửa đổi các tệp migration đã áp dụng.** Nếu đây là môi trường local dev và bạn muốn làm sạch dữ liệu, có thể xóa database và tạo lại; hoặc chạy `docker compose down -v` nếu dùng Docker (Lưu ý: sẽ mất dữ liệu cũ). |
| **Lỗi chặn truy cập CORS (`Blocked by CORS policy`)** | Nguồn gốc (Origin) của trình duyệt không nằm trong danh sách trắng được cấu hình tại Backend. | Kiểm tra giá trị `CORS_ALLOWED_ORIGINS` trong `.env`. Đảm bảo có chứa đúng địa chỉ của Frontend (ví dụ `http://localhost:5173` khi chạy dev hoặc `http://localhost:8081` khi chạy Docker), phân tách bằng dấu phẩy không chứa khoảng trắng thừa. |
| **Frontend báo lỗi Network Error hoặc 404** | Địa chỉ `VITE_API_BASE_URL` trỏ sai địa chỉ hoặc Backend chưa sẵn sàng tiếp nhận yêu cầu. | Kiểm tra cấu hình `VITE_API_BASE_URL` (thường là `http://localhost:8080/api/v1`). Mở trình duyệt truy cập thử `http://localhost:8080/actuator/health` để đảm bảo Backend đã khởi động thành công. |
| **Docker container Backend liên tục restart** | Backend không kết nối được container MySQL do container MySQL chưa kịp sẵn sàng. | Trong `docker-compose.yml`, dịch vụ Backend đã được cấu hình phụ thuộc vào điều kiện `service_healthy` của MySQL. Kiểm tra log của MySQL bằng `docker compose logs mysql` để xác định lý do MySQL chưa chuyển trạng thái sẵn sàng. |
| **Không mở được Swagger UI / OpenAPI Docs** | Ứng dụng Backend đang trong quá trình khởi động hoặc bị dừng do lỗi cấu hình. | Kiểm tra log của Backend trên cửa sổ terminal hoặc thông qua `docker compose logs backend`. Chờ ứng dụng in ra thông báo `Started SmartGymApiApplication` trước khi mở đường dẫn Swagger. |
| **AI báo lỗi hoặc phản hồi chậm (`AI_TIMEOUT` hoặc `AI-001`)** | Khóa Google Gemini API Key chưa được cấu hình, kết nối mạng quốc tế chậm hoặc vượt quá giới hạn lượt gọi miễn phí. | Hệ thống đã tích hợp sẵn cơ chế Circuit Breaker và tự động chuyển sang giáo án mẫu nội bộ (`FALLBACK_TEMPLATE`). Bạn có thể tiếp tục trải nghiệm mà không bị gián đoạn; hoặc cấu hình `AI_PROVIDER_ENABLED=false` trong `.env` để sử dụng hoàn toàn chế độ nội bộ. |
| **Dữ liệu kiểm thử cũ gây sai lệch trạng thái** | Dữ liệu tạo từ các lần chạy trước làm vi phạm các ràng buộc duy nhất (trùng email, đã có gói ACTIVE). | Sử dụng email mới khi đăng ký tài khoản thử nghiệm; hoặc đăng nhập bằng tài khoản Admin để xử lý hủy/duyệt các gói tập còn tồn đọng; hoặc khôi phục lại cơ sở dữ liệu mẫu từ tệp sao lưu qua `scripts/import-demo-database.ps1`. |
