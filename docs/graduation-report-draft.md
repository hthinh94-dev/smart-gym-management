# BÁO CÁO ĐỒ ÁN TỐT NGHIỆP

**Đề tài:** Hệ thống quản lý phòng gym thông minh tích hợp AI gợi ý lịch tập và dinh dưỡng cá nhân hóa

**Sinh viên thực hiện:** Trần Hưng Thịnh

**MSSV:** 2351010199

# MỞ ĐẦU

Hoạt động của một phòng gym phát sinh nhiều dữ liệu liên quan đến tài khoản, hồ sơ thể trạng, gói tập, giáo án và lịch sử luyện tập. Khi các dữ liệu này được quản lý bằng sổ sách, bảng tính hoặc nhiều công cụ tách rời, việc tra cứu và đối chiếu mất thời gian, dễ xuất hiện dữ liệu trùng hoặc sai trạng thái. Về phía hội viên, người mới tập cũng gặp khó khăn khi tự xây dựng lịch tập và chế độ dinh dưỡng phù hợp với thể trạng, mục tiêu và điều kiện luyện tập.

Từ vấn đề trên, đề tài **“Hệ thống quản lý phòng gym thông minh tích hợp AI gợi ý lịch tập và dinh dưỡng cá nhân hóa”** được thực hiện để xây dựng một hệ thống Web phục vụ quản trị viên và hội viên. Hệ thống quản lý tập trung tài khoản, hồ sơ, gói tập, thư viện bài tập, giáo án, nhật ký và tiến độ. AI chỉ tạo lịch tập và cấu trúc bữa ăn từ dữ liệu đã được làm sạch; các chỉ số BMI, BMR, TDEE, calories và chất dinh dưỡng đa lượng do Backend tính toán. Phản hồi AI phải đúng JSON Schema, dùng bài tập thuộc whitelist và vượt qua bước hậu kiểm trước khi lưu. Nếu AI lỗi hoặc trả dữ liệu không hợp lệ, hệ thống chuyển sang phương án fallback đã được kiểm tra bằng cùng bộ quy tắc.

Giải pháp được thiết kế theo kiến trúc Modular Layered Monolith, sử dụng Spring Boot 3.4.3 và Java 21 cho Backend, React cho Frontend, MySQL 8 cho cơ sở dữ liệu và RESTful API cho giao tiếp giữa hai phía. Bảo mật dựa trên JWT stateless, phân quyền theo vai trò và kiểm tra trạng thái tài khoản. Các đề xuất tập luyện, dinh dưỡng chỉ mang tính tham khảo, không thay thế tư vấn y tế hoặc chuyên môn trực tiếp.

Báo cáo gồm năm chương: tổng quan đề tài; phân tích yêu cầu; thiết kế hệ thống; triển khai; kiểm thử và đánh giá.

# CHƯƠNG 1. TỔNG QUAN ĐỀ TÀI

## 1.1. Bối cảnh và vấn đề cần giải quyết

### 1.1.1. Bối cảnh quản lý phòng gym

Hoạt động của một phòng gym phát sinh nhiều nhóm dữ liệu liên quan đến nhau, từ tài khoản người dùng, hồ sơ thể trạng và gói tập đến danh mục bài tập, giáo án và lịch sử luyện tập. Các dữ liệu này thay đổi theo thời gian và cần được kiểm tra theo những quy tắc cụ thể. Chẳng hạn, một hội viên chỉ được có một gói tập đang hoạt động tại cùng một thời điểm; giáo án hiện hành phải thuộc chính hội viên đó; nhật ký tập luyện cần giữ được lịch sử ngay cả khi bài tập đã ngừng sử dụng.

Về phía hội viên, việc lựa chọn lịch tập phụ thuộc vào mục tiêu, trình độ, thời gian, thiết bị hiện có và hạn chế vận động của từng người. Hội viên mới thường khó tự xác định cường độ, bài tập và chế độ dinh dưỡng phù hợp. Nếu không có công cụ ghi nhận tập trung, người dùng cũng khó theo dõi sự thay đổi về cân nặng, mức tạ và tần suất tập luyện theo thời gian.

### 1.1.2. Hạn chế của phương thức quản lý rời rạc

Khi dữ liệu được lưu bằng sổ sách, bảng tính hoặc nhiều công cụ riêng biệt, quá trình tra cứu và tổng hợp thường tốn thời gian. Thông tin có thể bị trùng, thiếu liên kết hoặc không phản ánh đúng trạng thái hiện tại. Người quản lý phải kiểm tra thủ công thời hạn gói tập, trong khi hội viên thiếu một nơi tập trung để quản lý hồ sơ, giáo án và tiến độ cá nhân.

Một số hệ thống quản lý phòng gym chủ yếu giải quyết nghiệp vụ hành chính. Các chức năng hỗ trợ trực tiếp cho quá trình tập luyện như xây dựng giáo án, ghi nhật ký và phân tích tiến độ chưa được kết nối chặt chẽ với dữ liệu thể trạng. Đây là vấn đề mà đề tài hướng đến giải quyết.

### 1.1.3. Lý do chọn đề tài

Đề tài được lựa chọn vì có tính ứng dụng thực tế và phù hợp để vận dụng kiến thức của ngành Kỹ thuật Phần mềm. Quá trình xây dựng hệ thống bao gồm phân tích yêu cầu, thiết kế cơ sở dữ liệu, xây dựng RESTful API, triển khai cơ chế bảo mật và thực hiện kiểm thử. Các API được tổ chức theo tài nguyên, sử dụng phương thức HTTP phù hợp, mã trạng thái HTTP và tiền tố phiên bản `/api/v1`.

Việc tích hợp AI đặt ra một vấn đề kỹ thuật cần xử lý: kết quả do mô hình ngôn ngữ sinh ra không thể được xem là dữ liệu hợp lệ ngay lập tức. Hệ thống phải kiểm soát dữ liệu đầu vào, giới hạn danh sách bài tập, quy định cấu trúc phản hồi và kiểm tra lại kết quả tại Backend. Vì vậy, AI trong đề tài được sử dụng như thành phần hỗ trợ tạo đề xuất, không thay thế toàn bộ logic nghiệp vụ.

## 1.2. Mục tiêu đề tài

### 1.2.1. Mục tiêu tổng quát

Mục tiêu của đề tài là xây dựng một hệ thống Web hỗ trợ quản lý phòng gym và cá nhân hóa quá trình tập luyện cho hội viên. Hệ thống cần quản lý dữ liệu tập trung, kiểm soát quyền truy cập và cung cấp đề xuất tập luyện, dinh dưỡng dựa trên thông tin thể trạng của từng người dùng.

### 1.2.2. Mục tiêu cụ thể

- Xây dựng chức năng đăng ký, đăng nhập và phân quyền người dùng.
- Quản lý hồ sơ thể trạng, mục tiêu và hạn chế vận động của hội viên.
- Quản lý danh mục gói tập, yêu cầu đăng ký, phê duyệt, hủy và gia hạn.
- Quản lý thư viện bài tập và trạng thái hoạt động của từng bài tập.
- Tính BMI, BMR, TDEE, calories và các chất dinh dưỡng đa lượng tại Backend.
- Tạo giáo án tập luyện bằng AI hoặc phương án fallback.
- Cho phép hội viên kích hoạt giáo án, ghi nhật ký và theo dõi tiến độ.
- Cung cấp RESTful API có tài liệu OpenAPI và khả năng đóng gói bằng Docker.

### 1.2.3. Kết quả dự kiến

Sau khi hoàn thành, đề tài dự kiến cung cấp một hệ thống Web có khả năng vận hành khép kín cho quản trị viên và hội viên. Quản trị viên có thể quản lý tài khoản, gói tập, subscription và thư viện bài tập. Hội viên có thể cập nhật hồ sơ, đăng ký hoặc gia hạn gói tập, nhận giáo án, ghi nhật ký và theo dõi tiến độ. Từ M3, vai trò PT có phạm vi tối thiểu để xem cảnh báo hết hạn của đúng Member được Admin phân công; các nghiệp vụ PT chuyên sâu vẫn là phần mở rộng sau MVP.

Về kỹ thuật, hệ thống sử dụng React cho Frontend, Spring Boot 3.4.3 và Java 21 cho Backend, MySQL 8 cho cơ sở dữ liệu. Frontend và Backend trao đổi thông qua RESTful API dưới tiền tố `/api/v1`. Baseline thiết kế gồm 25 bảng vật lý; các phần mở rộng M2, M3, M6 và M7 đưa schema hiện hành lên 29 bảng qua 17 migration Flyway, được ánh xạ bằng JPA Hibernate.

Hệ thống dự kiến triển khai xác thực JWT stateless, phân quyền theo vai trò và kiểm tra trạng thái tài khoản tại thời điểm xử lý request. Chức năng AI được xây dựng theo mô hình Hybrid, có kiểm tra JSON Schema, exercise whitelist, giới hạn nghiệp vụ và fallback. Sản phẩm cuối cùng dự kiến được đóng gói bằng Docker Compose, có tài liệu OpenAPI, dữ liệu mẫu và bộ kiểm thử cho các luồng nghiệp vụ quan trọng.

## 1.3. Phạm vi đề tài

### 1.3.1. Phạm vi chức năng MVP

Phạm vi sản phẩm khả dụng tối thiểu gồm Authentication, Member Profile, Membership, Exercise Library, Workout Plan, Workout Log, Progress Analytics và AI Hybrid Recommendation. Thanh toán gói tập được mô phỏng bằng thao tác xác nhận của Admin, không kết nối cổng thanh toán thật.

Backend chịu trách nhiệm tính các chỉ số sinh học và dinh dưỡng định lượng. AI chỉ tạo `workoutSchedule` và `nutritionPlan.mealStructure`. Kết quả AI phải vượt qua JSON Schema, exercise whitelist và các giới hạn nghiệp vụ trước khi được lưu.

### 1.3.2. Đối tượng sử dụng

| Đối tượng | Phạm vi sử dụng |
|---|---|
| Admin | Quản lý tài khoản, gói tập, subscription, bài tập và số liệu tổng hợp cơ bản |
| Member | Quản lý hồ sơ, đăng ký gói, nhận giáo án, ghi nhật ký và theo dõi tiến độ |
| PT | Xem thời hạn gói của Member được Admin phân công và nhận Notification liên quan; không có phân hệ PT chuyên sâu |
| Anonymous Guest | Trạng thái chưa xác thực; được xem gói tập công khai và đăng ký tài khoản |

Anonymous Guest không phải một role trong cơ sở dữ liệu. `ROLE_PT` là vai trò mở
rộng tối thiểu: Admin quản lý assignment, còn PT chỉ đọc expiry của đúng Member
được phân công và nhận Notification liên quan. Vai trò này không phải điều kiện
để luồng Admin–Member hoạt động.

### 1.3.3. Nội dung ngoài phạm vi

Đề tài không triển khai cổng thanh toán thật, refresh token, OAuth2, ứng dụng di động, nhận diện khuôn mặt, thiết bị đeo, trò chuyện thời gian thực, đặt lịch PT phức tạp hoặc tự huấn luyện mô hình máy học. Hệ thống cũng không cung cấp chức năng chẩn đoán hoặc điều trị y khoa.

## 1.4. Phương pháp thực hiện

### 1.4.1. Phân tích và đặc tả yêu cầu

Đề tài bắt đầu bằng việc xác định vấn đề trong quản lý phòng gym và nhu cầu của từng nhóm người dùng. Phạm vi chức năng được phân loại theo phương pháp MoSCoW, gồm Must-have, Should-have và Won’t-have. Cách phân loại này giúp ưu tiên các chức năng bắt buộc và hạn chế phát sinh yêu cầu vượt quá thời gian thực hiện.

Từ phạm vi đã xác định, hệ thống được đặc tả thành 44 yêu cầu chức năng, 14 yêu cầu phi chức năng, 10 Use Case cốt lõi và 30 mục quy tắc nghiệp vụ trong dải mã BR-01 đến BR-28; BR-09 được tách thành BR-09A, BR-09B và BR-09C. Bộ đặc tả còn có 34 Acceptance Criteria theo cấu trúc Given–When–Then. Mỗi Use Case được mô tả bằng tác nhân, tiền điều kiện, hậu điều kiện, luồng chính và luồng ngoại lệ. Các yêu cầu tiếp tục được ánh xạ xuống 32 RESTful API, cấu trúc dữ liệu và tiêu chí nghiệm thu. Ma trận truy vết được sử dụng để kiểm tra sự liên kết giữa yêu cầu, Use Case, Business Rule, API và Test Case.

### 1.4.2. Thiết kế và phát triển theo milestone

Hệ thống được thiết kế theo kiến trúc Modular Layered Monolith. Backend được phân chia theo module nghiệp vụ, trong đó Controller xử lý giao tiếp HTTP, Service thực hiện nghiệp vụ và quản lý transaction, còn Repository chịu trách nhiệm truy cập dữ liệu. Cơ sở dữ liệu được thiết kế ở mức vật lý và quản lý bằng Flyway Migration.

Quá trình phát triển được chia thành bảy milestone. Các milestone lần lượt tập trung vào Authentication và Security; Member Profile; Membership; Exercise và Workout Plan; AI Hybrid Recommendation; Workout Log và Progress Analytics; cuối cùng là kiểm thử tổng thể, Docker và hoàn thiện tài liệu.

Mỗi milestone tạo ra một nhóm chức năng có thể chạy và kiểm tra độc lập. Một milestone chỉ được xem là hoàn thành khi mã nguồn biên dịch thành công, các kiểm thử liên quan đạt yêu cầu, API contract được cập nhật và luồng nghiệp vụ có thể trình diễn.

### 1.4.3. Kiểm thử và đánh giá

Đề tài áp dụng nhiều mức kiểm thử. Unit Test được sử dụng cho các thành phần có logic độc lập như JWT, tính toán chỉ số sinh học, kiểm tra trạng thái tài khoản và hậu kiểm phản hồi AI. Integration Test được sử dụng để kiểm tra sự phối hợp giữa Controller, Service, Repository, Spring Security, Flyway và MySQL. Các luồng nghiệp vụ chính được kiểm tra theo Acceptance Criteria của từng Use Case.

RESTful API được kiểm tra thông qua SpringDoc OpenAPI, Swagger UI và Postman. Các trường hợp kiểm thử bao gồm luồng thành công, dữ liệu không hợp lệ, thiếu quyền, token sai hoặc hết hạn, xung đột dữ liệu và lỗi dịch vụ AI. Những thao tác liên quan đến nhiều bảng còn được kiểm tra về transaction rollback và Optimistic Locking.

Kết quả cuối cùng được đánh giá dựa trên mức độ đáp ứng yêu cầu chức năng, yêu cầu phi chức năng, quy tắc nghiệp vụ và tiêu chí nghiệm thu. Các số liệu như số lượng test, tỷ lệ thành công và thời gian phản hồi chỉ được đưa vào Chương 5 sau khi có kết quả đo thực tế.

## 1.5. Cơ sở công nghệ

### 1.5.1. RESTful API và kiến trúc phân tầng

RESTful API được sử dụng làm giao diện trao đổi giữa React Frontend và Spring Boot Backend. Các endpoint được tổ chức theo tài nguyên, sử dụng phương thức HTTP và mã trạng thái phù hợp. Backend được tổ chức theo kiến trúc phân tầng: Controller xử lý HTTP, Service sở hữu nghiệp vụ và transaction, Repository thực hiện truy vấn dữ liệu.

### 1.5.2. ORM, Flyway và transaction

JPA Hibernate hỗ trợ ánh xạ giữa đối tượng Java và bảng quan hệ. Flyway là thành phần duy nhất quản lý thay đổi cấu trúc cơ sở dữ liệu; Hibernate chỉ kiểm tra sự tương thích bằng chế độ `validate`. Các thao tác ghi nhiều bảng được đặt trong transaction tại Service để bảo đảm nguyên tắc toàn bộ thành công hoặc toàn bộ rollback.

### 1.5.3. JWT và RBAC

JWT (JSON Web Token) được dùng để xác thực request mà không lưu session trên Server. Quyền truy cập được kiểm soát theo vai trò (Role-Based Access Control - RBAC) với `ROLE_ADMIN`, `ROLE_MEMBER` và `ROLE_PT`. Trạng thái `ACTIVE`, `LOCKED`, `DISABLED` được kiểm tra riêng để token cũ không tiếp tục sử dụng được sau khi tài khoản bị khóa.

### 1.5.4. AI Hybrid và fallback

Mô hình AI Hybrid kết hợp tính toán xác định tại Backend với khả năng tạo nội dung của AI. Backend sở hữu số liệu định lượng, whitelist và hậu kiểm; AI chỉ tạo đề xuất có cấu trúc. Khi AI lỗi, hệ thống sử dụng fallback template đã được kiểm tra bằng cùng bộ quy tắc.

## 1.6. Cấu trúc báo cáo

Báo cáo gồm năm chương. Chương 1 giới thiệu đề tài. Chương 2 phân tích yêu cầu. Chương 3 trình bày thiết kế. Chương 4 mô tả quá trình triển khai. Chương 5 trình bày kiểm thử và đánh giá. Phần cuối tổng kết kết quả, hạn chế và hướng phát triển.

# CHƯƠNG 2. PHÂN TÍCH YÊU CẦU HỆ THỐNG

## 2.1. Phân tích bài toán nghiệp vụ

### 2.1.1. Quy trình nghiệp vụ tổng quát

Quy trình sử dụng hệ thống bắt đầu khi người dùng đăng ký tài khoản và hoàn thiện hồ sơ thể trạng. Hội viên lựa chọn gói tập và gửi yêu cầu đăng ký. Sau khi Admin phê duyệt, hội viên được sử dụng các chức năng cao cấp như tạo recommendation, kích hoạt giáo án và ghi nhật ký tập luyện. Dữ liệu từ Workout Log và Body Progress được tổng hợp để theo dõi tiến độ.

### 2.1.2. Quản lý tài khoản và hội viên

Email phải được loại bỏ khoảng trắng đầu cuối và chuyển thành chữ thường trước khi kiểm tra trùng hoặc lưu. Mật khẩu được băm bằng BCrypt, không lưu dưới dạng văn bản thuần. Tài khoản đăng ký công khai chỉ được gán `ROLE_MEMBER`.

Hội viên chỉ được truy cập tài nguyên thuộc tài khoản của mình. Định danh hội viên phải được suy ra từ Principal trong Security Context thay vì nhận trực tiếp từ Client. Admin có quyền khóa hoặc mở khóa tài khoản nhưng không được khóa người dùng chỉ vì subscription đã hết hạn.

### 2.1.3. Quản lý gói tập, giáo án và tiến độ

Một hội viên chỉ được có tối đa một subscription `ACTIVE` và một yêu cầu đăng ký mới `PENDING`. Subscription được xem là hợp lệ khi có trạng thái `ACTIVE` và thỏa mãn `startDate <= currentDate < endDate`.

Recommendation tạo ra Workout Plan ở trạng thái `DRAFT`. Khi hội viên kích hoạt plan mới, plan `ACTIVE` trước đó chuyển thành `ARCHIVED`. Body Progress và Workout Log sử dụng cơ chế cập nhật tại chỗ khi trùng khóa nghiệp vụ nhằm tránh tạo dữ liệu lặp.

## 2.2. Tác nhân hệ thống

Hệ thống xác định bốn tác nhân trong phạm vi MVP là Anonymous Guest, Member,
Admin và PT ở mức mở rộng tối thiểu. Anonymous Guest có thể xem gói tập công khai
và đăng ký tài khoản. Member quản lý dữ liệu cá nhân, gói tập, giáo án và tiến độ.
Admin quản lý tài nguyên dùng chung, xử lý yêu cầu của hội viên và assignment.

PT dùng `ROLE_PT`, chỉ đọc expiry của Member có assignment active và nhận
Notification liên quan. Dashboard PT đầy đủ, quản lý giáo án, chat và lịch hẹn
vẫn thuộc nhóm Should-have ngoài MVP.

