# BÁO CÁO ĐỒ ÁN TỐT NGHIỆP

**Đề tài:** Hệ thống quản lý phòng gym thông minh tích hợp AI gợi ý lịch tập và dinh dưỡng cá nhân hóa<br>
**Sinh viên thực hiện:** Trần Hưng Thịnh<br>
**MSSV:** 2351010199<br>
**Ngày cập nhật kết quả:** 06/09/2026<br>
**Giảng viên hướng dẫn:** Bổ sung theo mẫu của nhà trường<br>
**Đơn vị:** Khoa Công nghệ Thông tin, Trường Đại học Mở Thành phố Hồ Chí Minh<br>
**Năm học:** Bổ sung theo hồ sơ nộp

## PHẠM VI VÀ CÁCH ĐỌC BÁO CÁO

Báo cáo được đối chiếu từ source code, migration Flyway, tài liệu nghiệp vụ,
OpenAPI, Postman, kiểm thử tự động, kiểm thử local và Docker. Số liệu lịch sử
được giữ theo từng milestone; phần kết quả cuối sử dụng hiện trạng mới nhất.
Các ảnh chụp giao diện và ảnh render diagram được chủ dự án chèn khi dàn trang
DOCX/PDF cuối cùng; repository giữ mã PlantUML và mô tả nguồn để tái tạo hình.

# LỜI CẢM ƠN

Lời cảm ơn do sinh viên tự hoàn thiện theo mẫu và thông tin thực tế của nhà trường.

# NHẬN XÉT CỦA GIẢNG VIÊN HƯỚNG DẪN

Nhận xét, chữ ký và ngày xác nhận do giảng viên hướng dẫn bổ sung trên bản nộp chính thức.

# MỤC LỤC

- LỜI CẢM ƠN
- NHẬN XÉT CỦA GIẢNG VIÊN HƯỚNG DẪN
- MỤC LỤC
- DANH MỤC HÌNH
- DANH MỤC BẢNG
- DANH MỤC TỪ VIẾT TẮT
- MỞ ĐẦU
- CHƯƠNG 1. GIỚI THIỆU ĐỀ TÀI
  - 1.1. Bối cảnh và vấn đề cần giải quyết
    - 1.1.1. Bối cảnh nghiệp vụ
    - 1.1.2. Vấn đề của cách quản lý rời rạc
    - 1.1.3. Lý do chọn đề tài
  - 1.2. Mục tiêu đề tài
    - 1.2.1. Mục tiêu tổng quát
    - 1.2.2. Mục tiêu cụ thể
    - 1.2.3. Kết quả dự kiến
  - 1.3. Đối tượng và phạm vi
    - 1.3.1. Đối tượng sử dụng
    - 1.3.2. Phạm vi đã triển khai
    - 1.3.3. Nội dung ngoài phạm vi
  - 1.4. Phương pháp thực hiện
    - 1.4.1. Phân tích yêu cầu
    - 1.4.2. Thiết kế và phát triển theo milestone
    - 1.4.3. Kiểm thử và đánh giá
  - 1.5. Cấu trúc báo cáo
- CHƯƠNG 2. CƠ SỞ LÝ THUYẾT VÀ CÔNG NGHỆ LIÊN QUAN
  - 2.1. Mô hình Client-Server và RESTful API
  - 2.2. Modular Layered Monolith
  - 2.3. JPA Hibernate và ORM
  - 2.4. Flyway và quản lý schema
  - 2.5. JWT, RBAC và Account Status Guard
  - 2.6. BCrypt và bảo vệ thông tin xác thực
  - 2.7. Transaction và kiểm soát cạnh tranh
  - 2.8. Các chỉ số thể trạng
  - 2.9. Hybrid AI Pipeline
  - 2.10. Công trình và sản phẩm liên quan
  - 2.11. Bảng so sánh định hướng
- CHƯƠNG 3. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG
  - 3.1. Tác nhân và Use Case
  - 3.2. Đặc tả yêu cầu chức năng
  - 3.3. Yêu cầu phi chức năng
  - 3.4. Kiến trúc tổng thể
  - 3.5. Luồng dữ liệu Hybrid AI
  - 3.6. Thiết kế cơ sở dữ liệu
  - 3.7. Danh sách bảng vật lý
  - 3.8. Thiết kế các luồng xử lý
  - 3.9. State Diagram
  - 3.10. Thiết kế RESTful API
  - 3.11. Thiết kế giao diện và điều hướng
- CHƯƠNG 4. HIỆN THỰC VÀ KIỂM THỬ
  - 4.1. Môi trường phát triển
  - 4.2. Cấu trúc mã nguồn
  - 4.3. Hiện thực Backend
    - 4.3.1. Authentication và Security
    - 4.3.2. Profile và Body Progress
    - 4.3.3. Membership và Subscription
    - 4.3.4. Exercise và Workout Plan
    - 4.3.5. Workout Log và Progress Analytics
    - 4.3.6. Dashboard và Notification
  - 4.4. Hiện thực Frontend
  - 4.5. Hiện thực Recommendation và Gemini API
  - 4.6. Hiện thực bảo mật
  - 4.7. Kết quả kiểm thử Backend
  - 4.8. Kết quả kiểm thử Frontend
  - 4.9. Kiểm thử API bằng Swagger và Postman
  - 4.10. Kiểm thử giao diện và Docker
- CHƯƠNG 5. KẾT QUẢ, ĐÁNH GIÁ VÀ KẾT LUẬN
  - 5.1. Đối chiếu mục tiêu và kết quả
  - 5.2. Kết quả chức năng
  - 5.3. Đánh giá kỹ thuật
  - 5.4. Hạn chế
  - 5.5. Hướng phát triển
  - 5.6. Kết luận
- TÀI LIỆU THAM KHẢO
- PHỤ LỤC
  - Phụ lục A. Cài đặt và chạy bằng Docker Compose
  - Phụ lục B. Backup và restore database Docker demo

> Khi dàn trang bằng Word, cần dùng Heading 1, Heading 2 và Heading 3 tương ứng với cấu trúc trên, sau đó tạo mục lục tự động để hiển thị số trang chính xác.

# DANH MỤC HÌNH

Số trang được cập nhật sau khi xuất bản DOCX/PDF cuối cùng.

| Số hình | Caption | Nguồn |
|---|---|---|
| Hình 2.1 | Sơ đồ Use Case tổng quát của MVP | `diagrams/DG-01-use-case-overview.puml` |
| Hình 2.2 | Luồng người dùng Member từ đăng ký đến theo dõi tiến độ | `diagrams/DG-02-member-user-journey.puml` |
| Hình 2.3 | Quy trình đăng ký mới và gia hạn gói tập | `diagrams/DG-03-subscription-renewal-flow.puml` |
| Hình 2.4 | Quy trình tạo AI Recommendation và fallback | `diagrams/DG-04-ai-recommendation-fallback.puml` |
| Hình 3.1 | Kiến trúc container của hệ thống | `diagrams/DG-06-container-architecture.puml` |
| Hình 3.2 | Cấu trúc Modular Layered Monolith của Backend | `diagrams/DG-07-modular-layered-backend.puml` |
| Hình 3.3 | ERD vật lý của 29 bảng | `diagrams/DG-09-erd-overview.puml` và `DG-09-erd-detail.puml` |
| Hình 3.4 | Mô hình ORM gồm Entity và Element Collection | `diagrams/DG-10-orm-mapping.puml` |
| Hình 3.5 | Luồng xử lý request qua các lớp bảo mật | `diagrams/DG-08-security-request-sequence.puml` |
| Hình 3.6 | Trạng thái Subscription và Renewal Request | `diagrams/DG-11-subscription-state-machine.puml` |
| Hình 3.7 | Trạng thái Workout Plan | `diagrams/DG-12-workout-plan-state-machine.puml` |
| Hình 3.8 | Sitemap logic của hệ thống Web | `diagrams/DG-05-system-sitemap.puml` |
| Hình 3.9 | ERD Notification Center | `diagrams/DG-15-notification-erd.puml` |
| Hình 3.10 | Renewal Request đến Admin Notification | `diagrams/DG-16-renewal-request-notification.puml` |
| Hình 3.11 | Renewal Approval đến Member Notification | `diagrams/DG-17-renewal-approval-notification.puml` |
| Hình 3.12 | PT Assignment Notification | `diagrams/DG-18-pt-assignment-notification.puml` |
| Hình 3.13 | Expiry Notification Producer | `diagrams/DG-19-expiry-notification-producer.puml` |
| Hình 3.14 | Kiến trúc Notification Center | `diagrams/DG-20-notification-components.puml` |
| Hình 3.15 | Chuyển Member thành PT | `diagrams/DG-21-member-to-pt-role-transition.puml` |
| Hình 4.1 | Quan hệ thành phần Auth và Security đã hiện thực | `diagrams/DG-13-auth-security-components.puml` |
| Hình 4.2 | Sơ đồ triển khai Docker Compose | `diagrams/DG-14-docker-deployment.puml` |

