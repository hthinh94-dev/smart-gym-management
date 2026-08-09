import type { AdminSubscriptionRequest } from "../types/adminSubscription.types";

export function CancelSubscriptionDialog({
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
    return <div className="admin-dialog-backdrop" role="presentation">
        <section className="admin-dialog admin-dialog-danger" role="dialog" aria-modal="true" aria-labelledby="cancelSubscriptionTitle">
            <p className="page-eyebrow">Xác nhận thao tác</p>
            <h2 id="cancelSubscriptionTitle">Hủy yêu cầu đăng ký</h2>
            <p>Yêu cầu gói {item.packageName} của {item.memberName} sẽ chuyển sang CANCELLED và vẫn được giữ trong lịch sử</p>
            {error && <div className="admin-dialog-error" role="alert">{error}</div>}
            <div className="admin-dialog-actions">
                <button type="button" onClick={onCancel} disabled={isPending}>Quay lại</button>
                <button type="button" className="admin-danger-action" onClick={onConfirm} disabled={isPending}>{isPending ? "Đang hủy" : "Xác nhận hủy"}</button>
            </div>
        </section>
    </div>;
}