| Tác nhân | Trách nhiệm chính |
|---|---|
| Anonymous Guest | Xem gói tập công khai, đăng ký và bắt đầu luồng đăng nhập |
| Member | Quản lý hồ sơ, subscription, giáo án, nhật ký và tiến độ cá nhân |
| Admin | Quản lý tài khoản, package, subscription và Exercise master data |
| PT | Xem expiry của Member được phân công và nhận Notification đúng recipient |

## 2.3. Phân tích Use Case

### 2.3.1. Phạm vi Use Case tổng quát

Mô hình Use Case cốt lõi tập trung vào Anonymous Guest, Member và Admin. PT tham
gia ở phạm vi hỗ trợ tối thiểu đã hiện thực: xem expiry của Member được phân công
và nhận Notification; đây không phải một phân hệ PT đầy đủ. Phạm vi phân tích
không bổ sung chức năng ngoài 10 Use Case cốt lõi đã chốt.

### 2.3.2. Danh sách Use Case cốt lõi

| Mã | Tên Use Case | Tác nhân chính | FR liên quan | Ưu tiên |
|---|---|---|---|---|
| UC-01 | Đăng ký tài khoản | Anonymous Guest | FR-AUTH-01 | Must-have |
| UC-02 | Đăng nhập | Anonymous Guest, Member, Admin | FR-AUTH-02, FR-AUTH-03 | Must-have |
| UC-03 | Cập nhật hồ sơ thể trạng | Member | FR-PROFILE-02–04, FR-PROGRESS-01–02 | Must-have |
| UC-04 | Đăng ký mới hoặc gửi yêu cầu gia hạn | Member | FR-SUB-04–05, FR-SUB-07–08 | Must-have |
| UC-05 | Admin xác nhận subscription | Admin | FR-SUB-06, FR-SUB-08 | Must-have |
| UC-06 | Admin quản lý bài tập | Admin | FR-EXR-01–03 | Must-have |
| UC-07 | Tạo lịch tập và dinh dưỡng | Member | FR-SUB-07, FR-EXR-06, FR-WORKOUT-01–05, FR-NUTRITION-01–06 | Must-have |
| UC-08 | Ghi nhật ký tập luyện | Member | FR-WORKOUT-06, FR-SUB-07 | Must-have |
| UC-09 | Xem tiến độ tập luyện | Member | FR-WORKOUT-07, FR-PROGRESS-01–04 | Must-have |
| UC-10 | Khóa hoặc mở khóa tài khoản | Admin | FR-AUTH-03, FR-ADMIN-02 | Must-have |

Ba mươi bốn Acceptance Criteria theo cấu trúc Given–When–Then được truy vết từ 10 Use Case xuống API contract và Test Case. Để nội dung không lặp lại toàn bộ kịch bản kiểm thử, phần dưới đây tập trung vào mục tiêu, điều kiện, luồng xử lý và ngoại lệ của từng Use Case.

### 2.3.3. Đặc tả UC-01 – Đăng ký tài khoản

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Tạo tài khoản hội viên để người dùng có thể đăng nhập hệ thống |
| Tác nhân chính | Anonymous Guest |
| Tiền điều kiện | Người dùng chưa đăng nhập và email chưa được sử dụng |
| Hậu điều kiện | Tạo `User` có email chuẩn hóa, password hash, `ACTIVE` và `ROLE_MEMBER` |
| Business Rule | BR-01, BR-02, BR-15, BR-18, BR-20 |
| RESTful API | `POST /api/v1/auth/register` |

**Luồng chính:** Người dùng nhập họ tên, email, mật khẩu và xác nhận mật khẩu. Hệ thống chuẩn hóa email, kiểm tra trùng, kiểm tra chính sách mật khẩu và sự trùng khớp của hai trường mật khẩu. Sau khi băm mật khẩu bằng BCrypt, hệ thống tạo User `ACTIVE`, gán `ROLE_MEMBER` và trả HTTP 201 Created.

**Luồng ngoại lệ:** Email đã tồn tại trả `ACC-001` và HTTP 409. Mật khẩu không đạt yêu cầu hoặc xác nhận mật khẩu không khớp trả `ACC-002` và HTTP 400. Hệ thống không cho Client truyền role hoặc account status.

### 2.3.4. Đặc tả UC-02 – Đăng nhập

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Xác thực người dùng và cấp JWT Access Token |
| Tác nhân chính | Người dùng chưa xác thực có tài khoản Member hoặc Admin |
| Tiền điều kiện | Tài khoản đã tồn tại |
| Hậu điều kiện | Client nhận JWT chứa subject là email, danh sách roles, thời điểm phát hành và hết hạn |
| Business Rule | BR-16, BR-18, BR-20, BR-21 |
| RESTful API | `POST /api/v1/auth/login` |

**Luồng chính:** Người dùng nhập email và mật khẩu. Hệ thống chuẩn hóa email, tải User cùng Roles, kiểm tra trạng thái tài khoản và so khớp mật khẩu với BCrypt hash. Nếu hợp lệ, Backend cấp Access Token và trả HTTP 200.

**Luồng ngoại lệ:** Email hoặc mật khẩu không đúng trả `ACC-007` và HTTP 401 mà không tiết lộ trường nào sai. Tài khoản `LOCKED` trả `ACC-004`; tài khoản `DISABLED` trả `ACC-006`; cả hai trường hợp dùng HTTP 403 và không cấp token.

### 2.3.5. Đặc tả UC-03 – Cập nhật hồ sơ thể trạng

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Lưu hồ sơ thể chất và dinh dưỡng làm đầu vào cho tính toán và recommendation |
| Tác nhân chính | Member |
| Tiền điều kiện | Member đã xác thực bằng JWT |
| Hậu điều kiện | Cập nhật `member_profiles` và collection; sau đó Frontend ghi Body Progress qua API độc lập |
| Business Rule | BR-13, BR-22, BR-23 |
| RESTful API | `PUT /api/v1/member/profile` |

**Luồng chính:** Member nhập thông tin giới tính, ngày sinh, chiều cao, cân nặng, mục tiêu, trình độ, mức hoạt động, số ngày tập, thời lượng buổi tập, thiết bị, nhóm cơ ưu tiên, hạn chế vận động và thông tin dinh dưỡng. Backend Profile kiểm tra dữ liệu, lưu hồ sơ, tính BMI, BMR, TDEE, calories và các chất dinh dưỡng đa lượng rồi trả response. Frontend tiếp tục gọi API Body Progress bằng cân nặng vừa lưu và ngày nghiệp vụ Việt Nam. Hai API có transaction độc lập; lỗi Progress không rollback hoặc làm mất trạng thái Profile đã lưu và có thể retry riêng.

**Luồng ngoại lệ:** Chiều cao hoặc cân nặng không dương; ngày sinh ở tương lai; số ngày tập ngoài 1–7; số bữa ngoài 1–6; enum hoặc collection sai quy định đều trả `VAL-001` và HTTP 400. Hệ thống lấy Member từ Principal, không nhận `memberId` tùy ý từ Client.

### 2.3.6. Đặc tả UC-04 – Đăng ký mới hoặc gửi yêu cầu gia hạn

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Tạo yêu cầu đăng ký mới hoặc yêu cầu gia hạn subscription hiện hành |
| Tác nhân chính | Member |
| Tiền điều kiện | Member đã đăng nhập; package còn hoạt động; thỏa điều kiện riêng của từng nhánh |
| Hậu điều kiện | Tạo Subscription `PENDING` hoặc Renewal Request `PENDING` |
| Business Rule | BR-04, BR-05, BR-13, BR-24, BR-25 |
| RESTful API | `POST /api/v1/member/subscriptions`; `POST /api/v1/member/subscriptions/{activeSubscriptionId}/renewal-requests` |

**Luồng đăng ký mới:** Member chọn package đang hoạt động. Hệ thống kiểm tra Member chưa có subscription hợp lệ và chưa có yêu cầu đăng ký `PENDING`, sau đó tạo Subscription `PENDING` cùng snapshot của package.

**Luồng gia hạn:** Member chọn subscription `ACTIVE` thuộc sở hữu của mình. Hệ thống kiểm tra package khớp và còn hoạt động, sau đó tạo Renewal Request `PENDING` mà không tạo thêm subscription `ACTIVE`.

**Luồng ngoại lệ:** Package không tồn tại trả `SUB-002`; package ngừng hoạt động trả `SUB-003`; đã có subscription hợp lệ trả `SUB-004`; subscription gia hạn không tồn tại hoặc không thuộc Member trả `SUB-005`; yêu cầu `PENDING` trùng trả `SUB-006`.

### 2.3.7. Đặc tả UC-05 – Admin xác nhận subscription

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Phê duyệt đăng ký mới hoặc xử lý yêu cầu gia hạn |
| Tác nhân chính | Admin |
| Tiền điều kiện | Admin đã đăng nhập; request ở trạng thái `PENDING` |
| Hậu điều kiện | Subscription chuyển `ACTIVE` hoặc Renewal Request chuyển `PROCESSED` |
| Business Rule | BR-03, BR-04, BR-05, BR-24, BR-25 |
| RESTful API | `POST /api/v1/admin/subscriptions/{id}/approve` |

**Luồng đăng ký mới:** Service khóa phạm vi subscription của Member, chuẩn hóa các bản ghi `ACTIVE` đã hết hiệu lực sang `EXPIRED`, sau đó kiểm tra không còn subscription hợp lệ trước khi kích hoạt request. `startDate` là ngày phê duyệt; `endDate` là mốc exclusive được tính bằng `startDate + durationMonths`.

**Luồng gia hạn:** Service khóa Renewal Request và subscription đích, xác minh subscription còn hiệu lực, cộng `durationMonths` vào `endDate`, rồi chuyển request sang `PROCESSED`. Các thay đổi hoàn thành trong cùng transaction.

Hai nhánh phê duyệt dùng chung endpoint nhưng được phân biệt bằng `requestType = NEW_SUBSCRIPTION` hoặc `requestType = RENEWAL`. Nhờ đó, Backend tải đúng loại yêu cầu ngay cả khi Subscription và Renewal Request có giá trị khóa chính trùng nhau.

**Luồng ngoại lệ:** Package đã ngừng hoạt động trả `SUB-003`; phát sinh subscription hợp lệ khác trả `SUB-004`; subscription gia hạn không còn hợp lệ trả `SUB-005`; xung đột khóa hoặc version trả `CON-001`. Transaction lỗi phải rollback toàn bộ.

### 2.3.8. Đặc tả UC-06 – Admin quản lý bài tập

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Tạo, cập nhật và xóa mềm Exercise master data |
| Tác nhân chính | Admin |
| Tiền điều kiện | Admin đã xác thực |
| Hậu điều kiện | Danh mục Exercise được cập nhật nhưng vẫn bảo toàn lịch sử |
| Business Rule | BR-03, BR-14 |
| RESTful API | `POST /api/v1/admin/exercises`; `PUT /api/v1/admin/exercises/{id}`; `DELETE /api/v1/admin/exercises/{id}` |

**Luồng chính:** Khi tạo hoặc cập nhật, Admin cung cấp tên, nhóm cơ, kiểu chuyển động, vùng cơ thể, thiết bị, độ khó, chống chỉ định và hướng dẫn. Backend chuẩn hóa tên, kiểm tra trùng và xác thực enum. Khi xóa, Backend đặt `isActive = false` thay vì xóa vật lý; Exercise bị loại khỏi danh mục hiện hành và whitelist nhưng vẫn có thể xuất hiện trong lịch sử.

**Luồng ngoại lệ:** Exercise không tồn tại trả `EXR-001`; tên đã tồn tại sau chuẩn hóa trả `EXR-002`; metadata sai trả `VAL-001`.

### 2.3.9. Đặc tả UC-07 – Tạo lịch tập và dinh dưỡng

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Tạo recommendation cá nhân hóa có kiểm soát |
| Tác nhân chính | Member |
| Tác nhân phụ | AI Provider bên ngoài |
| Tiền điều kiện | Member đã đăng nhập, hồ sơ đầy đủ và có subscription hợp lệ |
| Hậu điều kiện | Lưu Workout Plan `DRAFT`, AI Recommendation và meal suggestions hợp lệ |
| Business Rule | BR-06–08, BR-09A, BR-09C, BR-10–13, BR-23, BR-25–26 |
| RESTful API | `POST /api/v1/member/recommendations`; `PATCH /api/v1/member/workout-plans/{id}/activate` |

**Luồng chính:** Backend kiểm tra tài khoản, subscription và hồ sơ; tính BMI, BMR, TDEE, calories và các chất dinh dưỡng đa lượng; tạo exercise whitelist theo thiết bị và hạn chế vận động; làm sạch dữ liệu rồi gọi AI bằng JSON Schema. AI chỉ trả `workoutSchedule` và `mealStructure`. Backend kiểm tra toàn bộ exercise ID, số ngày, số bữa, planned values và dietary constraints. Kết quả hợp lệ được lưu trong một transaction với nguồn `AI_GENERATED`.

**Luồng fallback:** Response sai schema, sai whitelist hoặc sai planned values được từ chối toàn bộ và chuyển sang fallback đã lọc. Timeout, HTTP 429 hoặc 5xx được retry tối đa một lần trong ngân sách tổng 30 giây. Nếu vẫn thất bại, Backend tạo fallback đã lọc và hậu kiểm. Fallback thành công trả HTTP 200 với `AI_TIMEOUT` hoặc `AI_RESPONSE_INVALID`; fallback không an toàn trả `AI-001` và HTTP 502, không lưu dữ liệu một phần.

### 2.3.10. Đặc tả UC-08 – Ghi nhật ký tập luyện

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Lưu kết quả thực tế của bài tập |
| Tác nhân chính | Member |
| Tiền điều kiện | Member có subscription hợp lệ và Workout Plan `ACTIVE` |
| Hậu điều kiện | Tạo mới hoặc cập nhật Workout Log của bài tập trong ngày |
| Business Rule | BR-08, BR-09B, BR-13, BR-19, BR-25, BR-28 |
| RESTful API | `POST /api/v1/member/workout-logs` |

**Luồng chính:** Member nhập số sets, reps, RPE, mức tạ và ngày tập. Backend xác minh chi tiết giáo án thuộc plan `ACTIVE` của Member, exercise ID khớp và ngày không ở tương lai. Dữ liệu hợp lệ được lưu; nếu trùng `(member_id, log_date, exercise_id)`, hệ thống cập nhật bản ghi hiện có.

**Luồng ngoại lệ:** Actual sets ngoài 1–10, reps ngoài 1–100, RPE ngoài 1–10 hoặc mức tạ âm trả `VAL-001`. Không có subscription hợp lệ trả `SUB-001`. Tham chiếu giáo án không tồn tại hoặc không thuộc Member trả `WRK-001`.

### 2.3.11. Đặc tả UC-09 – Xem tiến độ tập luyện

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Cung cấp dữ liệu chuỗi thời gian về cân nặng, mức tạ và tần suất tập |
| Tác nhân chính | Member |
| Tiền điều kiện | Member đã đăng nhập; có hoặc chưa có dữ liệu lịch sử |
| Hậu điều kiện | Trả dữ liệu tiến độ chỉ thuộc Member hiện hành |
| Business Rule | BR-13, BR-22 |
| RESTful API | `POST /api/v1/member/body-progress`; `GET /api/v1/member/body-progress`; `GET /api/v1/member/workout-logs/exercises/{exerciseId}` |

**Luồng chính:** Backend lấy identity từ Principal, truy vấn Body Progress theo thời gian, tổng hợp mức tạ tối đa của bài tập theo ngày và đếm số ngày có workout log trong từng tuần ISO. Dữ liệu được sắp xếp tăng dần theo thời gian để Frontend hiển thị.

**Cập nhật Body Progress:** Một Member chỉ có một bản ghi trong mỗi `recordDate`. Khi ghi lại cùng ngày, Backend sử dụng atomic upsert dựa trên unique key `(member_id, record_date)` để cập nhật cân nặng và `updated_at`.

**Luồng ngoại lệ:** API không nhận `memberId` tùy ý từ Client. Mọi truy vấn phải ràng buộc theo Principal nhằm ngăn truy cập ngang hàng vào dữ liệu của Member khác.

### 2.3.12. Đặc tả UC-10 – Khóa hoặc mở khóa tài khoản

| Thuộc tính | Nội dung |
|---|---|
| Mục tiêu | Cho phép Admin kiểm soát trạng thái sử dụng tài khoản |
| Tác nhân chính | Admin |
| Tiền điều kiện | Admin đã đăng nhập; tài khoản đích tồn tại |
| Hậu điều kiện | `accountStatus` chuyển `LOCKED` hoặc `ACTIVE`; subscription không bị thay đổi |
| Business Rule | BR-03, BR-16, BR-21 |
| RESTful API | `PATCH /api/v1/admin/users/{id}/lock`; `PATCH /api/v1/admin/users/{id}/unlock` |

**Luồng chính:** Admin chọn tài khoản và thực hiện khóa hoặc mở khóa. Khi khóa, lý do được kiểm tra theo API contract và dùng cho nhật ký vận hành; việc thay đổi trạng thái không làm thay đổi subscription. Do JWT stateless, token cũ không bị thu hồi trực tiếp, nhưng request bảo vệ tiếp theo bị `AccountStatusGuard` từ chối nếu trạng thái là `LOCKED` hoặc `DISABLED`.

**Luồng ngoại lệ:** Người dùng chưa xác thực truy cập endpoint bảo vệ nhận `ACC-005` và HTTP 401. Tài khoản khóa nhận `ACC-004`; tài khoản vô hiệu hóa nhận `ACC-006`; thiếu quyền Admin nhận `AUTH-002`. Hết hạn gói tập không phải lý do để khóa tài khoản.

## 2.4. Yêu cầu chức năng

Hệ thống có 44 yêu cầu chức năng được phân chia theo module.

| Nhóm | Mã yêu cầu | Số lượng | Nội dung chính |
|---|---|---:|---|
| Authentication | FR-AUTH-01 đến FR-AUTH-05 | 5 | Đăng ký, đăng nhập, trạng thái tài khoản, RBAC và current user |
| Profile | FR-PROFILE-01 đến FR-PROFILE-04 | 4 | Xem và cập nhật hồ sơ, mục tiêu, dữ liệu dinh dưỡng |
| Subscription | FR-SUB-01 đến FR-SUB-09 | 9 | Package, đăng ký, phê duyệt, hiệu lực, gia hạn và hủy |
| Exercise | FR-EXR-01 đến FR-EXR-06 | 6 | CRUD, soft delete, tìm kiếm và whitelist |
| Workout | FR-WORKOUT-01 đến FR-WORKOUT-07 | 7 | Recommendation, fallback, plan, activation và log |
| Nutrition | FR-NUTRITION-01 đến FR-NUTRITION-06 | 6 | BMI, BMR, TDEE, macro và meal structure |
| Progress | FR-PROGRESS-01 đến FR-PROGRESS-04 | 4 | Cân nặng, cập nhật cùng ngày và dữ liệu biểu đồ |
| Administration | FR-ADMIN-01 đến FR-ADMIN-03 | 3 | Danh sách user, trạng thái tài khoản và thống kê cơ bản |
| **Tổng cộng** | | **44** | |

## 2.5. Phân tích quy trình nghiệp vụ chính

### 2.5.1. Đăng ký và phê duyệt gói tập

Member lựa chọn package đang hoạt động và gửi yêu cầu đăng ký. Trước khi tạo bản ghi, hệ thống kiểm tra Member có subscription hợp lệ hoặc yêu cầu `PENDING` hay không. Nếu đủ điều kiện, subscription được tạo ở trạng thái `PENDING` cùng snapshot tên, thời hạn và giá package.

Khi Admin phê duyệt, Service khóa phạm vi subscription của Member, chuẩn hóa bản ghi `ACTIVE` đã hết hiệu lực sang `EXPIRED`, rồi kích hoạt request mới trong cùng transaction. Thiết kế này kết hợp kiểm tra tại Service với unique constraint ở Database để chống hai subscription `ACTIVE` phát sinh đồng thời.