Nguồn chung: Sinh viên tự tổng hợp từ đặc tả và mã nguồn dự án.

# DANH MỤC BẢNG

Danh mục bảng được cập nhật theo số thứ tự xuất hiện khi dàn trang DOCX/PDF.

# DANH MỤC TỪ VIẾT TẮT

| Từ viết tắt | Diễn giải |
|---|---|
| API | Application Programming Interface |
| AI | Artificial Intelligence |
| BMR | Basal Metabolic Rate |
| CORS | Cross-Origin Resource Sharing |
| DTO | Data Transfer Object |
| ERD | Entity Relationship Diagram |
| JWT | JSON Web Token |
| ORM | Object-Relational Mapping |
| PT | Personal Trainer |
| RBAC | Role-Based Access Control |
| REST | Representational State Transfer |
| RPE | Rate of Perceived Exertion |
| TDEE | Total Daily Energy Expenditure |
| UI | User Interface |

# MỞ ĐẦU

Quản lý phòng gym liên quan đến nhiều loại dữ liệu thay đổi theo thời gian như tài khoản, hồ sơ thể trạng, gói tập, giáo án và lịch sử luyện tập. Khi các dữ liệu này được quản lý rời rạc, việc kiểm tra thời hạn gói, bảo vệ thông tin cá nhân và tổng hợp tiến độ dễ phát sinh sai lệch. Hội viên cũng thường gặp khó khăn khi tự chọn bài tập và xây dựng chế độ dinh dưỡng phù hợp với mục tiêu, thể trạng, thiết bị hiện có và hạn chế vận động.

Đề tài “Hệ thống quản lý phòng gym thông minh tích hợp AI gợi ý lịch tập và dinh dưỡng cá nhân hóa” tập trung xây dựng một hệ thống Web dùng chung cho Admin, Member và PT trong phạm vi đã xác định. Hệ thống quản lý tập trung tài khoản, gói tập, thư viện bài tập, giáo án, nhật ký và dữ liệu tiến độ. Backend tự tính BMI, BMR, TDEE và mục tiêu dinh dưỡng; AI chỉ tạo nội dung đề xuất theo cấu trúc được quy định. Kết quả AI phải được kiểm tra JSON Schema, exercise whitelist và các quy tắc nghiệp vụ trước khi lưu. Khi AI lỗi hoặc trả dữ liệu không hợp lệ, hệ thống sử dụng fallback đã được kiểm tra.

Giải pháp sử dụng RESTful API giữa React Frontend và Spring Boot Backend. Backend được tổ chức theo Modular Layered Monolith, dùng JPA Hibernate để ánh xạ dữ liệu và Flyway để quản lý schema MySQL 8. Bảo mật dựa trên JWT stateless, RBAC, kiểm tra trạng thái tài khoản và kiểm soát quyền sở hữu tài nguyên.

Báo cáo gồm năm chương: giới thiệu đề tài; cơ sở lý thuyết và công nghệ; phân tích và thiết kế; hiện thực và kiểm thử; kết quả, đánh giá và kết luận.

# CHƯƠNG 1. GIỚI THIỆU ĐỀ TÀI

## 1.1. Bối cảnh và vấn đề cần giải quyết

### 1.1.1. Bối cảnh nghiệp vụ

Một phòng gym cần quản lý đồng thời thông tin người dùng, trạng thái tài khoản, gói tập, yêu cầu đăng ký, thư viện bài tập và kết quả luyện tập. Các đối tượng này có quan hệ với nhau. Giáo án thuộc về một hội viên, bài tập trong giáo án phải tồn tại trong thư viện, còn nhật ký tập luyện phải tham chiếu đúng bài tập và giáo án đã kích hoạt.

Đối với hội viên, dữ liệu đầu vào cho một đề xuất gồm hồ sơ thể trạng, mục tiêu, trình độ, thời lượng buổi tập, thiết bị, hạn chế vận động, dị ứng và thực phẩm loại trừ. Nếu không kiểm soát các dữ liệu này ở Backend, đề xuất có thể chứa bài tập không phù hợp hoặc thực phẩm vi phạm điều kiện của hội viên.

### 1.1.2. Vấn đề của cách quản lý rời rạc

Phương thức lưu trữ bằng sổ sách, bảng tính hoặc nhiều công cụ riêng lẻ gây khó khăn cho việc xác định dữ liệu mới nhất. Nhân viên phải kiểm tra thủ công các gói sắp hết hạn, hội viên khó theo dõi lịch sử cân nặng và mức tạ, còn dữ liệu giữa tài khoản và giáo án dễ bị truy cập nhầm nếu không có kiểm soát ownership.

Kết quả do mô hình ngôn ngữ sinh ra cũng không có bảo đảm tuyệt đối về cấu trúc và tính phù hợp nghiệp vụ. Do đó, Backend cần làm sạch dữ liệu, giới hạn bài tập hợp lệ, kiểm tra phản hồi và xử lý fallback trước khi lưu.

### 1.1.3. Lý do chọn đề tài

Đề tài phù hợp với bài toán quản lý có dữ liệu quan hệ và quy trình xử lý rõ ràng. Việc triển khai cho phép áp dụng phân tích yêu cầu, thiết kế cơ sở dữ liệu, RESTful API, ORM, bảo mật Web, transaction và kiểm thử. Phần AI tạo thêm yêu cầu về kiểm soát dữ liệu đầu vào, cấu trúc đầu ra và khả năng phục hồi khi dịch vụ bên ngoài không hoạt động.

## 1.2. Mục tiêu đề tài

### 1.2.1. Mục tiêu tổng quát

Xây dựng một hệ thống Web quản lý phòng gym, trong đó dữ liệu tài khoản, gói tập, giáo án và tiến độ được quản lý tập trung; đồng thời cung cấp đề xuất lịch tập và dinh dưỡng có kiểm soát dựa trên hồ sơ hội viên.

### 1.2.2. Mục tiêu cụ thể

1. Xây dựng xác thực và phân quyền cho Guest, Member, Admin và PT bằng JWT, RBAC và kiểm tra trạng thái tài khoản.
2. Quản lý hồ sơ thể trạng, mục tiêu, hạn chế vận động, thiết bị và các chỉ số BMI, BMR, TDEE tại Backend.
3. Quản lý gói tập và subscription gồm đăng ký, phê duyệt, gia hạn, hủy và kiểm tra hiệu lực.
4. Xây dựng thư viện bài tập, giáo án, nhật ký tập luyện và API phân tích tiến độ.
5. Tích hợp AI provider và fallback theo JSON Schema, exercise whitelist, giới hạn nghiệp vụ và transaction.
6. Cung cấp API có tài liệu OpenAPI, bộ kiểm thử tự động và khả năng đóng gói bằng Docker.

