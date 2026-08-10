import { getExpiryLabel, getExpirySeverity, type ExpiringSubscription } from "../../../membership/subscription/types/expiringSubscription.types";

const dateFormatter = new Intl.DateTimeFormat("vi-VN", { day: "2-digit", month: "2-digit", year: "numeric" });

function formatDate(value: string) {
    return dateFormatter.format(new Date(`${value}${value.length === 10 ? "T00:00:00" : ""}`));
}

export function PtMemberExpiryTable({ items }: { items: ExpiringSubscription[] }) {
    return <div className="expiry-table pt-expiry-table">
        <table>
            <thead><tr>
                <th>Hội viên được phân công</th>
                <th>Gói tập</th>
                <th>Thời gian hiệu lực</th>
                <th>Còn lại</th>
                <th>Mức cảnh báo</th>
            </tr></thead>
            <tbody>{items.map((item) => {
                const severity = getExpirySeverity(item.daysRemaining) ?? "early";
                return <tr key={item.subscriptionId}>
                    <td><strong>{item.memberFullName}</strong><span>{item.memberEmail}</span></td>
                    <td>{item.packageName}</td>
                    <td><span>{formatDate(item.startDate)}</span><small>đến</small><span>{formatDate(item.endDate)}</span></td>
                    <td><strong className={`days-remaining ${severity}`}>{item.daysRemaining} ngày</strong></td>
                    <td><span className={`expiry-badge ${severity}`}>{getExpiryLabel(item.daysRemaining)}</span></td>
                </tr>;
            })}</tbody>
        </table>
    </div>;
}