### 2.5.2. Gia hạn gói tập

Yêu cầu gia hạn được lưu riêng tại `subscription_renewal_requests`. Một subscription chỉ có tối đa một renewal `PENDING`. Khi được xử lý, ngày kết thúc mới bằng ngày kết thúc hiện tại cộng thời hạn package. Subscription đang hoạt động được cập nhật tại chỗ; hệ thống không tạo thêm subscription `ACTIVE` song song.

### 2.5.3. Tạo AI Recommendation

Quá trình tạo recommendation gồm kiểm tra tài khoản, kiểm tra subscription, xác thực hồ sơ, tính chỉ số tại Backend, tạo exercise whitelist, làm sạch prompt, gọi AI, hậu kiểm và lưu dữ liệu. AI response và fallback đều đi qua cùng validator. Workout Plan, AI Recommendation và meal suggestions được lưu trong cùng transaction để tránh dữ liệu một phần.

### 2.5.4. Ghi nhật ký và theo dõi tiến độ

Member chỉ được ghi log cho bài tập thuộc plan `ACTIVE` của mình và phải có subscription hợp lệ. Quyền xem dữ liệu lịch sử không bị chặn khi subscription hết hạn. Workout Log và Body Progress áp dụng update-in-place theo khóa nghiệp vụ để dữ liệu chuỗi thời gian không bị nhân bản.

## 2.6. Quy tắc nghiệp vụ

Các quy tắc nghiệp vụ xác định điều kiện mà dữ liệu và luồng xử lý phải tuân thủ, độc lập với giao diện người dùng. Mỗi quy tắc được truy vết xuống Service, Database Constraint hoặc Test Case tương ứng. Bảng sau tóm lược toàn bộ bộ quy tắc đã chốt.

| Mã | Nội dung áp dụng |
|---|---|
| BR-01 | Email phải duy nhất sau khi loại bỏ khoảng trắng ở hai đầu và chuyển thành chữ thường. |
| BR-02 | Mật khẩu chỉ được lưu dưới dạng BCrypt hash, không lưu văn bản thuần. |
| BR-03 | Chức năng quản trị chỉ dành cho tài khoản có `ROLE_ADMIN`. |
| BR-04 | Mỗi Member có tối đa một subscription `ACTIVE` và một yêu cầu đăng ký mới `PENDING`. |
| BR-05 | Package đã ngừng hoạt động không được dùng để đăng ký mới hoặc gia hạn. |
| BR-06 | Workout Plan do AI hoặc fallback tạo phải có ít nhất một ngày tập. |
| BR-07 | Mỗi Workout Day phải có ít nhất một Exercise. |
| BR-08 | `plannedRpe` nằm trong 6–9, còn `actualRpe` nằm trong 1–10. |
| BR-09A | Thông số kế hoạch gồm sets 1–5, reps 1–30, RPE 6–9 và thời gian nghỉ 30–300 giây. |
| BR-09B | Nhật ký thực tế gồm sets 1–10, reps 1–100, RPE 1–10 và mức tạ không âm. |
| BR-09C | BMI, BMR, TDEE, calories và macro do Backend tính; AI không được quyết định các giá trị này. |
| BR-10 | Mọi Exercise do AI đề xuất phải thuộc whitelist; một ngày tập không được lặp Exercise. |
| BR-11 | AI lỗi hoặc trả dữ liệu không hợp lệ phải chuyển sang fallback đã qua cùng bộ hậu kiểm. |
| BR-12 | Đề xuất AI phải kèm miễn trừ trách nhiệm y tế và chỉ có giá trị tham khảo. |
| BR-13 | Member chỉ được truy cập hồ sơ, nhật ký và tiến độ thuộc tài khoản của mình. |
| BR-14 | Exercise được xóa mềm bằng `isActive = false` để giữ dữ liệu lịch sử. |
| BR-15 | Tài khoản đăng ký công khai được tạo ở trạng thái `ACTIVE` nhưng chưa có subscription. |
| BR-16 | Tài khoản `LOCKED` không được đăng nhập hoặc sử dụng endpoint bảo vệ. |
| BR-17 | Dọn tài khoản chờ xác thực quá 24 giờ chỉ áp dụng nếu bổ sung xác nhận email trong phạm vi Should-have. |
| BR-18 | Mật khẩu dài 8–72 ký tự, có ít nhất một chữ hoa và một chữ số, không có khoảng trắng ở biên. |
| BR-19 | Workout Log trùng `(memberId, logDate, exerciseId)` được cập nhật tại chỗ. |
| BR-20 | Email phải được chuẩn hóa trước mọi thao tác đăng ký, đăng nhập và tìm kiếm. |
| BR-21 | Tài khoản `DISABLED` bị từ chối đăng nhập và mọi request yêu cầu xác thực. |
| BR-22 | Mỗi Member chỉ có một Body Progress trong một ngày; ghi lại cùng ngày dùng atomic upsert. |
| BR-23 | Hồ sơ thể trạng, enum và collection phải vượt qua validation trước khi lưu hoặc gửi sang AI. |
| BR-24 | Gia hạn dùng Renewal Request `PENDING` và cập nhật `endDate`, không tạo subscription `ACTIVE` mới. |
| BR-25 | Subscription chỉ hợp lệ khi `status = ACTIVE` và `startDate <= currentDate < endDate`. |
| BR-26 | Workout Plan chuyển theo `DRAFT → ACTIVE → ARCHIVED`; mỗi Member chỉ có một plan `ACTIVE`. |
| BR-27 | Package phải thỏa quy tắc về tên, thời hạn, giá, mô tả và trạng thái hoạt động. |
| BR-28 | Workout Log chỉ được tham chiếu Exercise thuộc plan `ACTIVE` của chính Member; ngày log không ở tương lai. |

Các giới hạn định lượng được bảo vệ ở nhiều tầng. DTO từ chối request sai ngay tại biên API; Service kiểm tra trạng thái, quyền sở hữu và quan hệ giữa các tài nguyên; Database dùng CHECK, UNIQUE và FOREIGN KEY làm lớp bảo vệ cuối. Việc lặp lại có chủ đích này giảm khả năng dữ liệu không hợp lệ lọt vào hệ thống khi có request đồng thời hoặc khi một luồng Service bị gọi sai cách.

## 2.7. Yêu cầu phi chức năng

| Mã | Yêu cầu chính |
|---|---|
| NFR-01 | API nội bộ phản hồi không quá 800 ms trong môi trường demo |
| NFR-02 | Endpoint AI có tổng ngân sách tối đa 30 giây |
| NFR-03 | Tính toán sinh học hoàn thành trong 50 ms |
| NFR-04 | Circuit Breaker dùng cửa sổ 5, ngưỡng lỗi 50%, trạng thái OPEN 60 giây |
| NFR-05 | Ghi nhiều bảng phải nằm trong một transaction |
| NFR-06 | JWT secret tối thiểu 32 byte và lấy từ environment |
| NFR-07 | Tài nguyên cá nhân được truy vấn theo Principal |
| NFR-08 | Dữ liệu gửi AI phải qua allowlist và sanitizer |
| NFR-09 | Hệ thống có thể khởi chạy bằng `docker compose up --build` |
| NFR-10 | Có dữ liệu mẫu đủ cho luồng demo |
| NFR-11 | Backend tuân thủ Modular Layered Monolith |
| NFR-12 | RESTful API được mô tả bằng SpringDoc OpenAPI |
| NFR-13 | Mỗi lần gọi AI tối đa 15 giây và retry tối đa một lần |
| NFR-14 | Không ghi password, token, secret hoặc hồ sơ nhạy cảm vào log |

## 2.8. Ma trận truy vết yêu cầu

Mỗi yêu cầu chức năng được liên kết với Use Case, Business Rule, API và bảng dữ liệu liên quan. Toàn bộ 44 FR đã được đối chiếu trong hồ sơ đặc tả API để kiểm tra một yêu cầu đã được phân tích, thiết kế và chuẩn bị tiêu chí kiểm thử hay chưa. Bảng sau trình bày các liên kết tiêu biểu:

| Use Case | FR chính | BR tiêu biểu | API | Nhóm dữ liệu |
|---|---|---|---|---|
| UC-01 | FR-AUTH-01 | BR-01, 02, 15, 18, 20 | Register | Auth |
| UC-03 | FR-PROFILE-02–04 | BR-13, 22, 23 | Member Profile | Profile, Progress |
| UC-04–05 | FR-SUB-04–08 | BR-04, 05, 24, 25 | Membership | Membership |
| UC-07 | FR-EXR-06, FR-WORKOUT-01–05, FR-NUTRITION-01–06 | BR-09A, 09C, 10–12, 25–26 | Recommendation | Exercise, Workout, AI |
| UC-08–09 | FR-WORKOUT-06–07, FR-PROGRESS-01–04 | BR-09B, 13, 19, 22, 28 | Workout Log, Progress | Workout, Progress |
| UC-10 | FR-AUTH-03, FR-ADMIN-02 | BR-03, 16, 21 | Admin User Status | Auth |

# CHƯƠNG 3. THIẾT KẾ HỆ THỐNG

## 3.1. Thiết kế kiến trúc tổng thể

Hệ thống gồm React Frontend, Spring Boot Backend, MySQL Database và AI Provider bên ngoài. Frontend gửi yêu cầu HTTP theo hợp đồng RESTful API, kèm Bearer JWT khi truy cập tài nguyên bảo vệ. Backend xử lý bảo mật, nghiệp vụ và truy cập dữ liệu. AI Provider chỉ nhận dữ liệu đã được giới hạn và không kết nối trực tiếp với Database.

Kiến trúc Modular Layered Monolith được lựa chọn vì phù hợp với phạm vi 9 tuần, 32 API contract và các transaction liên quan nhiều bảng. Các module cùng chạy trong một ứng dụng Spring Boot nhưng được phân chia theo miền nghiệp vụ gồm `auth`, `member`, `membership`, `exercise`, `recommendation`, `workout` và `progress`. Package `common` chỉ chứa thành phần kỹ thuật dùng chung.

Controller tiếp nhận request, thực hiện validation đầu vào, lấy Principal và trả DTO. Service sở hữu nghiệp vụ, transaction và kiểm tra quyền sở hữu. Repository thực hiện truy vấn dữ liệu. Policy, Guard và Validator được sử dụng cho các quy tắc cần tái sử dụng. Adapter chỉ xuất hiện tại ranh giới AI Provider.

### 3.1.1. Đánh giá lựa chọn kiến trúc

Ưu điểm của Modular Layered Monolith là quy trình build và triển khai đơn giản, transaction không phải đi qua mạng và cấu trúc module vẫn giữ được ranh giới nghiệp vụ. Hạn chế là các module dùng chung một tiến trình và cơ sở dữ liệu, nên cần kiểm soát phụ thuộc package để tránh liên kết chéo. Với quy mô MVP, lựa chọn này phù hợp hơn microservice, CQRS hoặc Event Sourcing.

## 3.2. Thiết kế cơ sở dữ liệu vật lý

### 3.2.1. Nguyên tắc thiết kế

Database sử dụng MySQL 8 với InnoDB, `utf8mb4` và `utf8mb4_unicode_ci`. Tên bảng, cột, constraint và index dùng `snake_case`; thuộc tính Java dùng `camelCase`. Bảng Entity nghiệp vụ dùng khóa chính `BIGINT AUTO_INCREMENT`; bảng liên kết và collection dùng khóa ghép có ý nghĩa nghiệp vụ.

Enum được lưu bằng `VARCHAR` và ánh xạ bằng `EnumType.STRING`. Audit timestamp sử dụng `TIMESTAMP(6)` theo UTC; ngày nghiệp vụ dùng SQL `DATE` được xác định theo `Asia/Ho_Chi_Minh`. Cả 29 bảng hiện hành đều có `created_at` và `updated_at`.

### 3.2.2. Phân rã Flyway Migration

| Migration | Nội dung | Số bảng |
|---|---|---:|
| V1 | `users`, `roles`, `user_roles` | 3 |
| V2 | Member Profile và năm collection tables | 6 |
| V3 | Package, subscription, renewal request | 3 |
| V4 | Exercise và bốn collection tables | 5 |
| V5 | Workout plan, day, detail, session và log | 5 |
| V6 | AI recommendation và meal suggestion | 2 |
| V7 | Body Progress | 1 |
| V8 | Seed `ROLE_ADMIN`, `ROLE_MEMBER`, `ROLE_PT` | 0 |
| V9 | Mục tiêu kép, cân nặng đích và thành phần cơ/mỡ | 1 |
| V10 | Ghi chú hạn chế vận động tự nhập | 0 |
| V11 | Quan hệ phân công PT-Member tối thiểu | 1 |
| V12–V13 | Hardening thời hạn tháng và cancellation | 0 |
| V14–V15 | Seed và hiệu chỉnh Exercise Library | 0 |
| V16 | Notification Center | 1 |
| V17 | Role transition audit và `role_version` | 1 |
| **Tổng cộng hiện hành** | | **29** |

Flyway là nguồn sở hữu DDL duy nhất. Migration đã áp dụng không được sửa; thay đổi schema phải tạo migration mới. Hibernate chỉ chạy `validate` để phát hiện sai lệch giữa Entity và schema.

### 3.2.3. Danh sách 29 bảng vật lý hiện hành

| Phân hệ | Bảng |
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

### 3.2.4. Quan hệ và lực lượng kết hợp

| Nhóm quan hệ | Cardinality | Ý nghĩa thiết kế |
|---|---|---|
| `users` – `member_profiles` | `1 – 0..1` | Một User có thể chưa hoàn thiện hồ sơ; mỗi Member Profile thuộc đúng một User. |
| `users` – `user_roles` – `roles` | `1 – 0..N – 1` | `user_roles` phân rã quan hệ nhiều-nhiều giữa User và Role, đồng thời lưu auditing. |
| `member_profiles` – sáu bảng collection | `1 – 0..N` | Mục tiêu, thiết bị, nhóm cơ, hạn chế vận động, dị ứng và thực phẩm loại trừ phụ thuộc hoàn toàn vào hồ sơ. |
| `users`/`membership_packages` – `member_subscriptions` | `1 – 0..N` | Mỗi Subscription thuộc một Member và một Package; một Member có thể có nhiều bản ghi theo lịch sử nhưng chỉ một bản hợp lệ tại một thời điểm. |
| `users` – `member_subscriptions` qua người duyệt/người hủy | `0..1 – 0..N` | Người duyệt hoặc hủy là Admin tùy chọn trên mỗi Subscription; một Admin có thể xử lý nhiều bản ghi. |
| `member_subscriptions` – `subscription_renewal_requests` | `1 – 0..N` | Một Subscription có thể được gia hạn nhiều lần theo lịch sử nhưng chỉ có một Renewal Request `PENDING` tại một thời điểm. |
| `users` – `pt_member_assignments` | `1 – 0..N` theo hai vai trò | Một PT hoặc Member có thể xuất hiện trong nhiều assignment; service kiểm tra đúng `ROLE_PT`/`ROLE_MEMBER`, còn FK bảo vệ tham chiếu User. |
| `exercises` – bốn bảng metadata | `1 – 0..N` | Nhóm cơ phụ, thiết bị, vùng cơ thể và chống chỉ định là các tập giá trị phụ thuộc Exercise. |
| `users` – `workout_plans` – `workout_days` | `1 – 0..N – 1..N` | Member có nhiều giáo án theo lịch sử; giáo án hợp lệ do AI hoặc fallback tạo phải có ít nhất một ngày tập. |
| `workout_days` – `workout_plan_exercises` – `exercises` | `1 – 1..N – 1` | Mỗi ngày có ít nhất một chi tiết bài tập; mỗi chi tiết tham chiếu đúng một Exercise. |
| `users`/`workout_days` – `workout_sessions` | `1 – 0..N` | Mỗi buổi tập thực tế thuộc một Member và được lập từ một Workout Day. |
| `workout_sessions` – `workout_logs` | `1 – 1..N` | Một Session chứa các log thực tế; composite foreign key giữ `member_id` và ngày log khớp Session. |
| `users` – `body_progress` | `1 – 0..N` | Member có chuỗi dữ liệu thể trạng theo ngày, duy nhất theo `(member_id, record_date)`. |
| `users`/`workout_plans` – `ai_recommendations` | `1 – 0..N`; `1 – 0..1` | Member có thể tạo nhiều recommendation; một Workout Plan có tối đa một AI Recommendation do `workout_plan_id` là unique. |
| `ai_recommendations` – `nutrition_meal_suggestions` | `1 – 1..N` | Recommendation hợp lệ phải có số bữa đúng `mealsPerDay`; mỗi bữa thuộc đúng một recommendation. |
| `users` – `notifications` | `1 – 0..N` | Mỗi notification thuộc đúng một recipient; API luôn giới hạn theo principal. |
| `role_transition_audits` – User snapshot | Không FK | Actor/target lưu ID snapshot để vẫn audit được request thất bại khi target không tồn tại. |

Các lực lượng `1..N` đối với Workout Day, Workout Plan Exercise, Workout Log và Meal Suggestion là ràng buộc nghiệp vụ được kiểm tra tại Service hoặc Validator. Khóa ngoại chỉ bảo đảm chiều bản ghi con thuộc về một bản ghi cha, không tự bảo đảm bản ghi cha luôn có ít nhất một bản ghi con.

### 3.2.5. Ràng buộc toàn vẹn quan trọng

Generated column kết hợp unique constraint bảo đảm mỗi Member có tối đa một subscription `ACTIVE`, một yêu cầu đăng ký mới `PENDING` và một Workout Plan `ACTIVE`. Renewal Request có unique key để giới hạn một request `PENDING` trên mỗi subscription.

`body_progress` có unique key `(member_id, record_date)`. `workout_logs` có unique key `(member_id, log_date, exercise_id)`. Composite foreign key giữa Workout Log và Workout Session bảo đảm Member và ngày log không lệch khỏi session sở hữu.

Check constraint bảo vệ enum, trạng thái và giới hạn dữ liệu. Các bảng dễ xung đột gồm `member_subscriptions`, `subscription_renewal_requests` và `workout_plans` có cột `version` phục vụ Optimistic Locking.

Baseline V1–V8 đã được đối chiếu với metadata MySQL 8, ghi nhận 25 bảng, 54
CHECK constraints, 34 khóa ngoại và 18 unique constraints. Sau V9–V10, gate M2
xác nhận schema version 10 có 26 bảng. Flyway V11 của M3 bổ sung
`pt_member_assignments`, đưa schema tại mốc M3 lên version 11 với 27 bảng; Flyway
và Hibernate validate thành công.

### 3.2.6. Bảo toàn lịch sử (History Retention)

User có dữ liệu nghiệp vụ không bị xóa cứng mà chuyển sang `LOCKED` hoặc `DISABLED`. Package và Exercise được vô hiệu hóa bằng `is_active = false`. Workout Plan cũ chuyển sang `ARCHIVED`. Khóa ngoại đến dữ liệu lịch sử dùng `ON DELETE RESTRICT`; `ON DELETE CASCADE` chỉ áp dụng cho bảng liên kết hoặc collection không tồn tại độc lập.

Thiết kế này giữ được subscription, workout plan, workout log, Body Progress và recommendation đã phát sinh. Đổi lại, truy vấn danh mục hiện hành và truy vấn lịch sử cần được tách rõ, đặc biệt khi đọc Exercise đã bị xóa mềm.

## 3.3. Thiết kế ORM Mapping

### 3.3.1. BaseEntity và JPA Auditing

Thiết kế ORM đích xác định 17 bảng nghiệp vụ được ánh xạ thành Entity dùng `BaseEntity` hoặc JPA Auditing để quản lý `createdAt` và `updatedAt`. `@CreatedDate` ghi thời điểm tạo; `@LastModifiedDate` ghi thời điểm cập nhật. Mười bảng collection không có vòng đời độc lập được thiết kế bằng `@ElementCollection`; timestamp của các bảng này do MySQL điền trong cùng transaction. Đến Ngày 22, source đã hiện thực 10 Entity, gồm `Exercise` và bốn collection metadata; 7 Entity Workout/AI thuộc các mốc sau.