### 1.2.3. Kết quả dự kiến

Kết quả của đề tài là một hệ thống Web hỗ trợ Admin quản lý tài khoản, gói tập và dữ liệu bài tập; Member quản lý hồ sơ, đăng ký gói, nhận đề xuất, kích hoạt giáo án, ghi nhật ký và xem tiến độ; PT xem thời hạn của Member được phân công trong phạm vi read-only.

Tại thời điểm rà soát, schema hiện hành có 29 bảng vật lý, được quản lý qua 17 Flyway migration. Backend và Frontend giao tiếp bằng RESTful API dưới tiền tố `/api/v1`. Kết quả AI chỉ được lưu sau khi qua kiểm tra cấu trúc và nghiệp vụ. Mức độ hoàn thành cuối cùng phải dựa trên quality gate, kiểm thử và minh chứng thực tế.

## 1.3. Đối tượng và phạm vi

### 1.3.1. Đối tượng sử dụng

| Tác nhân | Phạm vi sử dụng |
|---|---|
| Anonymous Guest | Xem gói công khai và đăng ký tài khoản |
| Member | Quản lý hồ sơ, subscription, giáo án, nhật ký và tiến độ của chính mình |
| Admin | Quản lý tài khoản, package, subscription, exercise, assignment và số liệu tổng hợp |
| PT | Xem expiry của Member được Admin phân công và nhận thông báo liên quan |

PT không phải là module nghiệp vụ đầy đủ. PT không duyệt, hủy hoặc gia hạn subscription; không tự phân công Member; không sửa hồ sơ, giáo án hoặc workout log của Member.

### 1.3.2. Phạm vi đã triển khai

Phạm vi gồm Authentication, Profile, Body Progress, Membership, Subscription, Exercise Library, Workout Plan, Workout Log, Progress Analytics, Admin Dashboard Statistics, Notification Center và AI Hybrid Recommendation. Luồng AI dùng Gemini API thông qua adapter riêng; provider và thông tin xác thực nhận từ biến môi trường.

### 1.3.3. Nội dung ngoài phạm vi

Đề tài không triển khai thanh toán thật, OAuth2, ứng dụng di động, đồng bộ thiết bị đeo, chat, WebSocket, SSE, broker tin nhắn, Email, SMS, tự huấn luyện mô hình AI, chẩn đoán y khoa và module PT đầy đủ. Notification Center dùng database và REST polling.

## 1.4. Phương pháp thực hiện

### 1.4.1. Phân tích yêu cầu

Yêu cầu được tổng hợp từ bài toán nghiệp vụ, phạm vi MVP, actor, functional requirements, non-functional requirements, business rules và API draft. Phạm vi được quản lý theo MoSCoW. Chức năng quan trọng được liên kết với Use Case, quy tắc nghiệp vụ, API và test case.

### 1.4.2. Thiết kế và phát triển theo milestone

M1 tập trung vào Authentication và Security; M2 vào Profile và chỉ số thể trạng; M3 vào Membership, Subscription và PT assignment; M4 vào Exercise và Workout Plan; M5 vào AI Hybrid Recommendation; M6 vào Workout Log, Progress Analytics, Dashboard và nền tảng Notification; M7 vào role management, producer thông báo, Docker và hardening.

### 1.4.3. Kiểm thử và đánh giá

Kiểm thử gồm unit test, integration test, frontend component test, Swagger, Postman, localhost, Docker và provider mock cho các nhánh AI. Kết quả được ghi theo đúng nguồn bằng chứng. Lỗi môi trường như Maven không kết nối Maven Central được tách khỏi lỗi nghiệp vụ.

## 1.5. Cấu trúc báo cáo

Chương 1 trình bày bối cảnh, mục tiêu, phạm vi và phương pháp. Chương 2 giải thích cơ sở kỹ thuật. Chương 3 phân tích actor, yêu cầu, dữ liệu, kiến trúc, API và luồng xử lý. Chương 4 trình bày hiện thực và kiểm thử. Chương 5 đối chiếu mục tiêu với kết quả, phân tích hạn chế và nêu hướng phát triển.

# CHƯƠNG 2. CƠ SỞ LÝ THUYẾT VÀ CÔNG NGHỆ LIÊN QUAN

## 2.1. Mô hình Client-Server và RESTful API

React Frontend đảm nhiệm hiển thị và tương tác. Spring Boot Backend cung cấp RESTful API, xử lý xác thực, nghiệp vụ và truy cập dữ liệu. Hai phía trao đổi JSON. API tổ chức theo tài nguyên, dùng `/api/v1`, phương thức HTTP và mã trạng thái phù hợp.

RESTful API phù hợp vì Frontend và Backend có thể phát triển độc lập, API dễ kiểm tra bằng Swagger hoặc Postman, và các module có thể mở rộng mà không đưa logic nghiệp vụ vào giao diện. Controller chỉ nhận DTO, lấy Principal khi cần và gọi Service.

## 2.2. Modular Layered Monolith

Dự án dùng một ứng dụng Spring Boot nhưng phân tách theo module nghiệp vụ. Luồng xử lý chính là:

```text
Controller -> Service / Policy / Calculator / External Port -> Repository -> MySQL
```

Controller ánh xạ HTTP và validation đầu vào. Service sở hữu business rule và transaction. Repository chứa truy vấn. External Port tách giao tiếp AI provider khỏi orchestration. Cách tổ chức này phù hợp với quy mô đồ án và giữ được ranh giới module mà chưa phát sinh chi phí vận hành microservice.

## 2.3. JPA Hibernate và ORM

JPA Hibernate ánh xạ Entity Java với bảng quan hệ. Quan hệ `ManyToOne` dùng `LAZY`; collection được nạp bằng Fetch Join hoặc `EntityGraph`. Enum lưu bằng `EnumType.STRING`. Entity dùng `BaseEntity` hoặc JPA Auditing cho `createdAt` và `updatedAt`.

API dùng DTO để tránh lộ `password_hash`, vòng lặp khi serialize quan hệ hai chiều và dữ liệu ngoài hợp đồng. Quan hệ tới dữ liệu lịch sử không cascade xóa master data, nhờ đó Exercise inactive vẫn có thể xuất hiện trong Workout Log lịch sử.

## 2.4. Flyway và quản lý schema

Flyway là nguồn sở hữu DDL; các migration được áp dụng theo version và được theo dõi bằng schema history. Source có 17 migration từ V1 đến V17. Migration đã áp dụng không được sửa; thay đổi schema phải tạo version mới. Hibernate chạy `ddl-auto=validate` để kiểm tra tương thích, không tự tạo hoặc sửa bảng.

## 2.5. JWT, RBAC và Account Status Guard

JWT được dùng cho xác thực stateless. `JwtAuthenticationFilter` kiểm tra chữ ký và thời hạn token rồi thiết lập Security Context. Quyền được kiểm soát bằng `ROLE_ADMIN`, `ROLE_MEMBER` và `ROLE_PT`.

`AccountStatusGuard` kiểm tra trạng thái hiện tại trong database và từ chối `LOCKED` hoặc `DISABLED`. Ownership lấy User ID từ Principal, không tin `memberId` do Client gửi. Gói hết hạn chỉ chặn chức năng yêu cầu subscription ACTIVE, không tự khóa tài khoản.

## 2.6. BCrypt và bảo vệ thông tin xác thực

