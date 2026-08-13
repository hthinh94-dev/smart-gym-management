# Biên bản Deploy Gate 1 - M1 đến M3

Ngày kiểm tra: 13/08/2026.

## Môi trường

- Frontend: `https://smart-gym-management-sigma.vercel.app/`
- Backend: `https://smart-gym-backend-m3.onrender.com`
- Database: Aiven MySQL, credential chỉ lưu trong environment của dịch vụ.
- Revision đã smoke test: `c0d7104` trên branch `chore/day-21-deploy-gate-1`.

## Kết quả

- Frontend root trả HTTP 200 và render Landing Page.
- Direct navigation `/member/profile` trả ứng dụng React và chuyển khách chưa xác
  thực về `/login`; không còn Vercel `404 NOT_FOUND`.
- Browser console không có error trong lượt kiểm tra deep-link.
- Backend `/actuator/health` trả `UP` với liveness/readiness.
- Package API và OpenAPI trả HTTP 200.
- CORS trả allow-origin cho đúng domain Vercel và từ chối origin ngoài allowlist.
- Full nghiệp vụ M1-M3 đã được kiểm thử trên localhost trước deploy: Backend
  382/382, Frontend 165/165, Vite build pass.

## Evidence

Theo yêu cầu nghiệm thu, ảnh UI dùng bộ localhost tại `../m3/`; không lưu ảnh web
deploy trong biên bản này. Không có token, password, connection string hoặc secret
trong tài liệu.

**Kết luận:** Deploy Gate 1 pass, đủ điều kiện merge `main` và gắn tag
`deploy-m1-m3`.