### 3.3.2. Danh sách Entity và Element Collection

Danh sách thiết kế gồm 17 Entity: `User`, `Role`, `UserRole`, `MemberProfile`, `MembershipPackage`, `MemberSubscription`, `SubscriptionRenewalRequest`, `PtMemberAssignment`, `Exercise`, `WorkoutPlan`, `WorkoutDay`, `WorkoutPlanExercise`, `WorkoutSession`, `WorkoutLog`, `BodyProgress`, `AiRecommendation` và `NutritionMealSuggestion`.

Mười collection tables gồm sáu bảng của Member Profile và bốn bảng metadata của Exercise. Cách ánh xạ này phù hợp với các tập giá trị không có vòng đời độc lập, đồng thời giữ schema chuẩn hóa để lọc theo mục tiêu, thiết bị, nhóm cơ và chống chỉ định.

### 3.3.3. Mapping phân hệ Auth

`UserRole` được xây dựng thành Entity riêng thay vì dùng `@ManyToMany` trực tiếp vì bảng `user_roles` có auditing và có khả năng bổ sung metadata cấp quyền trong tương lai. `UserRoleId` là khóa phức hợp gồm `userId` và `roleId`, được ánh xạ bằng `@EmbeddedId` cùng `@MapsId`.

Các quan hệ ưu tiên `FetchType.LAZY`. Riêng luồng Security cần User cùng Roles nên `UserRepository` dùng fetch join để nạp dữ liệu trong một truy vấn, tránh vấn đề truy vấn N+1 (N+1 Select Problem).

### 3.3.4. Fetch, cascade và soft delete

Cascade chỉ được dùng khi vòng đời bản ghi con phụ thuộc hoàn toàn vào bản ghi cha. Dữ liệu lịch sử không dùng cascade remove từ User, Package hoặc Exercise. Exercise và Membership Package dùng soft delete; truy vấn lịch sử cần đọc bản ghi inactive bằng DTO projection phù hợp thay vì phụ thuộc vào filter của danh mục hiện hành.

## 3.4. Thiết kế RESTful API

### 3.4.1. Quy ước chung

Toàn bộ endpoint sử dụng prefix `/api/v1`, trao đổi `application/json` và xác thực bằng Bearer JWT. Timestamp trả theo UTC ISO-8601; ngày nghiệp vụ dùng `yyyy-MM-dd`. Tham số phân trang bắt đầu từ `page = 0`, còn `size` nằm trong khoảng 1–100.

Thiết kế sử dụng `GET` để truy vấn, `POST` để tạo tài nguyên hoặc khởi phát nghiệp vụ, `PUT` để cập nhật đầy đủ, `PATCH` để chuyển trạng thái và `DELETE` cho thao tác vô hiệu hóa tài nguyên. Các endpoint trạng thái như `approve`, `activate`, `lock` và `unlock` phản ánh cách tiếp cận RESTful thực dụng đối với nghiệp vụ có lệnh chuyển trạng thái rõ ràng.

### 3.4.2. Phân nhóm 32 API

| Nhóm | Số API |
|---|---:|
| Auth | 3 |
| Member Profile | 2 |
| Membership | 9 |
| Exercise | 5 |
| Recommendation | 2 |
| Workout Plan | 2 |
| Workout Log | 3 |
| Body Progress | 2 |
| Admin | 4 |
| **Tổng cộng** | **32** |

### 3.4.3. Định dạng phản hồi và mã lỗi

Hợp đồng API quy định phản hồi thành công bằng `ApiResponse<T>`, lỗi bằng `ErrorResponse` và dữ liệu phân trang bằng `PageResponse<T>`. Controller chỉ nhận và trả DTO, không serialize JPA Entity. Registry hiện có 21 mã lỗi và hai mã cảnh báo fallback là `AI_TIMEOUT`, `AI_RESPONSE_INVALID`.

HTTP 400 dành cho validation; 401 cho thiếu hoặc sai thông tin xác thực; 403 cho thiếu quyền, trạng thái tài khoản hoặc điều kiện subscription; 404 cho tài nguyên không tồn tại; 409 cho trùng dữ liệu và xung đột trạng thái. Error Code Registry được giữ ổn định để Frontend xử lý theo mã thay vì phụ thuộc vào nội dung thông báo.

## 3.5. Thiết kế bảo mật

Hệ thống sử dụng Spring Security 6 và JWT stateless. `JwtAuthenticationFilter` xác minh chữ ký, hạn dùng và nạp identity cùng Roles. Filter không quyết định `accountStatus` và không kiểm tra subscription.

`AccountStatusGuard` đọc trạng thái hiện hành của tài khoản. Tài khoản `LOCKED` hoặc `DISABLED` bị từ chối ngay cả khi token được cấp trước đó vẫn còn hạn. RBAC kiểm tra quyền Admin hoặc Member; Service tiếp tục kiểm tra ownership trong truy vấn nghiệp vụ.

`SubscriptionGuard` chỉ áp dụng cho tạo recommendation, kích hoạt giáo án và ghi workout log mới. Điều kiện là `status = ACTIVE` và `startDate <= currentDate < endDate`. Member hết hạn gói vẫn được đăng nhập, xem dữ liệu lịch sử và gửi yêu cầu gia hạn.

JWT secret phải có tối thiểu 32 byte và được lấy từ environment. Token chỉ chứa subject là email, danh sách roles, thời điểm phát hành và hết hạn; không chứa password, dữ liệu thể trạng hoặc recommendation.

Phản hồi bảo mật được chuẩn hóa: token thiếu, sai hoặc hết hạn trả `ACC-005` và HTTP 401; không đủ role trả `AUTH-002`; tài khoản `LOCKED` trả `ACC-004`; tài khoản `DISABLED` trả `ACC-006` và HTTP 403.

## 3.6. Thiết kế trạng thái và kiểm soát đồng thời

### 3.6.1. Vòng đời Subscription

Subscription có bốn trạng thái `PENDING`, `ACTIVE`, `EXPIRED` và `CANCELLED`. Yêu cầu mới bắt đầu từ `PENDING`; sau khi Admin phê duyệt chuyển sang `ACTIVE`. Bản ghi hết hiệu lực chuyển sang `EXPIRED`. Yêu cầu chưa duyệt hoặc subscription đang hoạt động có thể chuyển sang `CANCELLED` theo nghiệp vụ.

Renewal Request có hai trạng thái `PENDING` và `PROCESSED`. Duyệt gia hạn chỉ cập nhật `endDate` của subscription hiện hành, không tạo subscription `ACTIVE` mới.

### 3.6.2. Vòng đời Workout Plan

Workout Plan có ba trạng thái `DRAFT`, `ACTIVE` và `ARCHIVED`. Recommendation tạo plan `DRAFT`. Khi Member kích hoạt plan mới, plan `ACTIVE` trước đó được chuyển sang `ARCHIVED` trong cùng transaction. Unique generated key ở Database bảo đảm chỉ có một plan `ACTIVE` trên mỗi Member.

### 3.6.3. Transaction và cơ chế khóa lạc quan (Optimistic Locking)

Cơ chế khóa lạc quan phát hiện hai request cùng cập nhật một bản ghi dựa trên cột `version`. Với transition liên quan nhiều dòng, Service kết hợp transaction, khóa theo phạm vi Member và unique constraint. Xung đột trả `CON-001` cùng HTTP 409; Client phải tải lại trạng thái trước khi thử lại.

Ưu điểm của cách kết hợp này là vừa phát hiện stale update ở tầng ORM, vừa có lớp bảo vệ cuối tại Database. Hạn chế là Service cần xác định thứ tự lấy khóa nhất quán để giảm nguy cơ chờ khóa kéo dài.

## 3.7. Thiết kế cấu trúc và điều hướng giao diện Web

Frontend chưa được hiện thực ở giai đoạn Ngày 1–5, vì vậy nội dung dưới đây là cấu trúc thông tin logic được suy ra trực tiếp từ phạm vi MVP, ma trận phân quyền và 32 API contract. Thiết kế không ấn định URL hoặc tên component React khi mã nguồn Frontend chưa tồn tại.

### 3.7.1. Phân vùng chức năng

| Phân vùng | Màn hình logic | Chức năng và dữ liệu chính |
|---|---|---|
| Công khai | Thông tin chung, danh sách gói tập, đăng ký, đăng nhập | Xem Package đang hoạt động; tạo tài khoản `ROLE_MEMBER`; nhận JWT khi đăng nhập. |
| Member | Tổng quan cá nhân, hồ sơ thể trạng, gói tập hiện hành, thư viện bài tập, đề xuất AI, giáo án hiện hành, nhật ký tập luyện, tiến độ | Sử dụng dữ liệu của chính Member; các chức năng cao cấp chịu kiểm tra Subscription. |
| Admin | Số liệu tổng hợp, tài khoản, gói tập, yêu cầu Subscription, thư viện bài tập | Quản lý master data, phê duyệt/hủy Subscription và khóa/mở khóa tài khoản. |

Không tạo phân vùng PT trong Sitemap của MVP. `ROLE_PT` chỉ tồn tại trong RBAC để chuẩn bị mở rộng; việc đưa màn hình PT vào sơ đồ hiện tại sẽ làm sai phạm vi đã chốt.

### 3.7.2. Luồng người dùng trọng tâm

**Luồng khởi tạo và sử dụng của Member:** Anonymous Guest xem gói tập hoặc đăng ký tài khoản, sau đó đăng nhập và hoàn thiện hồ sơ thể trạng. Member chọn Package, gửi yêu cầu đăng ký và theo dõi trạng thái `PENDING`. Sau khi Admin phê duyệt, Subscription chuyển sang `ACTIVE`; Member có thể yêu cầu recommendation, xem Workout Plan `DRAFT`, kích hoạt giáo án, ghi Workout Log và xem tiến độ. Luồng này kết nối UC-01, UC-02, UC-03, UC-04, UC-05, UC-07, UC-08 và UC-09.

**Luồng gia hạn:** Member đang có Subscription hợp lệ gửi Renewal Request. Admin xử lý request bằng nhánh `requestType = RENEWAL`; hệ thống cộng `durationMonths` vào `endDate` hiện hành và chuyển request sang `PROCESSED`, không tạo thêm Subscription `ACTIVE`.

**Luồng quản trị:** Admin đăng nhập, quản lý Package và Exercise, xử lý yêu cầu Subscription, xem danh sách User và thay đổi trạng thái tài khoản. Khi tài khoản bị khóa, Subscription không thay đổi; request bảo vệ tiếp theo của tài khoản đó bị `AccountStatusGuard` từ chối.

### 3.7.3. Quy tắc điều hướng và trạng thái giao diện

- Người chưa xác thực chỉ truy cập phân vùng công khai. Request tới tài nguyên bảo vệ không có token hợp lệ nhận HTTP 401 với `ACC-005`.
- Member và Admin sử dụng layout riêng theo role. Truy cập sai phân vùng nhận HTTP 403 với `AUTH-002`; giao diện không chỉ dựa vào việc ẩn menu mà phải xử lý response từ Backend.
- Tài khoản `LOCKED` hoặc `DISABLED` không được tiếp tục dùng màn hình bảo vệ, kể cả khi JWT cũ còn hạn.
- Không có Subscription hợp lệ chỉ chặn tạo recommendation, kích hoạt giáo án và ghi log mới. Member vẫn được xem lịch sử, cập nhật hồ sơ và thực hiện luồng đăng ký hoặc gia hạn phù hợp.
- Màn hình Recommendation phải có trạng thái đang xử lý tối đa theo ngân sách 30 giây, phân biệt nguồn `AI_GENERATED` và `FALLBACK_TEMPLATE`, hiển thị `warningCode` khi fallback và luôn hiển thị miễn trừ trách nhiệm y tế.
- Các màn hình danh sách phải có trạng thái tải dữ liệu, rỗng, validation, không có quyền và lỗi hệ thống; phân trang tuân theo `page = 0`, `size = 1–100` của API contract.

## 3.8. Thiết kế miền Member Profile

### 3.8.1. Phạm vi dữ liệu hồ sơ

`MemberProfile` là aggregate lưu dữ liệu nền để cá nhân hóa lịch tập và dinh dưỡng. Phần thông tin sinh học gồm giới tính, ngày sinh, chiều cao và cân nặng. Phần tập luyện gồm mục tiêu, trình độ, mức vận động, số buổi mỗi tuần, thời lượng tối đa, thiết bị sẵn có, nhóm cơ ưu tiên và hạn chế vận động. Phần dinh dưỡng gồm chế độ ăn, số bữa mỗi ngày, thực phẩm gây dị ứng và thực phẩm loại trừ.

Ngày 12 chỉ triển khai persistence và API đọc. Các chỉ số BMI, BMR, TDEE, calories và chất dinh dưỡng đa lượng chưa được ghép vào response vì thuộc Calculator Ngày 13. Member mới chưa có hồ sơ là trạng thái hợp lệ; hệ thống không tự sinh dữ liệu thể trạng giả.

### 3.8.2. Ánh xạ Entity và sáu collection table hiện hành

Một User có tối đa một `MemberProfile`, được bảo vệ bằng unique constraint `uk_member_profiles_user(user_id)`. Quan hệ JPA dùng `@OneToOne(fetch = LAZY)` và không cascade remove User. Entity kế thừa `BaseEntity` để sử dụng timestamp auditing.

Sáu tập giá trị không có vòng đời độc lập được ánh xạ bằng `@ElementCollection`: `member_fitness_goals`, `member_available_equipment`, `member_target_muscle_groups`, `member_injury_constraints`, `member_food_allergies` và `member_excluded_foods`. Các collection dùng `Set` để loại phần tử trùng; enum được lưu bằng chuỗi để giá trị Java khớp trực tiếp với CHECK constraint trong migration. Thiết kế này không thêm Entity không cần thiết và vẫn cho phép Database lọc theo mục tiêu, thiết bị, nhóm cơ hoặc chống chỉ định.

### 3.8.3. Ownership dựa trên Principal

Endpoint hồ sơ không nhận `memberId` từ path, query hoặc request body. `MemberProfileService` lấy User ID từ `AuthenticatedUserPrincipal` trong Security Context, gọi `AccountStatusGuard` trước nghiệp vụ rồi truy vấn profile bằng chính ID đó. Cách thực hiện này ngăn Client thay ID để đọc hồ sơ của người khác và giữ kiểm tra ownership tại Backend.

`/api/v1/member/**` yêu cầu `ROLE_MEMBER`. Token thiếu, sai hoặc hết hạn trả `ACC-005`; tài khoản `LOCKED` hoặc `DISABLED` bị Guard chặn bằng `ACC-004` hoặc `ACC-006`; role không phù hợp trả `AUTH-002`. Khi profile chưa tồn tại, Backend trả HTTP 404 với `PROF-001` thay vì trả object rỗng hoặc tạo dữ liệu giả.

## 3.9. Thiết kế SubscriptionGuard và đồng bộ hết hạn

Hệ thống không dùng riêng cột `status` để quyết định quyền sử dụng dịch vụ.
`SubscriptionGuard` truy vấn subscription của Member tại từng request yêu cầu
quyền cao cấp và chỉ chấp nhận khi đồng thời thỏa `status = ACTIVE`,
`startDate <= businessDate` và `businessDate < endDate`. Ngày nghiệp vụ được xác
định bằng `Clock` theo `Asia/Ho_Chi_Minh`; vì `endDate` là exclusive, gói có
`endDate = businessDate` đã hết hiệu lực. Khi không có gói hợp lệ, API trả HTTP
403 với mã `SUB-001`. Guard không chặn đăng nhập hoặc đọc lịch sử và luôn phối
hợp với `AccountStatusGuard` để giữ riêng trạng thái tài khoản và hiệu lực gói.

Scheduled job chạy hằng ngày bằng cron cấu hình qua biến môi trường. Job bulk
update các bản ghi `ACTIVE` có `endDate <= businessDate` sang `EXPIRED`, không
xóa subscription và không thay đổi `users.account_status`. Điều kiện update chỉ
nhắm `ACTIVE` giúp job idempotent; việc phân quyền vẫn do `SubscriptionGuard`
quyết định nên không phụ thuộc thời điểm scheduler chạy.

## 3.10. Quan hệ PT-Member và truy vấn cảnh báo

Flyway V11 bổ sung `pt_member_assignments` gồm khóa ngoại tới User PT và Member,
cờ `is_active`, thời điểm phân công và auditing. Hai khóa ngoại dùng
`ON DELETE RESTRICT`; unique theo cặp PT-Member hỗ trợ soft-unassign và tái kích
hoạt mà không tạo dữ liệu trùng. Service xác minh User tồn tại và có đúng
`ROLE_PT` hoặc `ROLE_MEMBER` trước khi lưu. Va chạm unique do hai request đồng
thời được ánh xạ thành lỗi `VAL-001`, không để lộ ngoại lệ persistence.

Admin quản lý assignment qua ba API tạo, ngừng và xem danh sách. PT không truyền
`ptId`; Backend lấy ID từ `AuthenticatedUserPrincipal` và join assignment active,
do đó PT không thể xem Member của PT khác. Phạm vi PT hiện tại chỉ là read-only
expiry view, không gồm chat, hồ sơ sức khỏe, duyệt/gia hạn subscription hoặc điều
chỉnh giáo án.

Danh sách cảnh báo chỉ chứa subscription `ACTIVE` có
`1 <= daysRemaining <= 30`, với `daysRemaining = endDate - businessDate`, sắp
xếp tăng dần. Mức cảnh báo gồm `URGENT` (1-5), `EXPIRING_SOON` (6-15) và
`EARLY_WARNING` (16-30). Response dùng họ tên và email hiện có của Member, không
tự tạo dữ liệu số điện thoại.

# CHƯƠNG 4. TRIỂN KHAI HỆ THỐNG

## 4.1. Công nghệ và môi trường triển khai

Backend sử dụng Java 21 và Spring Boot 3.4.3. Các dependency chính đã cấu hình gồm Spring Web, Spring Data JPA, Spring Validation, Spring Security, Spring Boot Actuator, MySQL Connector, Flyway Core, Flyway MySQL, SpringDoc OpenAPI 2.8.8, Lombok và JJWT 0.12.6. Kiểm thử sử dụng JUnit 5, Mockito, Spring Security Test và MockMvc thông qua Spring Boot Test.

Frontend sử dụng React, TypeScript, React Router, TanStack Query và Axios. M1 đã hoàn thành Auth/RBAC shell; Ngày 12 bổ sung Member layout và Profile shell desktop/laptop. Docker và Resilience4j vẫn thuộc các milestone tiếp theo.

### 4.1.1. Phạm vi hiện thực đến hết Ngày 5 (27/07/2026)

| Hạng mục | Trạng thái | Minh chứng hiện có |
|---|---|---|
| Đặc tả yêu cầu và API | Đã hoàn thành thiết kế | 44 FR, 14 NFR, 10 Use Case, 34 Acceptance Criteria và 32 API contract |
| Cơ sở dữ liệu vật lý | Đã hiện thực | Tại Ngày 5, tám Flyway Migration tạo baseline 25 bảng và seed ba role hệ thống |
| ORM | Hiện thực một phần | `BaseEntity`, hai Enum, ba Entity Auth, một Embeddable ID và hai Repository |
| Security/JWT | Đã hoàn thành phần nền | Security Filter Chain, JWT, UserDetails, Account Status Guard và phản hồi 401/403 |
| RESTful API nghiệp vụ | Chưa hiện thực | Chưa có Register, Login, `/users/me` hoặc controller nghiệp vụ |
| Frontend, AI và Docker | Chưa hiện thực | Thuộc các milestone tiếp theo |