Mật khẩu không được lưu dạng văn bản thuần. Backend dùng BCrypt để tạo password hash khi đăng ký và dùng Spring Security khi đăng nhập. Password, JWT, JWT secret, AI API key và thông tin kết nối database không được ghi log hoặc commit.

## 2.7. Transaction và kiểm soát cạnh tranh

Các thao tác duyệt subscription, gia hạn, kích hoạt Workout Plan và lưu dữ liệu liên quan nhiều bảng được đặt trong transaction tại Service. Hệ thống kết hợp unique constraint với `@Version` để xử lý Optimistic Locking. Kích hoạt Workout Plan khóa các plan của Member, archive plan cũ rồi activate plan mới trong cùng transaction.

## 2.8. Các chỉ số thể trạng

BMI được tính từ cân nặng và chiều cao:

$$BMI = \frac{weightKg}{heightM^2}$$

Trong đó `weightKg` là kilogram và `heightM` là mét. BMI là chỉ số được tính từ cân nặng và bình phương chiều cao, được dùng phổ biến để sàng lọc tình trạng thừa cân và béo phì ở người trưởng thành [1]. Công thức BMR trong source dựa trên phương trình Mifflin-St Jeor [2]. TDEE được tính từ BMR và hệ số mức độ hoạt động trong source.

**Bảng 2.1. Hệ số mức độ hoạt động dùng trong tính TDEE**

| Mức độ hoạt động | Hệ số |
|---|---:|
| Sedentary | 1.2 |
| Lightly Active | 1.375 |
| Moderately Active | 1.55 |
| Very Active | 1.725 |

Backend sở hữu BMI, BMR, TDEE, calories và macros. AI không thay thế các giá trị này.

## 2.9. Hybrid AI Pipeline

Backend kiểm tra profile completeness, subscription ACTIVE, thiết bị, nhóm cơ, injury constraint, dị ứng và thực phẩm loại trừ. Sau đó Backend lấy exercise whitelist, tạo prompt và gọi provider adapter.

`AiResponseValidator` kiểm tra schema, số ngày, số bữa, exercise ID, chống trùng bài, chống chỉ định và giới hạn `plannedSets` từ 1 đến 5, `plannedReps` từ 1 đến 30, `plannedRpe` từ 6 đến 9, `restSeconds` từ 30 đến 300. Phản hồi sai được retry tối đa một lần; sau đó dùng fallback. Kết quả hợp lệ được lưu thành Workout Plan `DRAFT`. Cách thiết kế này bổ sung lớp hậu kiểm cho phần gợi ý, thay vì xem nội dung do AI sinh ra là dữ liệu có thể lưu trực tiếp.

## 2.10. Công trình và sản phẩm liên quan

Các công trình sau được chọn vì đều mô tả hệ thống Web hoặc hệ thống thông tin phục vụ vận hành gym, quản lý hội viên, theo dõi tiến độ hoặc gợi ý luyện tập. Việc so sánh tập trung vào phạm vi nghiệp vụ và cách hệ thống Smart Gym xử lý các yêu cầu còn thiếu. Các nguồn này không được dùng để khẳng định hệ thống có khả năng chẩn đoán hoặc thay thế chuyên gia y tế.

**Bảng 2.2. So sánh các hệ thống liên quan và điểm cải tiến của đề tài**

| Hệ thống hoặc công trình | Phạm vi đã công bố | Hạn chế so với đề tài | Điểm cải tiến của Smart Gym |
|---|---|---|
| Web Based Gym Management System của Gamage [3] | Quản lý Member, attendance, charges, maintenance, báo cáo, access level và gợi ý workout theo thể trạng | Không nêu Hybrid AI, JSON Schema validation, fallback, subscription state machine hoặc workout log owner-scoped | Kết hợp quản lý subscription với recommendation có whitelist, fallback, Workout Plan DRAFT và ownership theo JWT |
| JK Fitness Office của Nishanthan [4] | Quản lý Member, attendance, payment/expense, báo cáo, phân quyền truy cập và gửi email nhắc membership sắp hết hạn | Không mô tả giáo án có trạng thái, recommendation theo profile, fallback hoặc phân tích Workout Log | Bổ sung SubscriptionGuard, PT assignment read-only, Workout Plan state và Progress Analytics owner-scoped |
| Fitness Club của Patel và cộng sự [5] | Web quản lý đăng ký, membership plan, subscription tracking, payment, user record và Admin dashboard | AI-based fitness recommendation được nêu là hướng phát triển, chưa thuộc chức năng đã công bố | Đề tài hiện thực recommendation, fallback, Workout Plan state và Workout Log trong phạm vi source đã kiểm thử |
| Universal Gym Fitness của Verma, Aggarwal và Kumar [6] | Web quản lý xác thực, membership, trainer assignment, payment, workout plan, dashboard, AI workout recommendation, BMI và diet calculation | Không công bố cơ chế kiểm soát response AI theo JSON Schema, exercise whitelist, fallback hoặc ownership bằng JWT | Đề tài tách tính toán BMI/BMR/TDEE về Backend, chỉ cho AI tạo đề xuất có cấu trúc và hậu kiểm trước khi lưu DRAFT |

Qua so sánh, các hệ thống liên quan chủ yếu tập trung vào quản lý hành chính, attendance, payment, lịch lớp hoặc theo dõi tiến độ. Đề tài không mở rộng sang payment thật hoặc quản lý lịch PT đầy đủ. Phần khác biệt được giới hạn ở việc kết hợp luồng gym management với recommendation có kiểm soát: Backend sở hữu chỉ số định lượng, AI chỉ tạo đề xuất có cấu trúc, validator và fallback kiểm tra kết quả trước khi lưu.

Trong giai đoạn khảo sát, các tài liệu [3]-[6] được sử dụng để đối chiếu các nhóm chức năng thường gặp của hệ thống gym Web, gồm quản lý hội viên, gói tập, phân quyền, attendance, thanh toán, nhắc hạn, workout history và theo dõi tiến độ. Từ kết quả đối chiếu, đề tài lựa chọn không mở rộng sang payment gateway, attendance bằng QR hoặc quản lý chi phí vận hành. Thay vào đó, hệ thống phát triển sâu hơn ở luồng quản lý dữ liệu tập luyện cá nhân: kiểm tra subscription động, danh mục Exercise có metadata thiết bị và chống chỉ định, recommendation có JSON Schema, exercise whitelist, fallback, Workout Plan `DRAFT` và cơ chế kích hoạt bảo toàn lịch sử.

Việc cải tiến trong đề tài không nằm ở tuyên bố thay thế các hệ thống đã khảo sát. Giá trị bổ sung nằm ở cách kết hợp các chức năng quản lý gym với lớp kiểm soát dữ liệu cho recommendation. Backend giữ quyền tính BMI, BMR, TDEE, calories và macros; kết quả AI chỉ được lưu khi thỏa điều kiện nghiệp vụ. Cách phân chia này giúp giảm rủi ro đưa dữ liệu gợi ý không phù hợp vào giáo án của hội viên.

## 2.11. Bảng so sánh định hướng

**Bảng 2.3. Phạm vi chức năng của hệ thống**

| Tiêu chí | Hệ thống Smart Gym trong đề tài |
|---|---|
| Quản lý tài khoản | JWT, RBAC và account status |
| Subscription | Đăng ký, phê duyệt, gia hạn, hủy và SubscriptionGuard |
| Workout Plan | DRAFT, ACTIVE, ARCHIVED và activation |
| Dinh dưỡng | Target do Backend tính và meal structure từ recommendation |
| AI và fallback | Validator, whitelist, retry và fallback |
| Theo dõi tiến độ | Body Progress, Workout Log và analytics |
| Ownership | Lấy owner từ Principal |
| PT assignment | Admin quản lý, PT đọc expiry Member được gán |
| Notification | Lưu database, REST polling và producer |
| Thanh toán | Admin approval mô phỏng |

