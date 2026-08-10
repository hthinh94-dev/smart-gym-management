import { getExpiryLabel, getExpirySeverity, type ExpiringSubscription } from "../../../membership/subscription/types/expiringSubscription.types";

const dateFormatter = new Intl.DateTimeFormat("vi-VN", { day: "2-digit", month: "2-digit", year: "numeric" });

function formatDate(value: string) {
    return dateFormatter.format(new Date(`${value}${value.length === 10 ? "T00:00:00" : ""}`));
}

export function ExpiringSubscriptionTable({ items }: { items: ExpiringSubscription[] }) {
    return <div className="expiry-table admin-expiry-table">
        <table>
            <thead><tr>
                <th>Hội viên</th>
                <th>Gói tập</th>
                <th>Ngày bắt đầu</th>
                <th>Ngày kết thúc</th>
                <th>Còn lại</th>
                <th>Mức cảnh báo</th>
            </tr></thead>
            <tbody>{items.map((item) => {
                const severity = getExpirySeverity(item.daysRemaining) ?? "early";
                return <tr key={item.subscriptionId}>
                    <td><strong>{item.memberFullName}</strong><span>{item.memberEmail}</span></td>
                    <td>{item.packageName}</td>
                    <td>{formatDate(item.startDate)}</td>
                    <td>{formatDate(item.endDate)}</td>
                    <td><strong className={`days-remaining ${severity}`}>{item.daysRemaining} ngày</strong></td>
                    <td><span className={`expiry-badge ${severity}`}>{getExpiryLabel(item.daysRemaining)}</span></td>
                </tr>;
            })}</tbody>
        </table>
    </div>;
}
