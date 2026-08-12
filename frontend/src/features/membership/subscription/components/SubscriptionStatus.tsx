import type {
    CurrentMemberSubscription,
    PendingMemberSubscription,
    PendingRenewalState,
} from "../types/memberSubscription.types";
import { getExpirySeverity } from "../types/expiringSubscription.types";

const money = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 });

function formatDate(value: string) {
    return new Intl.DateTimeFormat("vi-VN", { dateStyle: "medium" }).format(new Date(`${value}${value.length === 10 ? "T00:00:00" : ""}`));
}

export function SubscriptionStatus({
    current,
    pending,
    pendingDurationMonths,
    pendingRenewal,
    onRenew,
    isRenewing,
    error,
    onCancelPending,
    isCancelling,
}: {
    current?: CurrentMemberSubscription;
    pending?: PendingMemberSubscription;
    pendingDurationMonths?: number;
    pendingRenewal?: PendingRenewalState;
    onRenew?: () => void;
    isRenewing?: boolean;
    error?: string;
    onCancelPending?: () => void;
    isCancelling?: boolean;
}) {
    if (current) {
        const canRenew = current.daysRemaining > 0;
        const expirySeverity = getExpirySeverity(current.daysRemaining);
        const expiryTitle = current.daysRemaining === 1
            ? "Gói tập hết hạn sau 1 ngày"
            : current.daysRemaining <= 5
                ? "Gói tập sắp hết hạn"
                : current.daysRemaining <= 15
                    ? "Cần chuẩn bị gia hạn"
                    : "Nhắc gia hạn sớm";
        return <section className="subscription-status subscription-status-active" aria-labelledby="currentSubscriptionTitle">
            <div className="subscription-status-heading">
                <div><p className="page-eyebrow">Gói tập hiện hành</p><h2 id="currentSubscriptionTitle">Bạn đang có gói ACTIVE</h2></div>
                <span className="subscription-badge active">ACTIVE</span>
            </div>
            <dl className="subscription-details">
                <div><dt>Gói tập</dt><dd>{current.packageName}</dd></div>
                <div><dt>Ngày bắt đầu</dt><dd>{formatDate(current.startDate)}</dd></div>
                <div><dt>Ngày kết thúc</dt><dd>{formatDate(current.endDate)}</dd></div>
                <div><dt>Còn lại</dt><dd>{current.daysRemaining} ngày</dd></div>
            </dl>
            {expirySeverity && <div className={`subscription-expiry-notice ${expirySeverity}`} role="status">
                <strong>{expiryTitle}</strong>
                <span>Còn {current.daysRemaining} ngày đến ngày kết thúc, bạn có thể gửi yêu cầu gia hạn ngay trên trang này</span>
            </div>}
            <p className="subscription-status-note">Gia hạn sẽ cộng thêm thời lượng vào ngày kết thúc hiện tại và không tạo gói ACTIVE thứ hai</p>
            {error && <div className="subscription-api-error" role="alert">{error}</div>}
            {pendingRenewal
                ? <div className="subscription-renewal-pending" role="status"><strong>Yêu cầu gia hạn đang PENDING</strong><span>Thông tin gói hiện hành vẫn được giữ nguyên trong khi chờ quản trị viên phê duyệt</span>{onCancelPending && <button className="danger-action" type="button" onClick={onCancelPending} disabled={isCancelling}>{isCancelling ? "Đang hủy yêu cầu" : "Hủy yêu cầu gia hạn"}</button>}</div>
                : canRenew && <button className="primary-action subscription-renew-button" type="button" onClick={onRenew} disabled={isRenewing}>{isRenewing ? "Đang gửi yêu cầu gia hạn" : "Gửi yêu cầu gia hạn"}</button>}
            {!canRenew && <p className="subscription-renewal-unavailable">Gói tập không còn hiệu lực để gia hạn</p>}
        </section>;
    }

    if (!pending) return null;
    return <section className="subscription-status subscription-status-pending" aria-labelledby="pendingSubscriptionTitle">
        <div className="subscription-status-heading">
            <div><p className="page-eyebrow">Yêu cầu đăng ký</p><h2 id="pendingSubscriptionTitle">Yêu cầu đang chờ duyệt</h2></div>
            <span className="subscription-badge pending">PENDING</span>
        </div>
        <dl className="subscription-details">
            <div><dt>Gói tập</dt><dd>{pending.packageName}</dd></div>
            <div><dt>Giá tại thời điểm đăng ký</dt><dd>{money.format(pending.price)}</dd></div>
            {pendingDurationMonths && <div><dt>Thời hạn snapshot</dt><dd>{pendingDurationMonths} tháng</dd></div>}
            <div><dt>Thời điểm gửi</dt><dd>{formatDate(pending.requestedAt)}</dd></div>
        </dl>
        <p className="subscription-status-note">Yêu cầu đã được ghi nhận, vui lòng chờ quản trị viên phê duyệt</p>
        {onCancelPending && <button className="danger-action subscription-cancel-button" type="button" onClick={onCancelPending} disabled={isCancelling}>{isCancelling ? "Đang hủy yêu cầu" : "Hủy yêu cầu đăng ký"}</button>}
    </section>;
}