# CHƯƠNG 3. PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG

## 3.1. Tác nhân và Use Case

Guest đăng ký tài khoản và xem gói công khai. Member sử dụng chức năng thuộc dữ liệu cá nhân. Admin quản lý tài nguyên dùng chung và xử lý yêu cầu. PT chỉ tham gia phạm vi read-only.

Mô hình Use Case cần thể hiện actor, boundary hệ thống và quan hệ với Authentication, Profile, Subscription, Exercise, Recommendation, Workout Plan, Workout Log, Progress, Dashboard, Notification và PT expiry.

Mã sơ đồ tương ứng: `diagrams/DG-01-use-case-overview.puml`. Khi dàn trang, chèn hình với caption “Hình 2.1. Sơ đồ Use Case tổng quát của MVP” và phân tích actor, phạm vi quyền cùng giới hạn PT.

**Hình 2.1. Sơ đồ Use Case tổng quát của MVP.**

Các Use Case cốt lõi gồm đăng ký, đăng nhập, cập nhật hồ sơ, đăng ký hoặc gia hạn subscription, Admin xác nhận subscription, quản lý Exercise, tạo recommendation, ghi Workout Log, xem tiến độ và khóa hoặc mở khóa tài khoản. Notification, Dashboard, PT assignment và role transition là các phần mở rộng.

## 3.2. Đặc tả yêu cầu chức năng

**Bảng 3.1. Nhóm yêu cầu chức năng**

| Nhóm | Nội dung chính | Actor |
|---|---|---|
| Authentication | Register, Login, Current User, lock/unlock | Guest, Member, Admin |
| Profile | Hồ sơ, mục tiêu, hạn chế và dinh dưỡng | Member |
| Body Progress | Ghi cân nặng, lịch sử và analytics | Member |
| Membership | Package public, Admin CRUD, soft inactive | Guest, Admin |
| Subscription | Tạo, duyệt, gia hạn, hủy, expiry | Member, Admin |
| PT Assignment | Tạo, ngừng và xem assignment | Admin, PT |
| Exercise | Tìm kiếm, lọc, phân trang, CRUD, soft inactive | Member, PT, Admin |
| Workout Plan | Current, preview, activate, archive | Member |
| Recommendation | AI/fallback tạo DRAFT và meal structure | Member |
| Workout Log | Ghi, cập nhật và xem lịch sử | Member |
| Analytics | Cân nặng, tần suất và mức tạ | Member |
| Dashboard | Thống kê tổng hợp | Admin |
| Notification | List, unread count, mark-read, mark-all | Admin, Member, PT |

Các yêu cầu được truy vết với 32 API contract trong API Draft và 51 operation Controller trong source. Mã yêu cầu chi tiết, input, output và luồng lỗi lấy theo File 08 và File 09.

## 3.3. Yêu cầu phi chức năng

**Bảng 3.2. Yêu cầu phi chức năng và cách kiểm tra**

| Nhóm | Yêu cầu hoặc quy ước | Cách kiểm tra |
|---|---|---|
| Bảo mật | JWT, RBAC, account status, ownership | Security test và API negative case |
| Toàn vẹn | Transaction, unique key, locking | Integration MySQL và concurrency test |
| Hiệu năng | API nội bộ mục tiêu không quá 800 ms trong demo | DevTools hoặc Postman |
| AI resilience | Timeout 15 giây mỗi attempt, retry tối đa một lần, tổng 30 giây | Provider mock và fallback |
| Schema | Flyway DDL, Hibernate validate | Flyway validate và startup |
| Bảo trì | Layered Monolith, DTO, exception contract | Static review và regression |
| API documentation | SpringDoc OpenAPI và Postman | Kiểm tra operation và request |
| Đóng gói local | Docker Compose, healthcheck, non-root runtime | Docker build, health và deep-link |

## 3.4. Kiến trúc tổng thể

Kiến trúc gồm React Frontend, REST API và các module Backend. Spring Security xử lý JWT filter và authorization. Module nghiệp vụ gọi MySQL thông qua JPA Repository. Flyway chạy migration. Recommendation gọi Gemini qua adapter và có fallback. Notification dùng persistence và REST polling.

Mã sơ đồ tương ứng: `diagrams/DG-06-container-architecture.puml` và `diagrams/DG-07-modular-layered-backend.puml`.

**Hình 3.1. Kiến trúc tổng thể của hệ thống.**

## 3.5. Luồng dữ liệu Hybrid AI

Member gửi yêu cầu từ Frontend. Backend xác thực identity, account status và subscription, đọc profile, tính chỉ số, lấy whitelist, tạo prompt và gọi provider. Validator kiểm tra JSON. Kết quả hợp lệ được lưu thành recommendation và Workout Plan `DRAFT`; kết quả lỗi chuyển fallback hoặc trả `AI-001` nếu fallback không tạo được dữ liệu an toàn.

Mã sơ đồ tương ứng: `diagrams/DG-04-ai-recommendation-fallback.puml`.

**Hình 2.4. Luồng dữ liệu tạo recommendation bằng AI và fallback.**

## 3.6. Thiết kế cơ sở dữ liệu

Schema có 29 bảng vật lý, gồm 25 bảng baseline và các bảng mở rộng cho fitness goals, PT assignment, notification và role transition audit. Danh sách bảng phải khớp database design, Flyway migration và ERD.

Mã sơ đồ tương ứng: `diagrams/DG-09-erd-overview.puml` và `diagrams/DG-09-erd-detail.puml`. Schema hiện hành gồm 29 bảng từ Flyway V1-V17.

**Hình 3.3. ERD cơ sở dữ liệu của hệ thống.**

## 3.7. Danh sách bảng vật lý

**Bảng 3.3. Danh sách 29 bảng vật lý hiện hành**

| STT | Bảng | Phân hệ | Mục đích |
|---:|---|---|---|
| 1 | `users` | Auth | Tài khoản và trạng thái |
| 2 | `roles` | Auth | Danh mục vai trò |
| 3 | `user_roles` | Auth | Liên kết User và Role |
| 4 | `member_profiles` | Profile | Hồ sơ thể trạng và cấu hình |
| 5 | `member_fitness_goals` | Profile | Mục tiêu thể chất |
| 6 | `member_available_equipment` | Profile | Thiết bị hội viên |
| 7 | `member_target_muscle_groups` | Profile | Nhóm cơ mục tiêu |
| 8 | `member_injury_constraints` | Profile | Hạn chế vận động |
| 9 | `member_food_allergies` | Profile | Dị ứng thực phẩm |
| 10 | `member_excluded_foods` | Profile | Thực phẩm loại trừ |
| 11 | `membership_packages` | Membership | Danh mục gói tập |
| 12 | `member_subscriptions` | Membership | Subscription và yêu cầu đăng ký |
| 13 | `subscription_renewal_requests` | Membership | Yêu cầu gia hạn |
| 14 | `exercises` | Exercise | Master data bài tập |
| 15 | `exercise_secondary_muscles` | Exercise | Nhóm cơ phụ |
| 16 | `exercise_equipment` | Exercise | Thiết bị yêu cầu |
| 17 | `exercise_target_body_regions` | Exercise | Vùng cơ thể |
| 18 | `exercise_contraindication_tags` | Exercise | Chống chỉ định |
| 19 | `workout_plans` | Workout Plan | Giáo án |
| 20 | `workout_days` | Workout Plan | Ngày tập |
| 21 | `workout_plan_exercises` | Workout Plan | Bài tập và planned values |
| 22 | `workout_sessions` | Workout Log | Buổi tập theo ngày |
| 23 | `workout_logs` | Workout Log | Actual values |
| 24 | `body_progress` | Progress | Cân nặng theo ngày |
| 25 | `ai_recommendations` | AI/Nutrition | Recommendation và targets |
| 26 | `nutrition_meal_suggestions` | AI/Nutrition | Từng bữa ăn |
| 27 | `pt_member_assignments` | PT | Phân công PT-Member |
| 28 | `notifications` | Notification | Thông báo và trạng thái đọc |
| 29 | `role_transition_audits` | Auth/Admin | Lịch sử chuyển role |

