# Biên bản Deploy Gate 1 - M1 đến M3

Ngày kiểm tra: 13/08/2026.

## Môi trường

- Frontend: `https://smart-gym-management-sigma.vercel.app/`
- Backend: `https://smart-gym-backend-m3.onrender.com`
- Database: Aiven MySQL, credential chỉ lưu trong environment của dịch vụ.
- Revision deploy đã smoke test: `c0d7104` trên branch
  `chore/day-21-deploy-gate-1`.
- Deploy baseline: `6d460da` trên `main`, tag `deploy-m1-m3` đã push và giữ tại
  revision đã qua smoke test.
- Final Day 21 merge: `277fd80` trên `main`, bổ sung env example, tài liệu deploy
  và bản sửa UI đã qua regression mà không di chuyển tag đã công bố.

## Kết quả

- Frontend root trả HTTP 200 và render Landing Page.
- Direct navigation `/member/profile` trả ứng dụng React và chuyển khách chưa xác
  thực về `/login`; không còn Vercel `404 NOT_FOUND`.
- Browser console không có error trong lượt kiểm tra deep-link.
- Backend `/actuator/health` trả `UP` với liveness/readiness.
- Package API và OpenAPI trả HTTP 200; runtime có 29 operation.
- CORS trả allow-origin cho đúng domain Vercel và từ chối origin ngoài allowlist.
- Full nghiệp vụ M1-M3 đã được kiểm thử trên localhost trước deploy: Backend
  382/382, Frontend 165/165, Vite build pass.
- Các flow Internet cần tài khoản Member/Admin/PT được chủ dự án chủ động hoãn
  sang đợt kiểm tra sau. Biên bản không tuyên bố các flow có đăng nhập đã pass trên
  Aiven/Render/Vercel và việc hoãn này không thay đổi kết quả regression local.

## Evidence

Theo yêu cầu nghiệm thu, ảnh UI dùng bộ localhost tại `../m3/`; không lưu ảnh web
deploy trong biên bản này. Không có token, password, connection string hoặc secret
trong tài liệu.

**Kết luận:** Deploy Gate 1 pass, đủ điều kiện merge `main` và gắn tag
`deploy-m1-m3`.
