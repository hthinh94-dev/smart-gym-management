import type { AdminUser } from "../types/adminUser.types";

export function PromoteMemberDialog({ user, isPending, apiError, onClose, onConfirm }: { user: AdminUser | null; isPending: boolean; apiError?: string; onClose: () => void; onConfirm: () => void }) {
    if (!user) return null;
    return <div className="dialog-backdrop" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget && !isPending) onClose(); }}>
        <section className="admin-dialog admin-dialog-confirm" role="dialog" aria-modal="true" aria-labelledby="promoteMemberDialogTitle">
            <header><div><p>Thay đổi vai trò</p><h2 id="promoteMemberDialogTitle">Chuyển thành PT</h2></div><button className="dialog-close" type="button" aria-label="Đóng dialog" disabled={isPending} onClick={onClose}>×</button></header>
            <div className="dialog-user-summary"><strong>{user.fullName}</strong><span>{user.email}</span></div>
            <dl className="role-transition-summary"><div><dt>Vai trò hiện tại</dt><dd>MEMBER</dd></div><div><dt>Vai trò mới</dt><dd>PT</dd></div></dl>
            <p className="dialog-confirm-copy">Bạn có chắc muốn chuyển tài khoản này thành huấn luyện viên PT? Hồ sơ và lịch sử của người dùng vẫn được giữ nguyên</p>
            {apiError && <p className="dialog-error" role="alert">{apiError}</p>}
            <div className="dialog-actions"><button className="secondary-button" type="button" disabled={isPending} onClick={onClose}>Hủy</button><button className="success-button" type="button" disabled={isPending} onClick={onConfirm}>{isPending ? "Đang chuyển" : "Xác nhận chuyển thành PT"}</button></div>
        </section>
    </div>;
}