Các constraint quan trọng gồm unique subscription đang chờ hoặc đang hoạt động, unique Body Progress theo Member và ngày, unique Workout Log theo Member, ngày và Exercise, unique assignment đang active và deduplication key của Notification.

## 3.8. Thiết kế các luồng xử lý

Các sơ đồ phải bám vào Controller, Service, Repository, Security filter và trạng thái dữ liệu trong source.

Các luồng được thể hiện trong `diagrams/DG-02`, `DG-03`, `DG-04`, `DG-08`, `DG-16`, `DG-17`, `DG-18` và `DG-21`. Mỗi hình cần được chèn với caption tương ứng trong Danh mục hình.

## 3.9. State Diagram

Trạng thái tài khoản gồm `ACTIVE`, `LOCKED` và `DISABLED`. Subscription gồm `PENDING`, `ACTIVE`, `EXPIRED` và `CANCELLED`; Renewal là yêu cầu riêng. Workout Plan gồm `DRAFT`, `ACTIVE` và `ARCHIVED`.

Account Status được giải thích trong phần Security; sơ đồ trạng thái Subscription và Workout Plan tương ứng là `diagrams/DG-11-subscription-state-machine.puml` và `diagrams/DG-12-workout-plan-state-machine.puml`.

## 3.10. Thiết kế RESTful API

API dùng base path `/api/v1`. Request cần xác thực gửi `Authorization: Bearer JWT`. Response thành công dùng `ApiResponse`; response phân trang dùng `PageResponse`; lỗi dùng `ErrorResponse` và Error Code Registry.

**Bảng 3.4. Nhóm endpoint chính**

| Nhóm | Endpoint hoặc tài nguyên | Quyền chính |
|---|---|---|
| Auth | `/auth/register`, `/auth/login` | Guest |
| User | `/users/me`, Admin user management | User hoặc Admin |
| Profile | `/member/profile`, `/member/body-progress` | Member chính chủ |
| Membership | `/packages`, `/member/subscriptions`, `/admin/subscriptions` | Theo actor |
| PT | `/admin/pt-assignments`, `/pt/subscriptions/expiring` | Admin hoặc PT |
| Exercise | `/exercises`, Admin Exercise API | Member/PT hoặc Admin |
| Workout | `/member/workout-plans`, `/member/workout-logs` | Member chính chủ |
| Recommendation | `/member/recommendations` | Member có subscription |
| Analytics | `/member/body-progress/analytics` | Member chính chủ |
| Dashboard | `/admin/statistics/summary` | Admin |
| Notification | `/notifications` | Recipient chính chủ |

Bảng endpoint đầy đủ phải được đối chiếu lần cuối với Controller và API Draft. Không đưa JWT, mật khẩu, API key hoặc connection string vào báo cáo.

## 3.11. Thiết kế giao diện và điều hướng

Frontend có Landing Page, layout Member, layout Admin và layout PT. Route protection kiểm tra đăng nhập; role protection kiểm tra quyền. Deep-link không phù hợp được chuyển về route đăng nhập hoặc route hợp lệ.

Sitemap hiện thực nằm tại `diagrams/DG-05-system-sitemap.puml`.

**Hình 3.8. Cấu trúc route và quan hệ phân cấp giữa các màn hình.**

# CHƯƠNG 4. HIỆN THỰC VÀ KIỂM THỬ

## 4.1. Môi trường phát triển

**Bảng 4.1. Công nghệ và phiên bản đã xác nhận**

| Thành phần | Công nghệ hoặc phiên bản | Vai trò |
|---|---|---|
| Backend language | Java 21 | Chạy Backend |
| Backend framework | Spring Boot 3.4.3 | REST API |
| Persistence | Spring Data JPA, Hibernate | ORM |
| Security | Spring Security, JJWT 0.12.6 | JWT và RBAC |
| Database | MySQL 8 | Lưu trữ |
| Migration | Flyway Core, Flyway MySQL | Quản lý schema |
| API documentation | SpringDoc OpenAPI 2.8.8 | Swagger UI |
| Resilience | Resilience4j 2.3.0 | Timeout, Retry, Circuit Breaker |
| Frontend | React, TypeScript, Vite | Giao diện Web |
| Đóng gói local | Docker Compose, Nginx | Chạy và kiểm tra hệ thống local |

## 4.2. Cấu trúc mã nguồn

Repository gồm `backend`, `frontend`, `docs`, migration Flyway, Postman collection và cấu hình Docker. Backend chia theo module `auth`, `member`, `membership`, `exercise`, `recommendation`, `workout`, `progress`, `notification` và phần dùng chung. Frontend có router, auth context, HTTP client, layout theo role và feature page.

Hình cấu trúc thư mục có thể được chèn từ ảnh chụp workspace cuối cùng; không ghi nhận ảnh này trong repository hiện tại.

## 4.3. Hiện thực Backend

### 4.3.1. Authentication và Security

Register chuẩn hóa email, kiểm tra mật khẩu, mã hóa BCrypt và tạo tài khoản với `ROLE_MEMBER`, `ACTIVE`. Login dùng `AuthenticationManager` và phát hành JWT. `CustomUserDetailsService` nạp roles. `AccountStatusGuard` kiểm tra trạng thái hiện tại. Admin có chức năng xem, khóa và mở khóa tài khoản.

### 4.3.2. Profile và Body Progress

Profile được đọc và cập nhật theo Principal. Service thực hiện upsert và tính BMI, BMR, TDEE, calories cùng macros. Body Progress dùng khóa `(member_id, record_date)`; ghi cùng ngày cập nhật bản ghi thay vì tạo dòng trùng.

### 4.3.3. Membership và Subscription

Package hỗ trợ public read và Admin CRUD, dùng soft inactive. Subscription mới ở `PENDING`. Admin phê duyệt trong transaction. Renewal cộng dồn `endDate`, không tạo Subscription ACTIVE thứ hai. `SubscriptionGuard` kiểm tra động `status = ACTIVE`, `startDate <= businessDate < endDate`.

### 4.3.4. Exercise và Workout Plan

Exercise có metadata nhóm cơ, vùng cơ thể, thiết bị và chống chỉ định. Flyway V14 seed 36 bài tập; V15 điều chỉnh phân loại nhóm cơ phụ của Burpee. Public query chỉ lấy bài active; Admin xem cả active và inactive.

Workout Plan gồm `WorkoutPlan`, `WorkoutDay` và `WorkoutPlanExercise`. Current plan dùng Fetch Join để đọc nested graph. Khi activate, plan ACTIVE cũ chuyển ARCHIVED, plan DRAFT chuyển ACTIVE; locking, version và unique constraint xử lý request đồng thời.

### 4.3.5. Workout Log và Progress Analytics

Workout Log lưu buổi tập theo ngày và các giá trị thực tế. Service kiểm tra plan ACTIVE, ownership, ngày không ở tương lai và giới hạn sets, reps, RPE, weight. Analytics trả timeseries cân nặng, tần suất theo tuần ISO và mức tạ lớn nhất theo Exercise và ngày.