Bảng trạng thái trên được dùng để phân biệt kết quả đã có trong mã nguồn với nội dung mới dừng ở mức yêu cầu hoặc thiết kế. Các chức năng chưa hiện thực không được sử dụng làm kết quả đánh giá của giai đoạn này.

## 4.2. Triển khai Persistence Layer

### 4.2.1. Cấu hình Database và Flyway

Datasource nhận thông tin kết nối từ `DB_URL` hoặc các biến `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` và `DB_PASSWORD`. Mật khẩu không có fallback trong source code. Kết nối đặt timezone UTC; Hibernate dùng `ddl-auto=validate` và `open-in-view=false`. Để integration test local có thể chạy tái lập bằng Maven, test resources import optional file `.env` đã bị Git ignore; cơ chế này không nằm trong artifact runtime và environment của CI/production vẫn là nguồn cấu hình ưu tiên.

Flyway được bật tại `classpath:db/migration`. Baseline Ngày 5 dùng V1–V8 với 25 bảng; V9–V15 mở rộng và hardening Profile, Membership, PT và Exercise; V16 thêm Notification Center, V17 thêm role audit và `role_version`. Mười bảy migration hiện quản lý 29 bảng vật lý, seed ba role hệ thống và 36 bài tập. Flyway/Hibernate đã xác nhận schema version 17 trên MySQL local và Docker smoke.

### 4.2.2. JPA Auditing và ORM Auth đã triển khai

`JpaAuditingConfiguration` bật `@EnableJpaAuditing`. `BaseEntity` dùng `@MappedSuperclass`, `@CreatedDate` và `@LastModifiedDate` để quản lý timestamp cho các Entity.

Tại baseline Ngày 5, mã nguồn ánh xạ `User`, `Role`, `UserRole` và `UserRoleId`. Đến Ngày 22, source có thêm `MemberProfile`, `MembershipPackage`, `MemberSubscription`, `SubscriptionRenewalRequest`, `PtMemberAssignment`, `BodyProgress` và `Exercise`, tương ứng 10 Entity đã hiện thực. Các Entity Workout/AI còn lại mới ở mức thiết kế.

`UserRole` dùng `@EmbeddedId` kết hợp `@MapsId`. Thiết kế này ánh xạ đúng khóa chính `(user_id, role_id)` và vẫn giữ auditing của bảng liên kết.

### 4.2.3. Truy vấn User và Roles

`UserRepository` cung cấp truy vấn fetch join để tải User cùng `userRoles` và `role` trong một lần truy vấn. Cách thực hiện này tránh vấn đề truy vấn N+1 trong `CustomUserDetailsService`, nơi tập quyền luôn cần thiết để tạo `GrantedAuthority`.

### 4.2.4. Kiểm chứng schema

Schema baseline đã được thực thi từ cơ sở dữ liệu trống trên MySQL 8.0.44. Kết quả metadata V1–V8 xác nhận 25 bảng, 54 CHECK constraints, 34 khóa ngoại, 18 unique constraints và ba role được seed. Sau V9–V11, schema tại mốc M3 có 27 bảng; DDL tổng hợp và ERD khi đó được đồng bộ với `member_fitness_goals` cùng `pt_member_assignments`. Các kiểm thử âm tại tầng Database tiếp tục bảo vệ unique, FK, CHECK constraint và ownership quan trọng.

Kết quả này cho thấy các ràng buộc quan trọng không chỉ tồn tại trong tài liệu thiết kế mà đã được MySQL thực thi. Tuy nhiên, kiểm thử optimistic locking và transaction nghiệp vụ đầy đủ vẫn cần được bổ sung khi các Entity và Service tương ứng được triển khai.

## 4.3. Triển khai Authentication và Security Foundation

### 4.3.1. Baseline Security tại Ngày 5

Tại baseline Ngày 5, phần Security gồm `SecurityConfiguration`, `JwtService`, `JwtAuthenticationFilter`, `CustomUserDetailsService`, `AccountStatusGuard`, `AccountStatusAccessDeniedException`, `RestAuthenticationEntryPoint`, `RestAccessDeniedHandler`, `ApiResponse` và `ErrorResponse`.

Các API Register, Login, `/users/me` và quản lý trạng thái tài khoản chưa có controller/service trong mã nguồn tại thời điểm lập bản thảo. Vì vậy, chúng chỉ xuất hiện ở Chương 2 và Chương 3 dưới dạng yêu cầu và thiết kế, chưa được mô tả là kết quả triển khai.

### 4.3.2. SecurityFilterChain

`SecurityConfiguration` tắt CSRF, đặt Session Management ở chế độ `STATELESS` và chèn `JwtAuthenticationFilter` trước `UsernamePasswordAuthenticationFilter`. Các đường dẫn `/api/v1/auth/**`, health check, OpenAPI và Swagger UI được truy cập công khai. `/api/v1/admin/**` yêu cầu `ROLE_ADMIN`; `/api/v1/member/**` yêu cầu `ROLE_MEMBER`; các endpoint còn lại yêu cầu người dùng đã xác thực.

`DaoAuthenticationProvider` sử dụng `CustomUserDetailsService` và `BCryptPasswordEncoder(12)`. Password encoder đã được cấu hình nhưng chỉ được sử dụng trong luồng Register/Login khi các service tương ứng được triển khai.

### 4.3.3. JwtService

`JwtService` dùng JJWT 0.12.6 để tạo Access Token. Token chứa `sub` là email, `roles`, `iat` và `exp`. Thời hạn mặc định là 3.600.000 ms. Secret được đọc từ `application.security.jwt.secret`, kiểm tra khi khởi động và phải có tối thiểu 32 byte hiệu lực.

Khóa ký được khởi tạo một lần tại `@PostConstruct`. Service hỗ trợ secret Base64 hợp lệ hoặc chuỗi UTF-8. Token không chứa password hash, dữ liệu thể trạng hoặc dữ liệu AI.

### 4.3.4. JwtAuthenticationFilter

Filter kế thừa `OncePerRequestFilter`, đọc header `Authorization` và bỏ qua request không có tiền tố `Bearer `. Khi token hiện diện, filter trích xuất subject, tải `UserDetails`, xác minh username cùng thời hạn rồi đặt `UsernamePasswordAuthenticationToken` vào `SecurityContextHolder`.

Nếu token sai chữ ký, sai cấu trúc, hết hạn hoặc user không tồn tại, filter xóa Security Context và tiếp tục chuỗi bảo mật. Endpoint bảo vệ sau đó kích hoạt `RestAuthenticationEntryPoint`. Filter không đánh giá `accountStatus`; trách nhiệm này thuộc `AccountStatusGuard`.

### 4.3.5. CustomUserDetailsService

Email được chuẩn hóa bằng `trim()` và `toLowerCase(Locale.ROOT)`. Repository tải User cùng Roles bằng fetch join. Role được ánh xạ thành `SimpleGrantedAuthority`.

Trạng thái `DISABLED` được ánh xạ vào thuộc tính `disabled`, còn `LOCKED` được ánh xạ vào `accountLocked` của Spring Security `UserDetails`. Cấu hình này phục vụ quá trình xác thực bằng password; request dùng JWT vẫn cần `AccountStatusGuard` kiểm tra trạng thái hiện hành.

### 4.3.6. AccountStatusGuard

`AccountStatusGuard` truy vấn User theo email hoặc user ID. Trạng thái `ACTIVE` được tiếp tục xử lý; `LOCKED` và `DISABLED` làm phát sinh `AccountStatusAccessDeniedException` tương ứng với `ACC-004` hoặc `ACC-006`.

Ở baseline Ngày 5, Guard đã có entry point boolean `isAccountActive(String email)` để dùng trong Method Security nhưng chưa được gắn vào endpoint nghiệp vụ. Việc tích hợp sau đó đã hoàn thành trong M1 và tiếp tục được sử dụng tại API Profile Ngày 12.

### 4.3.7. Phản hồi lỗi 401 và 403

`RestAuthenticationEntryPoint` trả HTTP 401, `ACC-005` và thông báo token không hợp lệ hoặc hết hạn. `RestAccessDeniedHandler` trả HTTP 403 với `AUTH-002` cho lỗi thiếu quyền. Khi nhận `AccountStatusAccessDeniedException`, handler trả `ACC-004` hoặc `ACC-006` và bổ sung `details.accountStatus`.

Các phản hồi đều dùng JSON UTF-8, giúp Frontend xử lý lỗi thống nhất thay vì phụ thuộc vào response mặc định của Spring Security.

### 4.3.8. Kết quả kiểm thử hiện có

Báo cáo Surefire được lưu trong workspace từ lần chạy ngày 27/07/2026 ghi nhận kết quả sau:

| Test class | Số test | Kết quả |
|---|---:|---|
| `JwtServiceTest` | 7 | Đạt |
| `JwtAuthenticationFilterTest` | 4 | Đạt |
| `CustomUserDetailsServiceTest` | 3 | Đạt |
| `AccountStatusGuardTest` | 4 | Đạt |
| `SecurityErrorHandlerTest` | 3 | Đạt |
| `SmartGymApiApplicationTests` | 5 | Đạt |
| **Tổng cộng** | **26** | **Không có failure hoặc error** |

Bộ test bao phủ tạo và đọc JWT, token hết hạn, sai chữ ký, secret dưới 32 byte, UserDetails theo ba trạng thái tài khoản, AccountStatusGuard, response lỗi 401/403, request thiếu token, OpenAPI public và Spring context. Ngoài ra, Flyway đã validate đủ tám migration và Hibernate đã kiểm tra schema khi khởi động.

### 4.3.9. Đánh giá baseline Security Ngày 5

Phần nền tảng đã tách được ba trách nhiệm: xác thực token, phân quyền theo role và kiểm tra trạng thái tài khoản. Secret không nằm trong source code; response bảo mật đã có mã lỗi ổn định; truy vấn User cùng Roles tránh N+1.

Giới hạn tại thời điểm Ngày 5 là chưa có endpoint nghiệp vụ để kiểm chứng toàn bộ chuỗi Register, Login, `/users/me`, lock và unlock theo luồng end-to-end. Các giới hạn này đã được xử lý trong các ngày tiếp theo của M1; Profile API Ngày 12 kế thừa principal, JWT, RBAC và Account Status Guard từ nền đã hoàn thiện đó.

## 4.4. Đánh giá kết quả giai đoạn Ngày 1–5

Đến hết Ngày 5, dự án đã hoàn thành chuỗi công việc từ xác định phạm vi, đặc tả yêu cầu, thiết kế cơ sở dữ liệu đến khởi tạo Backend và xây dựng nền bảo mật. Điểm đạt được rõ nhất là các quyết định thiết kế đã có đối chiếu xuống Flyway Migration, ORM Auth và kiểm thử Security thay vì chỉ dừng ở tài liệu.

Việc để Flyway sở hữu DDL, tắt Open Session in View và dùng fetch join trong truy vấn User–Role giúp giảm sai lệch schema và tránh truy vấn N+1 ở luồng xác thực. Cơ chế JWT stateless tách riêng xác thực token, phân quyền và trạng thái tài khoản, nhờ đó token cũ vẫn bị chặn sau khi tài khoản chuyển sang `LOCKED` hoặc `DISABLED` khi Guard được gắn vào endpoint bảo vệ.

Phạm vi hiện tại vẫn có giới hạn: mới ba Entity Auth được hiện thực; chưa có RESTful API nghiệp vụ, giao diện React, `SubscriptionGuard`, Resilience4j hoặc tích hợp AI. Vì vậy, 26 test đang có chỉ chứng minh Backend Foundation, Flyway, JWT và các thành phần Security; chưa đủ để kết luận hệ thống đã vận hành end-to-end. Các số liệu kiểm thử tổng thể, hiệu năng và mức đáp ứng 44 FR chỉ được kết luận sau khi hoàn thành các milestone còn lại.

## 4.5. Hiện thực Profile Persistence Ngày 12

### 4.5.1. Backend Profile read model

Backend đã bổ sung các enum Profile khớp migration V2 và V9. `MemberProfile` ánh xạ bảng `member_profiles` cùng sáu collection table hiện hành, trong đó `member_fitness_goals` lưu tối đa hai mục tiêu. Các kiểu `BigDecimal`, `LocalDate`, `Byte`, `Short` và `Instant` được chọn theo kiểu dữ liệu vật lý tương ứng; response DTO chuyển các số nguyên nhỏ sang `Integer` để tạo contract JSON ổn định cho Frontend.

`MemberProfileRepository` cung cấp truy vấn theo `user.id`. `MemberProfileService` chạy trong transaction chỉ đọc để các collection lazy được tải trong phạm vi persistence context, sau đó ánh xạ sang `MemberProfileResponse`, `BioProfileResponse` và `NutritionProfileResponse`. Response không serialize JPA Entity, password hash hoặc association nội bộ.

`MemberProfileController` cung cấp `GET /api/v1/member/profile`. Response thành công dùng envelope `ApiResponse`; trường hợp chưa có profile dùng `ErrorResponse`, HTTP 404 và `PROF-001`. OpenAPI mô tả response 200, 401, 403 và 404 cùng Bearer security requirement.

### 4.5.2. Frontend Profile shell

Frontend bổ sung `MemberLayout` với điều hướng Tổng quan và Hồ sơ. Route `/member/profile` được đặt sau `ProtectedRoute` và lớp `RoleRoute` riêng cho `ROLE_MEMBER`; `ROLE_PT` có thể dùng khu vực Member chung nhưng không thể mở Profile trực tiếp.

API client gọi `/member/profile` qua Axios instance dùng base URL `/api/v1` và tự gắn Bearer token từ auth session. Client kiểm tra cấu trúc response trước khi sử dụng và phân biệt `PROF-001`, `ACC-004`, `ACC-005`, `ACC-006`, `NETWORK-001` và `SYS-001`.

Trang Profile có loading state, empty state “Chưa hoàn thiện hồ sơ”, form cập nhật, lỗi kết nối và nút thử lại. Sau khi lưu thành công, giao diện hiển thị các chỉ số BMI, BMR, TDEE và mục tiêu dinh dưỡng do Backend tính toán; không tự tính hoặc hiển thị dữ liệu giả. Từ Ngày 14, Frontend tiếp tục gửi cân nặng hiện tại sang `POST /api/v1/member/body-progress` bằng một request độc lập và có nút thử lại nếu request ghi tiến trình thất bại.

### 4.5.3. Kết quả targeted test

Theo giới hạn của ngày phát triển feature, dự án chỉ chạy các test mục tiêu thay vì full regression M1 hoặc manual localhost.

| Nhóm kiểm thử | Số test | Kết quả |
|---|---:|---|
| `MemberProfileControllerTest` | 7 | Đạt |
| `MemberProfileTest` | 4 | Đạt |
| `MemberProfileServiceTest` | 5 | Đạt |
| `MemberProfilePageTest` và `MemberLayoutTest` | 10 | Đạt |
| Kiểm tra route bảo vệ bổ sung | 6 | Đạt |

Tổng cộng 16 targeted backend test và 16 frontend/component-route test đều không có failure. Trong quá trình chạy Backend, Flyway validate đủ tám migration, schema ở version 8 và Hibernate khởi tạo `EntityManagerFactory` thành công trên MySQL 8.0.44.

Kết quả cho thấy persistence mapping, ownership theo Principal, error contract và kết nối contract giữa Frontend với Backend đã hoàn thành cho phạm vi đọc Profile. Full regression, production build và kiểm thử thủ công localhost được dành cho ngày local QA/fix của M2 theo kế hoạch.

## 4.6. Hiện thực Profile Update và Calculator Ngày 13

### 4.6.1. Thiết kế module Calculator

`BiometricCalculationService` được triển khai như một service stateless, không
truy cập Repository và nhận `Clock` từ cấu hình hệ thống. Tuổi được tính theo
ngày nghiệp vụ `Asia/Ho_Chi_Minh`, không phụ thuộc timezone mặc định của JVM.
Các công thức sử dụng BMI, Mifflin-St Jeor, hệ số hoạt động 1.2/1.375/1.55/1.725,
điều chỉnh BULK/CUT/MAINTAIN, protein 2.2 g/kg, chất béo 25% calories và
carbohydrate là phần calories còn lại chia 4. Mọi kết quả được làm tròn hai
chữ số; carbohydrate âm bị từ chối.

### 4.6.2. API cập nhật Profile

`PUT /api/v1/member/profile` nhận toàn bộ `MemberProfileUpsertRequest`. Service
chuẩn hóa và sanitize collection, tạo mới hoặc cập nhật đúng Profile thuộc
Principal hiện hành, rồi trả `MemberProfileResponse` kèm
`calculatedTargets`. Các chỉ tiêu chỉ được tính trong response, không được lưu
vào bảng `member_profiles`; dữ liệu `BodyProgress` được để sang Ngày 14.
`AccountStatusGuard` chạy trước truy vấn/ghi và Security chỉ cho phép
`ROLE_MEMBER` truy cập endpoint.

### 4.6.3. Giao diện Profile Form

Frontend sử dụng React Hook Form kết hợp Zod để quản lý form chỉnh sửa Profile.
CTA tạo Profile đã hoạt động; Profile hiện có được điền sẵn. Client gọi cùng
contract `/api/v1/member/profile`, hiển thị lỗi validation theo field, khóa
nút khi đang lưu, cập nhật React Query cache sau thành công và hiển thị các
chỉ tiêu do Backend trả về thay vì tự tạo số liệu giả.

### 4.6.4. Kết quả kiểm thử Ngày 13

Backend targeted có **53 test đạt**, gồm controller, service, entity,
Calculator và integration test xác nhận transaction rollback trên MySQL;
Frontend targeted có **16 test đạt** cho form, API contract,
validation, cache update và chống submit lặp. Không có failure hoặc error.
Backend đồng thời validate đủ 8 Flyway migration và khởi tạo Hibernate thành
công trên MySQL 8.0.44. Full regression, production build và manual localhost
được dành cho ngày Local QA M2, đúng phạm vi kế hoạch.

## 4.7. Hiện thực Body Progress và tích hợp M2 Ngày 14

### 4.7.1. Thiết kế dữ liệu và atomic upsert

`BodyProgress` lưu cân nặng theo Member và ngày nghiệp vụ. Bảng
`body_progress` sử dụng khóa duy nhất `(member_id, record_date)` với tên
`uk_body_progress_member_date`, nhờ đó mỗi Member chỉ có tối đa một bản ghi
trong một ngày. Repository thực thi một câu lệnh MySQL nguyên tử `INSERT ... ON
DUPLICATE KEY UPDATE`; cách này tránh race condition của quy trình kiểm tra rồi
insert khi hai request cùng đến. Body Progress không cascade xóa từ User hoặc
Profile nhằm bảo toàn lịch sử.

### 4.7.2. Service, ownership và timezone nghiệp vụ

Service lấy Member ID từ `AuthenticatedUserPrincipal`, không nhận ID chủ sở hữu
từ client. `AccountStatusGuard` và role `ROLE_MEMBER` được kiểm tra trước nghiệp
vụ. `Clock` được chuyển sang `Asia/Ho_Chi_Minh` để từ chối `recordDate` trong
tương lai theo ngày nghiệp vụ, không phụ thuộc timezone mặc định của JVM. POST
thực hiện upsert trong transaction; GET chỉ tải lịch sử của Member hiện hành và
sắp xếp `recordDate` tăng dần.

### 4.7.3. Tích hợp Profile và giao diện

Profile và Body Progress vẫn là hai API độc lập. Sau khi PUT Profile thành
công, frontend dùng cân nặng trong response và ngày Việt Nam để gọi POST Body
Progress. Nếu bước thứ hai thất bại, Profile không bị báo là rollback hoặc mất
dữ liệu; giao diện hiển thị lỗi riêng và cho phép retry cùng payload. Trang
Progress đồng thời cung cấp form ghi nhận, lịch sử, widget cân nặng mới nhất và
các trạng thái loading, empty, error, success. Lịch sử được sắp xếp tăng dần;
bản ghi đầu tiên là cân nặng ban đầu, bản ghi cuối là cân nặng hiện tại. Mỗi
dòng lịch sử hiển thị mức tăng/giảm so với cân nặng ban đầu. Khoảng cách tuyệt
đối tới `targetWeightKg` được đặt bằng chữ xanh ngay dưới cân nặng hiện tại;
khối cân nặng mục tiêu chỉ hiển thị con số đích để tránh lặp thông tin.

