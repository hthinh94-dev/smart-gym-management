import type { AdminSubscriptionRequest } from "../types/adminSubscription.types";

export function ApproveSubscriptionDialog({
    item,
    isPending,
    error,
    onConfirm,
    onCancel,
}: {
    item: AdminSubscriptionRequest;
    isPending: boolean;
    error?: string;
    onConfirm: () => void;
    onCancel: () => void;
}) {
    const isRenewal = item.requestType === "RENEWAL";
    return <div className="admin-dialog-backdrop" role="presentation">
        <section className="admin-dialog" role="dialog" aria-modal="true" aria-labelledby="approveSubscriptionTitle">
            <p className="page-eyebrow">Xác nhận thao tác</p>
            <h2 id="approveSubscriptionTitle">{isRenewal ? "Duyệt gia hạn gói tập" : "Duyệt đăng ký gói tập"}</h2>
            <p>{isRenewal
                ? `Thời hạn gói ${item.packageName} của ${item.memberName} sẽ được cộng tiếp từ ngày kết thúc hiện tại`
                : `Gói ${item.packageName} của ${item.memberName} sẽ được kích hoạt từ ngày duyệt`}</p>
            {error && <div className="admin-dialog-error" role="alert">{error}</div>}
            <div className="admin-dialog-actions">
                <button type="button" onClick={onCancel} disabled={isPending}>Quay lại</button>
                <button type="button" className="admin-primary-action" onClick={onConfirm} disabled={isPending}>{isPending ? "Đang duyệt" : "Xác nhận duyệt"}</button>
            </div>
        </section>
    </div>;
}