### 4.3.6. Dashboard và Notification

Dashboard Admin dùng aggregate query để trả số Member, subscription ACTIVE hợp lệ, số Exercise và tổng giá trị subscription đã xác nhận mô phỏng. Notification Center lưu database, hỗ trợ danh sách phân trang, unread count, mark-read và mark-all. Recipient lấy từ Principal. Producer sau commit xử lý membership, renewal và PT assignment; scheduler xử lý các mốc hết hạn.

## 4.4. Hiện thực Frontend

Frontend có Router, Auth Context và HTTP client tự gắn Bearer token. Protected route kiểm tra đăng nhập; role route kiểm tra `ROLE_ADMIN`, `ROLE_MEMBER` hoặc `ROLE_PT`. Các màn hình có loading, error, empty, success và disabled state. Thao tác ghi khóa nút trong lúc request để tránh submit lặp.

Các màn hình gồm Landing, Register, Login, Profile, Body Progress, Package, Subscription, Exercise Library, Recommendation, Workout Plan, Workout Log, Progress Analytics, Admin Dashboard, Admin Users, Admin Packages, Admin Exercise, PT Assignment và Notification Center.

Các màn hình trên đã được kiểm thử theo các phase UI localhost. Ảnh giao diện cuối do chủ dự án quản lý trong hồ sơ dàn trang ngoài repository; báo cáo không tạo minh chứng giả hoặc đưa dữ liệu nhạy cảm vào source.

## 4.5. Hiện thực Recommendation và Gemini API

Recommendation Service kiểm tra profile, account status và subscription trước khi gọi provider. Backend tính targets, lấy whitelist và tạo structured prompt. `AiRecommendationClient` là interface nội bộ; adapter Gemini gọi `generateContent` và đọc nội dung trong `candidates[].content.parts[].text`.

Gemini API key, model và base URL chỉ nhận từ biến môi trường. Response được đưa qua JSON Schema validator, exercise whitelist, giới hạn planned values và dietary constraints. Timeout, HTTP 429, HTTP 5xx hoặc dữ liệu không hợp lệ được xử lý bằng Resilience4j trước khi chuyển fallback. Nếu fallback thất bại, API trả `AI-001` với HTTP 502 và không lưu dữ liệu một phần.

## 4.6. Hiện thực bảo mật

Bảo mật gồm BCrypt, JWT, RBAC, AccountStatusGuard, ownership, DTO và CORS. Khi role thay đổi trong M7, hệ thống ghi audit, cập nhật role version và xử lý hiệu lực token theo thiết kế role transition.

## 4.7. Kết quả kiểm thử Backend

Tại lần rà soát ngày 06/09/2026, Backend full regression đạt 581/581 test, không có failure, error hoặc skipped bất thường. Flyway validate 17 migration, schema version 17 và Hibernate validate thành công.

**Bảng 4.2. Số liệu kiểm thử tự động Backend**

| Hạng mục | Kết quả | Phạm vi kết luận |
|---|---:|---|
| Backend full regression | 581/581 | PASS theo lần chạy đã ghi nhận |
| Flyway | 17 migration, schema version 17 | PASS |
| Hibernate | Validate schema thành công | PASS |
| Docker Backend | Build và healthcheck | PASS trong Docker Compose |

Kiểm thử bao phủ ownership, RBAC, account status, subscription boundary, unique constraint, rollback, locking, AI timeout, invalid response và fallback.

## 4.8. Kết quả kiểm thử Frontend

Frontend full test đạt 278/278 trên 70 test files; Vite production build thành công và production dependency audit không có vulnerability tại lần kiểm tra gần nhất. Các component test bao phủ route, API client, loading, error, empty, role navigation, activation, log, chart và Notification.

## 4.9. Kiểm thử API bằng Swagger và Postman

OpenAPI hiện có 51 operation Controller. Postman collection có 120 request và bao phủ Auth, Profile, Membership, Exercise, Workout, Recommendation, Progress, Dashboard, Notification, PT assignment và role transition.

Newman targeted đã chạy 38 request và 39 assertion trên fixture local sạch. Full collection 120 request được chủ dự án chấp nhận bỏ qua vì các folder cần fixture trạng thái độc lập; kết quả targeted không được diễn giải thành full-run PASS. Swagger/Postman được sử dụng trong nghiệm thu local; ảnh chụp được chủ dự án quản lý để chèn vào bản dàn trang cuối.

## 4.10. Kiểm thử giao diện và Docker

Manual localhost các phase M1-M7 và các nhánh AI success, timeout, invalid, fallback và fallback failure được chủ dự án xác nhận. Docker Compose đã được kiểm tra bằng build `--no-cache`, up, healthcheck và deep-link: MySQL/Backend healthy, Flyway V1-V17, OpenAPI HTTP 200 và 13/13 route Frontend HTTP 200. Ảnh chụp giao diện do chủ dự án quản lý để chèn vào bản dàn trang cuối, không lưu trong repository.

# CHƯƠNG 5. KẾT QUẢ, ĐÁNH GIÁ VÀ KẾT LUẬN

## 5.1. Đối chiếu mục tiêu và kết quả

**Bảng 5.1. Đối chiếu mục tiêu với kết quả hiện tại**

| Mục tiêu | Kết quả thực tế | Bằng chứng | Mức độ |
|---|---|---|---|
| Authentication và RBAC | Register, Login, JWT, role và account status | Backend 581/581, tài liệu progress, API test | Đạt theo source và automated test |
| Profile và chỉ số | Profile, Body Progress, BMI/BMR/TDEE và target | Backend/frontend regression | Đạt theo source và automated test |
| Membership và Subscription | Package, approval, renewal, cancel, guard và expiry | Backend regression, Postman targeted | Đạt theo source và kiểm thử targeted |
| Exercise và Workout Plan | 36 Exercise, library, plan, activation, edit và archive | Flyway V14-V15, regression, frontend integration | Đạt |
| AI Hybrid | Gemini adapter, validator, retry, fallback và DRAFT | Source, provider mock, automated test | Đạt theo source; cần ghi giới hạn provider thật |
| Workout Log và Analytics | Log, history, chart data và Admin statistics | Backend/frontend regression | Đạt theo source và automated test |
| Notification Center | Persistence, REST polling, producer và scheduler | Migration V16, source M7, test | Đạt |
| Docker và đóng gói local | Build, up, health và deep-link | Log Docker local | Đạt |

## 5.2. Kết quả chức năng

Source bao phủ chuỗi từ đăng ký, cập nhật hồ sơ, đăng ký gói, nhận recommendation, kích hoạt giáo án, ghi Workout Log đến xem Progress Analytics. Admin có chức năng quản trị và Dashboard. PT được giới hạn ở expiry và assignment.

Kết quả tự động, kiểm thử local, Docker smoke và kết quả manual do chủ dự án xác nhận cho thấy phạm vi source M1-M7 đã hoàn thành. Full Newman 120 request được chấp nhận bỏ qua theo waiver fixture độc lập; đây là giới hạn cách chạy collection, không phải lỗi nghiệp vụ.

## 5.3. Đánh giá kỹ thuật

Modular Layered Monolith phù hợp với quy mô đồ án vì các module nằm trong cùng ứng dụng nhưng vẫn phân tách trách nhiệm. Business rule ở Service giúp Controller tập trung vào HTTP mapping, còn transaction có ranh giới rõ ràng.

Flyway và Hibernate validate hạn chế thay đổi schema ngoài migration. Fetch Join và EntityGraph được dùng ở các luồng đọc nested graph, trong đó current Workout Plan được thiết kế để tránh Truy vấn N+1.