### 4.7.4. Kết quả kiểm thử Ngày 14

Năm lớp test Backend cung cấp 18 trường hợp cho Entity, native upsert, Service,
Controller và Integration trên MySQL. Full regression đạt 271 test, Flyway
validate tám migration và Hibernate khởi tạo thành công. Frontend targeted
Profile/Progress đạt 30 test, bao phủ validation, cache, chuỗi Profile →
Progress và retry độc lập. Full Frontend regression đạt 75 test và production
build thành công. OpenAPI hiện thực 10 operation M1–M2; Postman có 29 request
Auth/RBAC/Admin/Profile/Progress và không chứa credential thật. Kiểm thử thủ
công localhost được dành cho gate M2 Ngày 15.

## 4.8. Hoàn thiện Profile và Body Progress sau Ngày 14

Trong vòng local QA ngày 06–07/08/2026, Profile được mở rộng để hỗ trợ tối đa
hai mục tiêu, cân nặng đích, ghi chú hạn chế vận động tự nhập và danh sách thực
phẩm phổ biến. Kết quả BMI được phân loại; BMR, TDEE và lượng calo mục tiêu được
trình bày theo ý nghĩa nghiệp vụ thay vì chỉ hiển thị số.

Body Progress bổ sung khối lượng cơ và khối lượng mỡ tùy chọn. Giao diện phân
biệt rõ ba mốc: cân nặng ban đầu lấy từ bản ghi `recordDate` sớm nhất, cân nặng
hiện tại lấy từ bản ghi mới nhất và cân nặng mục tiêu lấy từ Profile. Thông báo
sau khi lưu và từng dòng lịch sử dùng chênh lệch so với cân nặng ban đầu. Dòng
`Còn cách mục tiêu X.XX kg` hoặc `Đã đạt cân nặng mục tiêu` nằm ngay dưới cân
nặng hiện tại; khi đạt mục tiêu hệ thống hiển thị lời chúc mừng và hiệu ứng.

Flyway V9–V10 được validate trên MySQL, full Backend regression đạt 274 test.
Frontend đạt 80 test, kiểm tra TypeScript không còn lỗi và Vite production build
thành công. Các tài liệu phạm vi, yêu cầu chức năng, business rule, use case,
API, database, ORM và kiến trúc đã được đồng bộ với cách tính baseline này.

## 4.9. Kết quả Local QA và đóng Milestone M2 Ngày 15

### 4.9.1. Phạm vi và môi trường kiểm thử

Ngày 07/08/2026, toàn bộ phạm vi M1–M2 được kiểm tra hồi quy trên môi trường
local gồm Java 23 chạy source compatibility Java 21, Spring Boot 3.4.3, MySQL
8.0.44 và React/Vite. Backend, Frontend, Swagger và Postman cùng sử dụng contract
`/api/v1`; không sử dụng dữ liệu sản xuất hoặc đưa credential vào repository.

### 4.9.2. Bảng tổng hợp test case M2

| Mã | Phạm vi | Trường hợp chính | Kết quả mong đợi | Kết quả |
|---|---|---|---|---|
| M2-TC-01 | Profile | Member chưa có Profile | Trả `PROF-001`, không sinh dữ liệu giả | Đạt |
| M2-TC-02 | Profile | Tạo/cập nhật đầy đủ Profile | Dữ liệu được lưu và đọc lại đúng | Đạt |
| M2-TC-03 | Profile | Chọn tối đa hai mục tiêu | Lưu mục tiêu chính và danh sách không trùng | Đạt |
| M2-TC-04 | Profile | Chọn đồng thời tăng/giảm cân | Từ chối bằng `VAL-001` | Đạt |
| M2-TC-05 | Profile | Cân nặng đích sai hướng | Zod và Service cùng từ chối | Đạt |
| M2-TC-06 | Profile | Select all thiết bị/nhóm cơ/hạn chế | Hiển thị và lưu đủ lựa chọn | Đạt |
| M2-TC-07 | Profile | Dị ứng/loại trừ phổ biến và tự nhập | Chuẩn hóa, giới hạn phần tử/ký tự | Đạt |
| M2-TC-08 | Calculator | BMI ở các ngưỡng | Đúng giá trị và phân loại | Đạt |
| M2-TC-09 | Calculator | Nam/nữ và mức vận động khác nhau | BMR/TDEE đúng công thức | Đạt |
| M2-TC-10 | Calculator | Tăng cơ/tăng cân/giảm mỡ/giảm cân | Calories theo mục tiêu chính, không hardcode UI | Đạt |
| M2-TC-11 | Calculator | Macro protein/fat/carb | Làm tròn `HALF_UP` hai chữ số | Đạt |
| M2-TC-12 | Progress | Thêm bản ghi ngày mới | Lưu đúng owner và ngày Việt Nam | Đạt |
| M2-TC-13 | Progress | Gửi lại cùng Member/ngày | Atomic update, không sinh dòng trùng | Đạt |
| M2-TC-14 | Progress | Cân nặng không dương/ngày tương lai | Trả `VAL-001` | Đạt |
| M2-TC-15 | Progress | Khối lượng cơ/mỡ tùy chọn | Chấp nhận null; từ chối giá trị lớn hơn cân nặng | Đạt |
| M2-TC-16 | Progress | Lịch sử nhiều ngày | Sắp xếp tăng dần theo `recordDate` | Đạt |
| M2-TC-17 | Progress | Tính tăng/giảm | So với bản ghi đầu tiên, không so với bản ghi trước | Đạt |
| M2-TC-18 | Progress | Khoảng cách tới mục tiêu | Hiện dưới cân nặng hiện tại | Đạt |
| M2-TC-19 | Progress | Đạt/vượt cân nặng mục tiêu | Hiện lời chúc mừng theo hướng mục tiêu | Đạt |
| M2-TC-20 | Integration | Profile PUT thành công, Progress lỗi | Profile giữ dữ liệu; retry chỉ gửi Progress | Đạt |
| M2-TC-21 | Security | Guest/Admin gọi API Member | Trả `ACC-005`/`AUTH-002` đúng contract | Đạt |
| M2-TC-22 | Security | Token Member LOCKED/DISABLED | Guard trả `ACC-004`/`ACC-006` | Đạt |
| M2-TC-23 | Contract | Swagger/Postman M1–M2 | 10 operation, 29 request, schema thống nhất | Đạt |

### 4.9.3. Kết quả gate tự động và tích hợp

| Gate | Kết quả | Kết luận |
|---|---|---|
| Backend clean regression | 274/274 test; 0 failure/error/skipped | Đạt |
| Flyway và Hibernate | 10 migration; schema version 10; MySQL 8.0.44 | Đạt |
| Frontend regression | 80/80 test | Đạt |
| TypeScript/Vite | Compile và production build thành công | Đạt |
| OpenAPI | Health/API docs HTTP 200; 10 operation | Đạt |
| Postman | 29 request M1–M2, không chứa token/credential thật | Đạt |
| Manual localhost | Auth/RBAC/Profile/Calculator/Progress | Đạt |

### 4.9.4. Danh sách lỗi phát hiện và kết quả sửa

| Mã lỗi QA | Mức | Hiện tượng | Cách sửa | Trạng thái |
|---|---|---|---|---|
| M2-QA-01 | P1 | Mục tiêu Profile cũ chưa đủ bốn lựa chọn nghiệp vụ | Mở rộng enum, DTO, persistence và UI; giữ legacy compatibility | Đã sửa |
| M2-QA-02 | P1 | Chưa có cân nặng mục tiêu và kiểm tra hướng tăng/giảm | Thêm `target_weight_kg`, Zod và Service validation | Đã sửa |
| M2-QA-03 | P2 | Thiết bị, nhóm cơ, hạn chế thiếu thao tác chọn tất cả | Bổ sung Select all và hiển thị đầy đủ ở Profile | Đã sửa |
| M2-QA-04 | P2 | Dị ứng/loại trừ/hạn chế thiếu lựa chọn phổ biến hoặc ô tự nhập | Bổ sung preset và text input có giới hạn | Đã sửa |
| M2-QA-05 | P1 | BMI/BMR/TDEE và calories chưa diễn giải rõ nghiệp vụ | Tách khu vực chỉ số/chỉ tiêu, thêm BMI category và nhãn ý nghĩa | Đã sửa |
| M2-QA-06 | P1 | Body Progress chưa lưu khối lượng cơ/mỡ | Thêm cột V9, DTO, Entity, native upsert, UI và test | Đã sửa |
| M2-QA-07 | P1 | Thông báo thay đổi cân nặng có thể hiểu là so với lần trước | Chuẩn hóa baseline là bản ghi sớm nhất và thêm regression test | Đã sửa |
| M2-QA-08 | P2 | Khoảng cách mục tiêu bị lặp dưới khối mục tiêu | Chỉ đặt dòng xanh dưới cân nặng hiện tại | Đã sửa |
| M2-QA-09 | P2 | Nhãn tùy chọn cơ/mỡ dính vào tiêu đề field | Điều chỉnh layout/spacing ổn định | Đã sửa |
| M2-QA-10 | P1 | DDL tổng hợp và ERD chưa phản ánh V9–V10 | Đồng bộ thành 26 bảng và cập nhật mapping | Đã sửa |

Không còn lỗi P0/P1 mở sau lượt chạy gate cuối.

### 4.9.5. Minh chứng giao diện và API

![Profile Form với mục tiêu, Select all và dữ liệu tùy chọn](evidence/m2/m2-profile-form.png)

**Hình 4.9.1.** Profile Form sau khi bổ sung mục tiêu kép, cân nặng đích,
Select all và dữ liệu tự nhập.

![Profile và kết quả Calculator](evidence/m2/m2-profile-calculator-result.png)

**Hình 4.9.2.** Profile sau lưu cùng BMI category, BMR, TDEE và chỉ tiêu calories
theo mục tiêu.

![Body Progress sau sửa baseline và mục tiêu](evidence/m2/m2-body-progress-result.png)

**Hình 4.9.3.** Body Progress phân biệt cân nặng ban đầu, hiện tại, mục tiêu và
đặt khoảng cách mục tiêu dưới cân nặng hiện tại.

![Swagger M1-M2](evidence/m2/m2-swagger-openapi.png)

**Hình 4.9.4.** Swagger hiển thị bearer authorization và 10 operation M1–M2.

### 4.9.6. Bảng tiến độ Ngày 15

| Đầu việc | Kết quả | Trạng thái |
|---|---|---|
| Đóng băng source và kiểm tra Git/env | Không track `.env`; bảo toàn file ngoài phạm vi | Hoàn thành |
| Full Backend regression | 274/274 test | Hoàn thành |
| Full Frontend regression/build | 80/80 test; build pass | Hoàn thành |
| Manual Auth/RBAC | Guest/Member/Admin/Guard đúng contract | Hoàn thành |
| Manual Profile/Calculator | Validation, persistence và công thức đúng | Hoàn thành |
| Manual Body Progress | Upsert, baseline, target, cơ/mỡ đúng | Hoàn thành |
| Desktop/laptop QA | Không còn lỗi layout đã ghi nhận | Hoàn thành |
| Swagger/Postman | 10 operation; 29 request | Hoàn thành |
| Tài liệu và báo cáo | Contract, DDL, ERD, test và ảnh đã đồng bộ | Hoàn thành |

**Kết luận M2:** Milestone M2 đã hoàn tất local, không còn lỗi P0/P1 và đủ điều
kiện commit, push, gắn tag `v0.2.0-m2-profile`. Deploy được giữ đến Deploy Gate
1 sau M3.

## 4.10. Hiện thực M3 Ngày 16 - Landing Page và Membership Package

### 4.10.1. Phạm vi triển khai

Ngày 16 chuyển hệ thống từ nền tảng hồ sơ hội viên sang phần trải nghiệm công
khai và danh mục gói tập. Phạm vi được giới hạn ở Landing Page, public Package
API và Admin Package CRUD. Chưa triển khai Subscription, Approval, Renewal,
SubscriptionGuard hoặc expiry reminder; các nội dung này thuộc Ngày 17-19 và
được kiểm thử toàn bộ tại Local QA M3 Ngày 20 theo kế hoạch.

### 4.10.2. Thiết kế Landing Page

Landing Page được đặt tại route `/` và là màn hình đầu tiên dành cho Guest. Giao
diện được thiết kế cho desktop/laptop, gồm header thương hiệu Smart Gym, hero
visual lĩnh vực gym, CTA đăng nhập/đăng ký, lợi ích chính, preview danh mục gói
tập và footer tối thiểu.

Danh sách package không được hard-code ở Frontend. Landing gọi
`GET /api/v1/packages` thông qua Axios client và React Query. Ba trạng thái
loading, error có nút retry và empty được tách riêng. Khi session đang được khôi
phục, Landing chưa gọi API. Từ Ngày 17, ROLE_MEMBER được phép ở lại route `/`
để xem package đang hoạt động và chuyển sang luồng đăng ký gói; ROLE_ADMIN và
ROLE_PT vẫn được chuyển về khu vực tương ứng với role.

Hình ảnh hero được lưu tại `frontend/public/images/smart-gym-hero.jpg`. CTA
`Login`, `Register` và các liên kết nội bộ dùng React Router; không tạo dữ liệu
package giả để thay thế response từ Backend.

### 4.10.3. Entity và persistence Membership Package

Bảng `membership_packages` đã tồn tại từ Flyway V3 nên Ngày 16 chỉ thêm ORM
mapping, không sửa migration cũ và không tạo migration trùng. Entity
`MembershipPackage` kế thừa `BaseEntity` và ánh xạ:

| Java property | Database column | Kiểu dữ liệu | Quy tắc |
|---|---|---|---|
| `id` | `id` | `BIGINT` | Primary key, auto increment |
| `name` | `name` | `VARCHAR(100)` | Tên hiển thị, bắt buộc |
| `normalizedName` | `normalized_name` | `VARCHAR(100)` | Unique, dùng để kiểm tra trùng |
| `description` | `description` | `VARCHAR(1000)` | Có thể null |
| `durationMonths` | `duration_months` | `TINYINT` | Từ 1 đến 36 |
| `price` | `price` | `DECIMAL(12,2)` | Không âm |
| `active`/`isActive()` | `is_active` | `TINYINT(1)` | Mặc định true |
| `createdAt` | `created_at` | `TIMESTAMP(6)` | Audit, không đổi khi update |
| `updatedAt` | `updated_at` | `TIMESTAMP(6)` | Audit cập nhật |

Package bị ngừng bán được xử lý bằng soft inactive: chỉ cập nhật
`is_active = false`, không xóa cứng. Vì vậy các subscription trong tương lai
vẫn có thể tham chiếu package cũ và giữ snapshot theo thiết kế nghiệp vụ.

### 4.10.4. Normalize tên package

Service chuẩn hóa tên theo thứ tự trim khoảng trắng đầu/cuối, gom nhiều khoảng
trắng liên tiếp thành một khoảng trắng và chuyển lowercase bằng `Locale.ROOT`.
Ví dụ `" Gói  Cơ Bản 1 Tháng "` được lưu với tên hiển thị đã trim và
`normalizedName = "gói cơ bản 1 tháng"`. Logic duy nhất không dựa trên tên hiển
thị mà dựa trên unique constraint `uk_membership_packages_normalized_name`.

Service kiểm tra trùng trước khi ghi để trả `SUB-007`. Trường hợp hai request
đồng thời cùng vượt qua bước kiểm tra, `saveAndFlush` bắt
`DataIntegrityViolationException` và ánh xạ về cùng `SUB-007`; exception
runtime được ném ra ngoài transaction để rollback toàn bộ thao tác.

### 4.10.5. Public Package API

Endpoint `GET /api/v1/packages` được permit trong `SecurityConfiguration`,
không yêu cầu JWT và chỉ truy vấn package active theo thứ tự ổn định
`durationMonths`, sau đó `id`. Controller không trả Entity trực tiếp mà trả
`MembershipPackageResponse` với các trường công khai:

- `id`.
- `name`.
- `durationMonths`.
- `price`.
- `description`.

`normalizedName`, thông tin audit và trạng thái nội bộ không được đưa vào public
response. Khi description trong database là null, response trả chuỗi rỗng để
giữ đúng kiểu dữ liệu mà Frontend parser yêu cầu.

### 4.10.6. Admin Package CRUD và bảo mật

Admin có thể xem cả package active/inactive qua endpoint hỗ trợ
`GET /api/v1/admin/packages`, tạo package bằng POST, cập nhật metadata bằng PUT
và ngừng bán bằng DELETE soft inactive. Các endpoint Admin nằm dưới
`/api/v1/admin/**`, yêu cầu `ROLE_ADMIN` và tiếp tục gọi `AccountStatusGuard` để
token cũ của Admin bị khóa hoặc vô hiệu hóa không thể thao tác.

Request tạo/cập nhật chỉ nhận `name`, `durationMonths`, `price`, `description`;
client không thể tự gán `isActive`. Package mới active mặc định. Update không
thay đổi `createdAt`, không tự kích hoạt lại package inactive và không làm thay
đổi subscription hiện có.

Contract lỗi được thống nhất với nghiệp vụ:

| Trường hợp | HTTP | Error code |
|---|---:|---|
| Dữ liệu sai | 400 | `VAL-001` |
| Không tìm thấy package | 404 | `SUB-002` |
| Tên normalized bị trùng | 409 | `SUB-007` |
| Guest gọi Admin API | 401 | `ACC-005` |
| Member gọi Admin API | 403 | `AUTH-002` |

### 4.10.7. Kết quả kiểm thử targeted Ngày 16

Backend chạy theo đúng lệnh targeted của kế hoạch:

```powershell
cd backend
.\mvnw.cmd "-Dtest=MembershipPackageTest,MembershipPackageRepositoryTest,MembershipPackageServiceTest,MembershipPackageControllerTest" test
```

Kết quả: **29/29 test pass**, không failure, error hoặc skipped. Bộ test bao
phủ entity mặc định active, public active-only query, soft inactive, unique
constraint, normalize tên, validation duration/price, SUB-002/SUB-007, RBAC,
OpenAPI và rollback transaction create/update trên MySQL thật.

Frontend chạy targeted test:

```powershell
cd frontend
npm.cmd test -- src/pages/LandingPage.test.tsx src/features/membership src/features/admin/packages
npm.cmd run build
```

Kết quả: **21/21 test pass** và Vite production build thành công. Test bao phủ
Landing CTA/package loading/error/empty, API contract, Admin create/update/soft
inactive, form validation, duplicate submit và Member bị chặn khỏi Admin
Package route.

Live local kiểm tra thêm `GET http://localhost:8080/api/v1/packages` trả
`success = true` và Landing tại `http://localhost:5173` hiển thị package từ
MySQL. CORS sử dụng origin chuẩn `http://localhost:5173`, không dùng wildcard.

### 4.10.8. Kết luận Ngày 16

Ngày 16 hoàn thành phần coding và targeted verification của M3. Backend,
Frontend, Flyway V3, API Draft, Functional Requirements, Security/RBAC và
OpenAPI đã thống nhất cho Package Catalog. Full local QA M1-M3, Subscription
lifecycle và Deploy Gate vẫn được giữ đúng kế hoạch cho các ngày tiếp theo; M3
chưa được deploy trong Ngày 16.

## 4.11. Hiện thực M3 Ngày 17 - Đăng ký gói tập mới

Ngày 17 triển khai riêng luồng Member gửi yêu cầu đăng ký package mới. Phạm vi
không bao gồm phê duyệt, hủy, gia hạn hoặc SubscriptionGuard đầy đủ; các luồng
đó được giữ cho Ngày 18-19 và local QA M3 ở Ngày 20.

