import type { AdminSubscriptionRequest } from "../types/adminSubscription.types";

function formatDate(value?: string) {
    if (!value) return "Chưa xác lập";
    const date = value.length === 10 ? new Date(`${value}T00:00:00`) : new Date(value);
    return Number.isNaN(date.getTime())
        ? "Chưa xác lập"
        : new Intl.DateTimeFormat("vi-VN", { dateStyle: "medium" }).format(date);
}

function requestKey(item: AdminSubscriptionRequest) {
    return `${item.requestType}-${item.requestId}`;
}

export function SubscriptionRequestTable({
    items,
    isLoading,
    pendingKey,
    onApprove,
    onCancel,
}: {
    items: AdminSubscriptionRequest[];
    isLoading: boolean;
    pendingKey?: string;
    onApprove: (item: AdminSubscriptionRequest) => void;
    onCancel: (item: AdminSubscriptionRequest) => void;
}) {
    if (isLoading) {
        return <div className="admin-table-state" role="status">Đang tải yêu cầu gói tập</div>;
    }
    if (!items.length) {
        return <div className="admin-table-state">
            <h2>Chưa có yêu cầu đang chờ xử lý</h2>
            <p>Danh sách sẽ cập nhật khi hội viên gửi đăng ký mới hoặc yêu cầu gia hạn</p>
        </div>;
    }

    return <div className="admin-table-shell admin-subscription-table">
        <table>
            <thead><tr><th>Hội viên</th><th>Loại yêu cầu</th><th>Gói tập</th><th>Thời điểm gửi</th><th>Thời hạn</th><th>Thao tác</th></tr></thead>
            <tbody>{items.map((item) => {
                const isPending = pendingKey === requestKey(item);
                const canCancel = item.requestType === "RENEWAL" || item.status === "PENDING" || item.status === "ACTIVE";
                return <tr key={requestKey(item)}>
                    <td><strong>{item.memberName}</strong><span>{item.memberEmail}</span></td>
                    <td><span className={`request-type request-type-${item.requestType.toLowerCase()}`}>{item.requestType === "NEW_SUBSCRIPTION" ? "Đăng ký mới" : "Gia hạn"}</span></td>
                    <td>{item.packageName}</td>
                    <td>{formatDate(item.requestedAt)}</td>
                    <td>{item.requestType === "RENEWAL"
                        ? `${formatDate(item.previousEndDate ?? item.endDate)} đến ${formatDate(item.newEndDate)}`
                        : `${formatDate(item.startDate)} đến ${formatDate(item.endDate)}`}</td>
                    <td><div className="admin-row-actions">
                        {item.status === "PENDING" && <button className="admin-approve-action" type="button" onClick={() => onApprove(item)} disabled={isPending}>Duyệt</button>}
                        {canCancel && <button className="danger-action admin-cancel-action" type="button" onClick={() => onCancel(item)} disabled={isPending}>Hủy</button>}
                    </div></td>
                </tr>;
            })}</tbody>
        </table>
    </div>;
}