Ownership theo Principal giảm nguy cơ Member truy cập dữ liệu của Member khác. Unique constraint, Optimistic Locking và Pessimistic Locking xử lý ghi đồng thời. Đo hiệu năng định lượng và chạy full Postman với fixture độc lập không nằm trong quality gate local đã chấp nhận của phạm vi đồ án; đây là phần có thể mở rộng khi triển khai thực tế.

Validator dùng chung cho AI và fallback giảm khả năng lưu bài tập ngoài whitelist hoặc meal plan vi phạm dị ứng. Điểm phụ thuộc chính là độ trễ, hạn mức và tính sẵn sàng của Gemini API.

## 5.4. Hạn chế

1. Thanh toán chỉ là Admin approval mô phỏng.
2. PT chưa có dashboard, chat, lịch hẹn hoặc quản lý giáo án chuyên sâu.
3. Notification chưa có WebSocket, broker, Email hoặc SMS.
4. Recommendation phụ thuộc Gemini khi chạy nhánh AI thật; fallback có giới hạn về độ phong phú.
5. Gemini phụ thuộc kết nối, hạn mức và chất lượng phản hồi của provider.
6. Hệ thống chưa có monitoring tập trung và load testing quy mô lớn.
7. Docker Compose phù hợp local/demo, chưa phải kiến trúc orchestration production đa node.

## 5.5. Hướng phát triển

Hướng phát triển gồm tích hợp payment gateway thật; email/SMS/push notification hoặc WebSocket/SSE khi có nhu cầu; mở rộng PT để góp ý giáo án, xem tiến độ và lịch hẹn; ứng dụng mobile và wearable; versioning prompt, đánh giá chất lượng recommendation và nhiều provider; cache dữ liệu danh mục; performance/security/load testing; backup, monitoring, centralized logging và orchestration production. Việc tách module chỉ xem xét khi tải thực tế chứng minh cần thiết, không mặc định chuyển sang microservices.

## 5.6. Kết luận

Đề tài đã xây dựng hệ thống Web quản lý các dữ liệu chính của phòng gym và kết nối các luồng quản lý với quá trình tập luyện của hội viên. Backend và Frontend có các module Authentication, Profile, Membership, Exercise, Workout, Recommendation, Progress, Dashboard, Notification và role management. JWT, RBAC, ownership, account status, Flyway, transaction và kiểm tra AI được đưa vào các ranh giới phù hợp.

Hệ thống Smart Gym Management đã hoàn thành phạm vi source và kiểm thử theo kế hoạch M1-M7. Các module nghiệp vụ, cơ chế bảo mật, dữ liệu, giao diện, tích hợp AI/fallback và môi trường Docker đã được kiểm tra đồng bộ. Quality gate của phạm vi đồ án đã hoàn thành và hệ thống đủ điều kiện phục vụ trình diễn, nghiệm thu và bàn giao báo cáo. Kết luận này không đồng nghĩa hệ thống đã sẵn sàng vận hành thương mại quy mô lớn.

# TÀI LIỆU THAM KHẢO

[1] World Health Organization, “Obesity and overweight.” [Online]. Available: https://www.who.int/news-room/fact-sheets/detail/obesity-and-overweight. [Accessed: Sep. 1, 2026].

[2] M. D. Mifflin, S. T. St Jeor, L. A. Hill, B. J. Scott, S. A. Daugherty, and Y. O. Koh, “A new predictive equation for resting energy expenditure in healthy individuals,” *The American Journal of Clinical Nutrition*, vol. 51, no. 2, pp. 241-247, 1990, doi: 10.1093/ajcn/51.2.241.

[3] K. G. S. T. Gamage, “Web based Gym Management System,” Master’s thesis, University of Colombo School of Computing, Colombo, Sri Lanka, 2017. [Online]. Available: http://hdl.handle.net/123456789/3899. [Accessed: Sep. 1, 2026].

[4] M. Nishanthan, “JK Fitness Office: Web based Gym Management System,” Master’s thesis, University of Colombo School of Computing, Colombo, Sri Lanka, 2023. [Online]. Available: https://dl.ucsc.cmb.ac.lk/jspui/handle/123456789/4712. [Accessed: Sep. 1, 2026].

[5] V. Patel, O. Patel, O. Balar, K. Boda, G. Babariya, N. Italiya, and Abhijeet, “Fitness Club: A web-based gym management system,” *International Journal of Research Publication and Reviews*, vol. 7, no. 4, pp. 7577-7582, 2026. [Online]. Available: https://ijrpr.com/uploads/V7ISSUE4/IJRPR62620.pdf. [Accessed: Sep. 1, 2026].

[6] T. Verma, V. Aggarwal, and R. Kumar, “Universal Gym Fitness: A web-based intelligent gym management system with AI recommendation and BMI calculator,” *International Journal of Research Publication and Reviews*, vol. 7, no. 4, pp. 8310-8316, 2026, doi: 10.55248/gengpi.07.0426.c1030. [Online]. Available: https://ijrpr.com/uploads/V7ISSUE4/IJRPR62749.pdf. [Accessed: Sep. 1, 2026].

# PHỤ LỤC

## Phụ lục A. Cài đặt và chạy bằng Docker Compose

### Yêu cầu

- Git.
- Docker Desktop có Docker Compose V2.
- Các port `8080`, `8081` và `3307` chưa bị chiếm dụng.

### Chuẩn bị và khởi động

Clone repository bằng URL GitHub do chủ dự án cung cấp, sau đó chạy:

```powershell
cd Smart-gym-management
Copy-Item .env.example .env
docker compose config
docker compose build
docker compose up -d
docker compose ps
```

Mở `.env` và tự điền biến môi trường. Không đưa password, JWT secret, API key
hoặc connection string thật vào repository.

Địa chỉ local: Frontend `http://localhost:8081`, Backend health
`http://localhost:8080/actuator/health`, OpenAPI
`http://localhost:8080/v3/api-docs`, Swagger UI
`http://localhost:8080/swagger-ui/index.html`, MySQL host port `3307`.

Xem log và dừng hệ thống:

```powershell
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f mysql
docker compose down
```

`docker compose down` giữ named volume và dữ liệu. Chỉ dùng
`docker compose down -v` khi muốn xóa dữ liệu demo local.

## Phụ lục B. Backup và restore database Docker demo

Named volume chỉ tồn tại trên máy hiện tại và không đi theo Git repository. Script
được cung cấp tại:

- `scripts/export-demo-database.ps1`
- `scripts/import-demo-database.ps1`

Export trên máy nguồn:

```powershell
docker compose up -d mysql
.\scripts\export-demo-database.ps1
```

File dump mặc định nằm trong `backups/local-demo/`, thư mục này đã được Git ignore.
Script không in password và không đưa credential vào repository.

Import trên máy khác:

Clone repository bằng URL GitHub do chủ dự án cung cấp, sau đó chạy:

```powershell
cd Smart-gym-management
Copy-Item .env.example .env
# Tự điền biến môi trường local vào .env
docker compose up -d mysql
.\scripts\import-demo-database.ps1 -InputPath backups/local-demo/smart_gym_management.sql
docker compose up -d
```

Sau import, kiểm tra Flyway schema history và đăng nhập bằng tài khoản demo local
do chủ dự án cung cấp riêng. Không commit dump chứa email, password hash, body
progress, dữ liệu sức khỏe, JWT hoặc secret thật.

## Ghi chú trước khi nộp

Chủ dự án cần tự bổ sung tên giảng viên, năm học, lời cảm ơn, lời cam đoan,
tóm tắt tiếng Anh, từ khóa, số trang sau khi xuất PDF và ảnh giao diện đã che
dữ liệu nhạy cảm. Credential demo chỉ dùng offline và không được đưa vào Git.