### 4.11.1. Persistence và snapshot

`MemberSubscription` ánh xạ trực tiếp bảng `member_subscriptions` đã có trong
Flyway V3. Entity giữ liên kết `member` và `membershipPackage`, đồng thời lưu
độc lập `packageNameSnapshot`, `packageDurationMonthsSnapshot` và
`packagePriceSnapshot`. Vì vậy khi Admin đổi giá, tên hoặc vô hiệu hóa package,
request đã tạo vẫn giữ đúng dữ liệu tại thời điểm đăng ký. Subscription mới có
trạng thái `PENDING`, chưa có `startDate`, `endDate` hoặc `approvedAt`; ngày
hiệu lực chỉ được xác lập trong luồng Approval của Ngày 18.

Entity sử dụng `@Version` cho optimistic locking, quan hệ `ManyToOne` lazy và
không cascade xóa từ User hoặc MembershipPackage. Hai generated key cùng unique
constraint `uk_member_subscriptions_one_active` và
`uk_member_subscriptions_one_pending` tiếp tục là lớp bảo vệ toàn vẹn ở database.

### 4.11.2. Service và API

`MemberSubscriptionService` lấy User ID từ principal, kiểm tra ROLE_MEMBER,
`AccountStatusGuard`, package tồn tại và package còn active. Service kiểm tra
subscription ACTIVE hợp lệ theo `status = ACTIVE` và
`startDate <= businessDate < endDate`, sau đó kiểm tra PENDING trước khi tạo
snapshot trong cùng transaction. `Clock` được chuyển sang timezone nghiệp vụ
`Asia/Ho_Chi_Minh`; không gọi trực tiếp thời gian hệ thống trong service.

Hai endpoint đã hiện thực:

| Endpoint | Kết quả |
|---|---|
| `POST /api/v1/member/subscriptions` | HTTP 201, tạo request `PENDING` |
| `GET /api/v1/member/subscriptions/current` | HTTP 200 khi có ACTIVE hợp lệ; `SUB-005` nếu không có |

Response dùng DTO, gồm snapshot tên/giá, trạng thái, thời điểm yêu cầu và các
ngày hiệu lực khi có. Không trả Entity, password, password hash hoặc lazy graph.
Các mã lỗi `SUB-002`, `SUB-003`, `SUB-004`, `SUB-005`, `SUB-006`, `ACC-005` và
`AUTH-002` được giữ đúng API Draft và Error Registry.

### 4.11.3. Frontend và kiểm thử

Frontend thêm API client cho hai endpoint, route `/member/subscription`, danh
sách package active, chống submit lặp và component hiển thị PENDING/ACTIVE.
Axios tự gắn Bearer token từ auth session; Member route dùng ROLE_MEMBER nên
Admin không thể truy cập nhầm luồng. Lỗi package inactive, ACTIVE/PENDING trùng,
token hết hạn và mất kết nối được chuyển thành trạng thái UI có thể hiểu được.

Backend targeted test đạt **20/20**; trong đó có kiểm thử MySQL thực tế cho biên
`endDate` exclusive, ownership và hai transaction đồng thời chỉ tạo được một
PENDING. Frontend targeted test đạt **28/28** và Vite production build pass.
Live API `GET /api/v1/packages` trả HTTP 200, frontend tại
`http://localhost:5173` tải được package từ backend `http://localhost:8080`.

**Kết luận Ngày 17:** hoàn thành source và targeted verification cho luồng đăng
ký mới; không triển khai sớm Approval, Cancel, Renewal, SubscriptionGuard hoặc
deploy.

## 4.12. Hiện thực M3 Ngày 18 — Approval, Cancel và Renewal

Ngày 18 hoàn thiện phần tiếp theo của vòng đời Subscription theo thiết kế nghiệp vụ. Backend bổ sung `SubscriptionRenewalRequest` với snapshot duration, trạng thái `PENDING/PROCESSED`, `@Version` và ràng buộc duy nhất cho renewal đang chờ. Admin API có thể liệt kê request PENDING, duyệt đăng ký mới, hủy request PENDING/ACTIVE và duyệt renewal. Member API cho phép gửi renewal cho Subscription ACTIVE đúng ownership.

Approval và renewal được thực hiện trong transaction. Subscription/request được khóa trước khi cập nhật; đăng ký mới hết hạn được chuyển `EXPIRED` trước khi activate request mới, còn renewal cộng duration snapshot vào `endDate` hiện tại và không tạo ACTIVE Subscription thứ hai. Package inactive, sai owner, request không còn PENDING và duplicate request được từ chối theo Error Registry. Optimistic/unique conflict được ánh xạ thành `CON-001` và các thay đổi thất bại được rollback theo transaction boundary của service.

### 4.12.1. Kết nối Frontend

Admin Layout thêm route `/admin/subscriptions`. Trang Admin gọi đúng các API list/approve/cancel với `requestType` trong request body, phân biệt `NEW_SUBSCRIPTION` và `RENEWAL`, có confirm, loading/error/success state và invalidate cache. Trang Member gọi đúng renewal endpoint với `activeSubscriptionId` và `packageId`, hiển thị ngày bắt đầu, ngày kết thúc, số ngày còn lại và khóa thao tác khi renewal đã `PENDING`.

### 4.12.2. Kết quả kiểm thử

- Backend targeted: **30/30 pass**.
- Backend full regression: **347/347 pass**, Flyway validate 10 migration, schema version 10.
- Frontend: **139/139 pass** trên 31 test files; Vite production build pass.
- Live local: backend health `UP`, frontend HTTP 200, OpenAPI hiển thị đủ bốn operation của Ngày 18.

SubscriptionGuard và expiry reminder chưa được triển khai trong Ngày 18 vì được giữ lại theo kế hoạch các ngày sau; không mở rộng phạm vi sớm.

## 4.13. Hiện thực M3 Ngày 19 - Guard, Expiry Reminder và PT Ownership

Schema hiện hành có 29 bảng qua Flyway V1-V17. Source M7 có 19 Entity nghiệp vụ,
đã bao phủ Auth, Profile, Membership, Exercise, Workout, Progress, AI,
Notification và Role Transition Audit.

Backend cung cấp `SubscriptionGuard`, scheduler đồng bộ trạng thái hết hạn,
Flyway V11, API quản lý assignment, Admin expiry API và PT expiry API. OpenAPI mô
tả Bearer authentication cùng response/error contract. Assignment service dùng
locking và unique constraint để bảo vệ tính toàn vẹn, soft-unassign bằng
`is_active = false` và ánh xạ va chạm đồng thời thành `VAL-001`.

Frontend cung cấp route `/admin/subscriptions/expiring` và
`/pt/subscriptions/expiring`, redirect theo role, bảng read-only và các trạng thái
loading/error/empty/data. Member nhận nhắc hạn tại mốc 30/5/1 ngày; ngày 0 được
xem là đã hết hiệu lực theo biên exclusive. PT chỉ nhận dữ liệu Member có
assignment active và không có thao tác duyệt, hủy hoặc gia hạn.

### 4.13.1. Kết quả kiểm thử Ngày 19

- Backend targeted đạt **22/22 test**; Flyway validate 11 migration và Hibernate
  khởi tạo thành công trên MySQL 8.0.44.
- Test repository xác nhận mốc 1/30 được trả, mốc 0/31 bị loại, PT ownership đúng,
  scheduler idempotent và account status không bị thay đổi.
- Frontend targeted đạt **57/57 test** trên 13 test files; Vite production build
  thành công. Cảnh báo bundle trên 500 kB không làm thay đổi nghiệp vụ.
- OpenAPI có 26 operation; Postman có 47 request, trong đó folder Ngày 19 có 7
  request bao phủ assignment, expiry và các trường hợp authorization âm.
- Tại mốc Ngày 19, DDL tổng hợp và Mermaid ERD có 27 bảng, 37 quan hệ theo V1-V11.

Full regression M1-M3, manual localhost và deploy thuộc Local QA Ngày 20 và
Deploy Gate 1. Ngày 19 hoàn thành source M3, chưa deploy.
## 4.14. Hoàn thiện backlog sau M3 - Package theo tháng và cancellation

Contract gói tập được chuyển sang `durationMonths` 1-36 và tính ngày kết thúc bằng
`LocalDate.plusMonths`. Flyway V12-V13 bổ sung snapshot tháng, trạng thái renewal
`CANCELLED` và audit mà không sửa V1-V11.

Member có thể hủy đăng ký mới/renewal `PENDING` của chính mình. Admin có thể hủy
request chờ, renewal chờ và subscription `ACTIVE`. Service lấy identity từ JWT,
gọi AccountStatusGuard, khóa bản ghi, lưu `cancelledBy/cancelledAt` và giữ snapshot.
Hủy renewal không đổi `endDate`; hủy subscription không đổi trạng thái tài khoản.

Frontend Việt hóa Admin Packages, hiển thị tháng, thêm danger action, dialog xác
nhận, loading/disabled state và tăng typography desktop. Kết quả tự động: Flyway
validate 13 migration, Backend **382/382**, Frontend **165/165**, Vite build pass;
OpenAPI có 29 operation và Postman có 55 request.

## 4.15. Local QA M1-M3 và đóng Ngày 20

Ngày 20 thực hiện quality gate local theo kế hoạch, không mở thêm feature. Backend
chạy `mvnw.cmd clean test` đạt 382/382 test; Flyway validate 13 migration và
Hibernate khởi động thành công trên MySQL 8.0.44. Frontend chạy full Vitest đạt
165/165 test trên 37 test files và Vite production build pass.

Các flow Landing/Auth, Profile/Calculator/Body Progress, Package Catalog,
Subscription lifecycle, Renewal/Cancel, SubscriptionGuard, expiry reminder và
PT ownership đã được kiểm tra qua localhost, Swagger và Postman theo test guide.
Kết quả không ghi nhận lỗi P0/P1. Postman collection có 55 request và OpenAPI
source có 29 operation. Các API AI/Workout vẫn chưa thuộc M1-M3 và không được
đánh dấu đã triển khai.

Ngày 20 hoàn thành local gate. Deploy Gate 1 được thực hiện ở Ngày 21; snapshot
này chưa tuyên bố deploy staging thành công.

## 4.16. Minh chứng Local QA M3 và Deploy Gate 1

Bộ minh chứng Ngày 20 gồm bảy ảnh chụp trực tiếp trên localhost tại
`docs/evidence/m3/`, bao phủ Landing Page, hồ sơ và gói tập Member, quản lý package,
duyệt yêu cầu, cảnh báo hết hạn của Admin và màn hình read-only của PT. Các ảnh
không chứa password, JWT hoặc secret và không dùng ảnh web deploy thay cho kết quả
QA local. Cùng thời điểm chụp, regression được chạy lại với 382 Backend test và
165 Frontend test đều pass; Vite production build thành công.

Deploy Gate 1 ghi nhận frontend root trên Vercel và các endpoint health, package,
OpenAPI của Backend Render hoạt động; CORS chỉ cho phép origin đã cấu hình.
Deep-link `/member/profile` ban đầu trả `404 NOT_FOUND`; sau khi redeploy revision
có SPA rewrite, route đã trả ứng dụng React, chuyển khách chưa xác thực về `/login`
và không ghi nhận console error. Deploy Gate 1 vì vậy được xác nhận pass ngày
13/08/2026; ảnh deploy không được dùng thay cho bộ evidence localhost Ngày 20.
Docker image Backend cũng được build lại thành công bằng Java 21 và chạy với user
không đặc quyền. Theo phạm vi điều chỉnh do chủ dự án xác nhận, các flow Internet
cần tài khoản Member/Admin/PT được hoãn sang đợt sau; báo cáo chỉ xác nhận smoke
hạ tầng/public và không tuyên bố các flow có đăng nhập đã pass trên môi trường deploy.

## 4.17. Hiện thực Exercise Library Ngày 22

Ngày 22 mở đầu M4 bằng phân hệ Exercise Library. Backend ánh xạ `Exercise` vào
bảng `exercises` và bốn `@ElementCollection` cho nhóm cơ phụ, vùng cơ thể, thiết
bị và chống chỉ định. Flyway V14 seed 36 bài tập; V15 hiệu chỉnh phân loại nhóm
cơ phụ của Burpee theo nguyên tắc không sửa migration đã áp dụng. Tên bài tập
được trim, gom khoảng trắng và lowercase thành `normalizedName`; unique constraint
và ánh xạ `DataIntegrityViolationException` cùng bảo vệ mã `EXR-002` khi có race.

Public API gồm list/detail có phân trang, search, filter nhóm cơ/thiết bị/độ khó
và thứ tự ổn định. `ExerciseSpecifications.activeLibrary` chỉ trả bài active cho
Member/PT; Admin API có list riêng đọc cả active/inactive, tạo, cập nhật và vô
hiệu hóa. Soft inactive do Service thực hiện trong transaction, không xóa bản ghi
và không dùng entity-level `@Where`, nhờ đó dữ liệu lịch sử tương lai vẫn tham
chiếu được và Admin không cần native query. JWT, RBAC và `AccountStatusGuard` tiếp
tục áp dụng; Guest nhận `ACC-005`, Member/PT gọi Admin API nhận `AUTH-002`, không
tìm thấy nhận `EXR-001`.

Frontend có thư viện dùng chung cho Member/PT với search debounce, filter,
pagination, detail và đủ loading/error/empty state. Admin có list cả hai trạng
thái, form create/update, dialog xác nhận soft inactive, chống submit lặp và
không cho vô hiệu hóa lần hai. Targeted Backend đạt **25/25 test**, gồm Entity,
repository MySQL thật, Service và controller chạy Spring Security filter thật;
targeted Frontend đạt **15/15 test**. Flyway validate **15 migration**, schema
version 15. Postman có **66 request**, trong đó folder Ngày 22 có 11 request cho
luồng đúng/sai của Exercise. Regression bổ sung đạt **408/408 Backend test** và
**180/180 Frontend test** trên 41 test files; Vite production build thành công.
Quality gate và tag toàn M4 vẫn thuộc Ngày 26.

## 4.18. Hiện thực Workout Plan persistence và current read flow Ngày 23

Ba thực thể `WorkoutPlan`, `WorkoutDay` và `WorkoutPlanExercise` được ánh xạ trực
tiếp lên schema V5 hiện hữu, không tạo migration mới. Quan hệ tới `User` và
`Exercise` dùng LAZY và không cascade xóa master data; cây aggregate từ Plan tới
Day và PlanExercise dùng cascade/orphan removal. `WorkoutPlan` có optimistic lock,
generated key read-only và ba trạng thái `DRAFT`, `ACTIVE`, `ARCHIVED`.

API `GET /api/v1/member/workout-plans/current` lấy Member ID từ principal, kiểm
tra trạng thái tài khoản và truy vấn duy nhất plan `ACTIVE` của chính Member.
Fetch join tải toàn bộ Day, PlanExercise và Exercise trong một SQL; Service sắp
xếp theo `dayNumber`/`exerciseOrder` rồi tạo nested DTO. Vì đây là quyền đọc dữ
liệu đã phát sinh, API không phụ thuộc Subscription còn hiệu lực. Exercise đã
inactive vẫn được trả tên khi còn nằm trong giáo án lịch sử. Không có plan hiện
hành trả HTTP 404 `WRK-001` với `requiredPlanStatus=ACTIVE`.

Frontend route `/member/workout` hiển thị tên, nguồn, thời điểm kích hoạt, lịch
tập và thông số sets/reps/RPE/rest; có loading, lỗi, empty state riêng cho
`WRK-001` và link tới Exercise Library. Không có thao tác Activate trong Ngày 23.
Kiểm thử đạt 22/22 ca Workout Plan backend, 430/430 backend regression, 10/10 ca
frontend feature và 190/190 frontend regression; Vite build pass, Flyway validate
15 migration và Hibernate xác nhận mapping tương thích MySQL. Activation/archive,
Recommendation M5 đã hoàn thành source ở Ngày 27; Workout Log chưa được tuyên bố
hoàn thành trước M6 quality gate.

## 4.19. Hiện thực kích hoạt Workout Plan Ngày 24

API `PATCH /api/v1/member/workout-plans/{id}/activate` lấy Member ID từ JWT
principal, tải giáo án theo ownership và chỉ chấp nhận trạng thái `DRAFT` có cấu
trúc hoàn chỉnh. `SubscriptionGuard` tiếp tục áp dụng BR-25 theo ngày nghiệp vụ
Việt Nam; tài khoản bị khóa/vô hiệu hóa và gói hết hạn hoặc chưa bắt đầu đều bị
chặn bằng error contract hiện hành.

Service kích hoạt dùng một transaction cho toàn bộ vòng đời. Danh sách plan của
Member được khóa pessimistic theo thứ tự ổn định, plan `ACTIVE` cũ chuyển thành
`ARCHIVED` và được flush để giải phóng generated unique key trước khi plan mới
chuyển thành `ACTIVE`. `activatedAt` lấy từ `Clock` dưới dạng UTC. `@Version` và
snapshot aggregate phát hiện thay đổi giữa bước đọc và bước khóa; request thua
trong cạnh tranh nhận HTTP 409 `CON-001`, không để hai plan ACTIVE đồng thời.

Frontend nhận preview `DRAFT` từ luồng Recommendation, hiển thị trạng thái plan,
dialog xác nhận và cảnh báo plan cũ sẽ được archive. Trong lúc gọi API, nút bị
khóa để ngăn gửi lặp. Thành công làm mới current plan; `SUB-001`, `CON-001` và
`VAL-001` có thông báo riêng và client không tự retry thao tác ghi.

Kết quả kiểm thử đạt **455/455 Backend test** và **200/200 Frontend test**;
Vite production build thành công, Flyway giữ nguyên 15 migration. Integration
test MySQL bao phủ ownership, ngày hiệu lực subscription, archive/activate,
rollback database thực tế và hai request đồng thời một winner. Full manual QA,
ảnh evidence và tag toàn M4 được giữ cho Ngày 26 theo kế hoạch.

## 4.20. Hiện thực rule-based fallback Workout Plan Ngày 25

Fallback được tách thành ba trách nhiệm. `ExerciseWhitelistService` đọc Exercise
active cùng equipment và contraindication metadata, sau đó chỉ giữ bài mà Member
có đủ thiết bị và không giao với injury constraints. Các bài thuộc nhóm cơ mục
tiêu được ưu tiên, còn ID bảo đảm thứ tự xác định được giữa các lần chạy.

`RuleBasedWorkoutPlanGenerator` tạo đúng số ngày theo hồ sơ, xoay vòng danh sách
bài an toàn và không lặp Exercise trong cùng ngày. Số bài mỗi buổi bị giới hạn
theo `maxSessionMinutes`; sets, reps, RPE và thời gian nghỉ dùng tham số phù hợp
trình độ. Mục tiêu hồ sơ được ánh xạ về ba goal mà schema Workout Plan hỗ trợ.
Kết quả luôn là `DRAFT` nguồn `FALLBACK_TEMPLATE`. Khi whitelist rỗng, generator
trả kết quả không khả dụng và không thực hiện bất kỳ thao tác persist nào.

`WorkoutPlanDraftValidator` là cổng hậu kiểm trước bước lưu của M5. Validator
kiểm tra số ngày, day/order liên tiếp, Exercise thuộc whitelist, không duplicate
trong ngày và ngưỡng BR-09A: sets 1-5, reps 1-30, RPE 6-9, nghỉ 30-300 giây.
Frontend Ngày 25 chuẩn bị component preview nguồn fallback, thiết bị và dialog
kích hoạt; fixture chỉ dùng cho test, không tạo dữ liệu giả trong production.

Kiểm thử repository/fallback đạt 17/17; full Backend đạt 494/494 trên 80 test
classes. Frontend workout đạt 24/24, full Frontend đạt 219/219 trên 48 test files
và Vite production build thành công. Ngày 28 bổ sung prompt sanitizer, JSON
schema strict, retry/TimeLimiter/Circuit Breaker Resilience4j và countdown
frontend; không thay đổi API contract hoặc mã lỗi nghiệp vụ.
Flyway giữ 15 migration. Recommendation API, orchestration AI và transaction lưu
Workout Plan DRAFT đã được hiện thực trong source Ngày 27; Postman đã bổ sung
flow generate/latest và các nhánh lỗi. Full source regression đã pass; evidence
manual/provider-mock E2E và tag M5 được dời sang quality gate chung M4+M5+M6 tại Ngày 41 sau M7.

## 4.21. Validator dùng chung và fallback Recommendation Ngày 29

Ngày 29 hoàn thiện lớp hậu kiểm dùng chung cho cả phản hồi AI và dữ liệu fallback.
Workout response phải sử dụng `exerciseId` thuộc whitelist của hội viên, không lặp
bài tập trong cùng ngày, có số ngày và thứ tự ngày liên tục theo hồ sơ. Các tham số
`plannedSets`, `plannedReps`, `plannedRpe` và `restSeconds` được kiểm tra theo BR-09A
với các khoảng lần lượt là `1-5`, `1-30`, `6-9` và `30-300`.

Nutrition response phải có đúng số bữa theo `mealsPerDay`, thời gian hợp lệ và
không chứa thực phẩm xung đột với `dietaryPreference`, `foodAllergies` hoặc
`excludedFoods`. Fallback meal cũng đi qua cùng validator, vì vậy hệ thống không
được lưu một recommendation có workout an toàn nhưng nutrition không an toàn.

Khi AI trả response sai hậu kiểm nghiệp vụ, `RecommendationService` yêu cầu tái
sinh tối đa một lần. Nếu lần thứ hai vẫn không hợp lệ, hệ thống trả fallback với
`recommendationSource = FALLBACK_TEMPLATE` và `warningCode = AI_RESPONSE_INVALID`.
Timeout, HTTP 429 và HTTP 5xx dùng `AI_TIMEOUT`; transport response không hợp lệ
dùng `AI_RESPONSE_INVALID`. Khi cả AI và fallback đều thất bại, API trả `AI-001`
với HTTP 502 và `recommendationPersisted = false`.

Lớp persistence lưu Workout Plan `DRAFT`, `AiRecommendation` và các meal suggestion
trong cùng transaction. Việc flush rõ ràng giúp phát hiện lỗi constraint trong
phạm vi transaction. Integration test MySQL ép lỗi sau khi Workout Plan đã flush,
sau đó kiểm tra trực tiếp năm bảng liên quan và xác nhận transaction rollback không
để lại Workout Plan, ngày tập, bài tập, Recommendation hoặc meal suggestion một phần.

Frontend kết nối trực tiếp với `POST /api/v1/member/recommendations` và
`GET /api/v1/member/recommendations/latest`, tự gắn JWT qua HTTP client, hiển thị
nguồn AI/fallback, cảnh báo timeout hoặc response không hợp lệ, preview lịch tập
theo ngày và cấu trúc bữa ăn theo từng bữa. Khi `AI-001` xảy ra, giao diện hiển thị
lỗi rõ ràng và không mở thao tác kích hoạt giáo án.

Gemini được tích hợp ở lớp provider adapter qua Gemini `generateContent` REST API.
API key, model và base URL chỉ nhận từ biến môi trường; không hardcode secret hoặc
đưa provider-specific contract ra Controller. Backend gửi structured JSON prompt,
đọc nội dung từ `candidates[].content.parts[].text`, sau đó áp dụng JSON Schema
strict và các kiểm tra whitelist/nghiệp vụ trước khi lưu. Timeout, lỗi HTTP và
response sai schema vẫn dùng cơ chế retry, circuit breaker và fallback đã chốt.
Khi cả Gemini và fallback không tạo được kết quả an toàn, API giữ nguyên
`AI-001`/HTTP 502 và transaction không lưu dữ liệu một phần. Frontend giữ nguyên
contract M5, hiển thị loading, nguồn `AI_GENERATED` hoặc `FALLBACK_TEMPLATE`,
warning và error state.

Flow Member sau đó đã được hoàn thiện: Recommendation/Fallback hiển thị thêm
cảnh báo khuyến nghị liên hệ PT và chỉ hiển thị nút **Chấp nhận giáo án** khi
Workout Plan là `DRAFT`. Frontend gọi lại `PATCH /api/v1/member/workout-plans/{id}/activate`
đang có, không gửi `memberId`, không tạo bản sao và không tạo thêm Workout Day
hay Workout Plan Exercise. Backend tiếp tục áp dụng SubscriptionGuard,
AccountStatusGuard, RBAC, ownership theo principal và cơ chế chống activation
đồng thời. Khi thành công, plan chuyển sang `ACTIVE`, UI hiển thị thông báo
`Đã chấp nhận giáo án thành công`, chuyển Member tới `/member/workout` và hiển thị
đầy đủ schedule cùng exercise của plan vừa chấp nhận; khi lỗi, Member ở lại
Recommendation để xem mã lỗi và thử lại.

Kết quả kiểm thử Ngày 30: targeted Backend **22/22**, Recommendation integration
**5/5**, full Backend **518/518**, full Frontend **226/226**, Vite production build
thành công và Flyway validate **15 migration**. Manual localhost, provider-mock E2E,
evidence, Postman và tag M5 được dời sang quality gate chung M4+M5+M6 tại Ngày 41 sau M7, không gộp vào
kết quả coding của Ngày 30.

## 4.22. Hiện thực Workout Log backend Ngày 32

Ngày 32 hiện thực lớp ghi nhận kết quả tập luyện trên hai bảng `workout_sessions`
và `workout_logs` đã có trong Flyway V5. `WorkoutSession` gom các log của cùng
Member trong một ngày và được bảo vệ bởi unique key `(member_id, session_date)`.
`WorkoutLog` dùng unique key `(member_id, log_date, exercise_id)` để thực hiện
update-in-place theo BR-19; composite foreign key tới Session đồng thời bảo đảm
Member và ngày của log không bị lệch khỏi session.

API `POST /api/v1/member/workout-logs` lấy định danh Member từ
`AuthenticatedUserPrincipal`, không tin ID do client tự gửi. Service kiểm tra
AccountStatusGuard, SubscriptionGuard, detail thuộc Workout Plan `ACTIVE` của chính
Member, `exerciseId` khớp detail và ngày log không ở tương lai theo timezone
`Asia/Ho_Chi_Minh`. Các giá trị actual được giới hạn theo BR-09B: sets `1..10`,
reps `1..100`, RPE `1..10` và weight không âm. Bản ghi mới trả `201 Created`; bản
ghi cùng Member/ngày/bài tập được cập nhật tại chỗ và trả `200 OK`. Unique constraint
ở database và ánh xạ lỗi cạnh tranh sang `CON-001` bảo vệ hai request đồng thời.

Hai API đọc là `GET /api/v1/member/workout-logs` với phân trang/lọc ngày và
`GET /api/v1/member/workout-logs/exercises/{exerciseId}` để tổng hợp lịch sử theo
bài tập. Các API đọc chỉ kiểm tra trạng thái tài khoản, không khóa lịch sử khi
subscription hết hạn. Exercise inactive vẫn được đọc qua lịch sử để không làm mất
ngữ nghĩa dữ liệu đã phát sinh. Các repository đều owner-scoped theo principal;
không tạo Entity hay truy vấn N+1 ngoài phạm vi schema đã chốt.

Frontend bổ sung route `/member/workout-log`, form ghi kết quả, lọc theo ngày,
lịch sử phân trang và các trạng thái loading/error/empty. Current Workout Plan
trả `workoutPlanDetailId` cho từng exercise để frontend gửi đúng detail sở hữu;
frontend không cho người dùng tự nhập detail ID.

Kiểm thử Ngày 32 đạt **29/29 targeted Backend** gồm service, controller, plan
contract và integration MySQL 3/3. Full Backend regression đạt **534/534**,
Flyway validate **15 migration** và Hibernate khởi động thành công. Full Frontend
regression đạt **234/234** trên 53 test files và Vite production build pass.
Đây là kết quả coding, automated verification và cập nhật Postman collection;
manual localhost, evidence và quality gate M4+M5+M6 được gộp để đánh giá tại Ngày
41 (01/09/2026) sau M7, không ghi nhận pass quality gate trước.

## 4.23. Progress Analytics API Ngày 33

Backend bổ sung `GET /api/v1/member/body-progress/analytics` với bộ lọc tùy chọn
theo `startDate` và `endDate`. Dữ liệu được lấy theo Member ID trong JWT principal
và gồm ba chuỗi: `timeseries` cân nặng, `workoutFrequencyByWeek` theo tuần ISO
và `weightProgressByExercise` với mức tạ tối đa theo exercise/ngày.

Tần suất tập được tính theo số ngày `logDate` phân biệt, không đếm số dòng log
của từng exercise. Các truy vấn đều giới hạn theo owner và khoảng ngày, exercise
đã inactive vẫn giữ tên trong dữ liệu lịch sử. Khoảng ngày đảo trả `VAL-001`, còn
Member chưa có dữ liệu nhận các mảng rỗng theo response contract.

Targeted Backend đạt **13/13 test pass**, gồm grouping ISO week, max weight,
ownership, date range, empty data, controller/security/OpenAPI và integration
MySQL với dữ liệu Workout Log thật. Frontend chart và dashboard integration được
giữ cho Ngày 34.

## 4.24. Admin Dashboard Statistics API Ngày 34

Để phục vụ Dashboard Admin, backend bổ sung `GET /api/v1/admin/statistics/summary`.
Endpoint yêu cầu `ROLE_ADMIN`, lấy identity từ principal và kiểm tra trạng thái tài
khoản bằng `AccountStatusGuard`. Service không tải danh sách người dùng,
subscription hoặc exercise lên bộ nhớ để đếm mà thực hiện các aggregate query trực
tiếp trên MySQL.

Response gồm tổng số Member, subscription ACTIVE còn hiệu lực theo ngày nghiệp vụ,
tổng số bài tập gốc, tổng giá trị các subscription đã xác nhận (`ACTIVE` hoặc
`EXPIRED`) và thời điểm sinh response. OpenAPI, Postman và error contract `ACC-005`/
`AUTH-002` được cập nhật đồng bộ. Targeted backend đạt **5/5 test pass**.

## 4.25. Notification Center Foundation Ngày 34

Backend đã hiện thực nền Notification Center bằng migration V16 và các lớp Entity,
Repository, Service, DTO, Controller. Bốn endpoint dùng principal làm recipient:
list phân trang có lọc unread, unread count, mark một thông báo đã đọc và mark tất
cả đã đọc. Truy vấn luôn giới hạn theo recipient; thao tác sai owner trả `NOT-001`,
mark đã đọc và mark-all có tính idempotent.

Response không serialize Entity, dùng `PageResponse`/`ApiResponse` chuẩn và đã công
bố trong OpenAPI/Postman. Targeted notification backend đạt **6/6 test pass**, Flyway
validate 16 migration và áp dụng V16 thành công trên MySQL local. Tại thời điểm
Ngày 34, producer sau commit và scheduled expiry notification được giữ cho Ngày
37; hạng mục này sau đó đã được hiện thực và kiểm chứng trong M7.

## Phạm vi mở rộng Notification Center M6/M7

Foundation persistence/API/UI của Notification Center đã được hiện thực trong
Ngày 34: lưu MySQL, REST polling cho Admin, Member, PT, bảng `notifications`,
quan hệ tới `users`, unread/readAt, route nội bộ và deduplication key. API nền gồm
list phân trang, unread count, mark-read và mark-all.

Kiến trúc chọn application event với listener AFTER_COMMIT cho các sự kiện
Membership/Renewal/PT assignment và scheduled producer cho hạn 30/5/1/expired.
Lựa chọn này giữ transaction nghiệp vụ chính độc lập; unique dedup key ngăn
job/listener tạo trùng. Frontend dùng chuông, badge, dropdown và trang tất cả
thông báo dùng chung giữa ba layout, poll 45 giây và refetch khi focus.
WebSocket, SSE, broker, push, email/SMS và microservice riêng được giữ cho hướng
phát triển sau MVP.

Kế hoạch triển khai chia hai phần: nền persistence/API/UI ở Ngày 34-35 M6;
M7 bắt đầu ở Ngày 36 sau targeted test M6; producer và hardening hoàn thiện trong
đợt tăng tốc Ngày 38;
Notification producer được hiện thực bằng application event và listener
`AFTER_COMMIT` chạy transaction mới. Các sự kiện subscription, renewal và PT
assignment tạo notification đúng recipient; scheduler dùng Business Clock phát
mốc 30/5/1 ngày và expired, chống trùng bằng deduplication key. Kết quả kiểm thử
M7: targeted Backend 70/70, integration role transition 6/6, full Backend 565/565,
full Frontend 272/272 và Vite build thành công. Docker build/up/smoke pass với
MySQL và Backend healthy, Flyway V1-V17 trên schema sạch và Nginx trả 200 cho
root cùng các SPA deep-link chính; stack được hạ sau kiểm thử.

Audit tổng thể M1-M7 bổ sung màn hình Admin PT Assignment kết nối API thật và
Postman Admin Package CRUD. Artifacts dữ liệu được đồng bộ ở 29 bảng, 17 migration,
 19 Entity nghiệp vụ; collection Postman hiện có 120 request và 50 operation
Controller. Notification navigation
chặn URL ngoài, protocol-relative và backslash trước khi gọi React Router.
React Router được nâng lên 7.18.3; production dependency audit không còn advisory.
QA role-management ở Ngày 38, tài liệu/rehearsal Ngày 39 và M7 completion Ngày
40. Source và module verification M7 đã hoàn thành; Full local QA M4+M5+M6 và
Deploy Gate 2 vẫn ở Ngày 41 sau M7. Không coi Full QA hoặc Deploy Gate 2 là pass
chỉ từ kết quả source/targeted test.

## 4.26. Rà soát source M6 Ngày 35

Ngày 35 tập trung rà soát tích hợp backend của Workout Log, Progress Analytics,
Admin Dashboard Statistics và Notification foundation. Các luồng dùng principal
để xác định owner, gọi `AccountStatusGuard`, giữ RBAC và response/error contract;
Workout Log có transaction, unique constraint theo Member/ngày/bài tập và xử lý
cạnh tranh khi ghi cùng ngày. Progress Analytics lọc owner/khoảng ngày, nhóm tuần
ISO và không đếm trùng ngày; các aggregate Admin chạy trực tiếp trên database;
Notification giới hạn theo recipient, hỗ trợ `NOT-001`, mark-read/read-all
idempotent và dùng `Clock` cho timestamp.

Rà soát frontend phát hiện và đã sửa một lệch contract nhỏ: client Workout Log
trước đó chưa nhận diện `EXR-001` khi exercise không tồn tại, nên có thể hiển thị
nhầm thành lỗi hệ thống. API client hiện giữ nguyên mã lỗi backend và đã có test
hồi quy; frontend full test sau sửa đạt 259/259.

Trong lần rà soát này, Maven không tải được Spring Boot parent POM từ Maven Central
do môi trường bị chặn kết nối (`Permission denied`). Vì vậy chưa tuyên bố targeted
hoặc full Backend test của Ngày 35 pass. Kết quả test đã xác nhận từ Ngày 34 vẫn
được giữ nguyên; full local QA M4-M6, evidence và Deploy Gate 2 được thực hiện ở
Ngày 41 sau khi M7 hoàn thành theo kế hoạch mới.

Đợt hardening trước Full Local QA bổ sung điều hướng Exercise Library theo role,
direct route Admin Dashboard, filter Workout Log theo exercise, meal portions cùng
target calories/macros do Backend phân bổ và recovery guidance. Member có thể hủy
plan DRAFT/ACTIVE bằng chuyển trạng thái sang ARCHIVED; hệ thống không xóa plan,
meal, Workout Day/Exercise hoặc Workout Log và không chỉnh sửa inplace plan ACTIVE.
Automated regression sau hardening và update plan đạt 581/581 Backend test, 276/276 Frontend
test và Vite production build pass; manual localhost/evidence chưa được suy diễn
từ kết quả tự động này.

## Phụ lục - Kết quả Full Local QA và Release Preparation

**Ngày ghi nhận:** 01/09/2026
**HEAD được rà soát:** `85f42ba` (`main` đồng bộ `origin/main`)
**Phạm vi:** M4-M7 hardening trên local; không sử dụng website deploy.

### Kết quả tự động

| Hạng mục | Kết quả | Ghi chú |
|---|---|---|
| Backend full regression | PASS - 581/581 | 0 failure, 0 error, 0 skipped |
| Frontend full test | PASS - 276/276 | 69 test files |
| Frontend production build | PASS | Vite build thành công; còn cảnh báo bundle >500 kB |
| npm production audit | PASS | 0 vulnerabilities |
| Flyway/Hibernate | PASS | 17 migration, schema version 17, Hibernate validate pass |
| Database/ERD | PASS | 29 bảng trong schema draft và ERD; 19 Entity nghiệp vụ |
| API/Postman JSON | PASS | 50 Controller operations; collection parse hợp lệ, 120 request |
| Newman - Auth/RBAC | PASS | 21 request, 22 assertion với fixture local tạm |
| Newman - Profile/Progress/Package/Subscription | PASS | 17 request, 17 assertion với fixture local sạch |
| Docker Compose build/up/health/deep-link | PASS | MySQL và Backend healthy; Nginx trả HTTP 200 cho root và các deep-link M4-M7 |
| `git diff --check` | PASS | Không có whitespace error |

### Manual UI và AI

Manual localhost các phase M1-M7 và AI success/timeout/invalid/fallback/fallback
failure được người dùng xác nhận đã kiểm thử thành công. Lượt hardening này không
bổ sung ảnh evidence M4-M7 vào repository; các evidence lịch sử M2/M3 đang có được
giữ nguyên. Trạng thái evidence mới được ghi là: **Manual evidence do người dùng
xác nhận, chưa lưu ảnh M4-M7 trong repository**. Không đưa password, JWT, API key,
database credential hoặc connection string vào báo cáo.

### Release preparation

- Source đã bổ sung direct `/admin/dashboard`, navigation Exercise Library và
  Notification theo role, Workout Log filter theo `exerciseId`, meal quantity,
  recovery guidance, Backend nutrition allocation và archive plan không xóa lịch sử.
- Postman đã bổ sung request archive và update detail; collection hiện hành có 120 request.
- Dockerfile, Nginx, Compose, healthcheck, non-root runtime và SPA deep-link đã
  được chạy thực tế. Backend chạy user `smartgym`; Frontend chạy Nginx unprivileged
  và lắng nghe nội bộ tại cổng 8080, vẫn công bố localhost cổng 8081.

### Blocker và test gap

- Docker quality gate: **PASS**. `docker compose build`, `up -d`, healthcheck và
  root/deep-link HTTP 200 đã chạy thực tế; stack đã được dừng sạch bằng `docker compose down`.
- Newman runner: đã chạy thực tế bằng Newman tạm thời, không thêm dependency hay file
  environment chứa credential vào repository. Hai nhóm độc lập đạt 38 request và 39
  assertion. Full collection 120 request chưa được phép gọi PASS vì các folder còn lại
  cần fixture trạng thái riêng (PT, subscription ACTIVE/EXPIRED, workout plan
  DRAFT/ARCHIVED và notification) và một lượt chạy chung sẽ tạo false failure do
  precondition chồng chéo.
- Full Local QA quality gate: manual localhost và AI provider mock được người dùng xác
  nhận; automated regression và Docker đạt. Full Newman 120 request được chủ dự án
  chấp nhận bỏ qua vì collection cần fixture trạng thái độc lập giữa các folder; kết quả
  Newman đã chạy được giữ ở mức targeted, không diễn giải thành full-run PASS.
- Repository hiện còn nhiều file modified/untracked từ các thay đổi M4-M7; chưa
  commit, chưa tạo tag M4/M5/M6 và chưa push trong lần rà soát này.
