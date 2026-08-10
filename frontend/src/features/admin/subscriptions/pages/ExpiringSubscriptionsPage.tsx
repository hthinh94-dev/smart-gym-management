import { useQuery } from "@tanstack/react-query";
import { expiringSubscriptionsErrorMessage } from "../../../membership/subscription/api/expiringSubscriptionContract";
import { getAdminExpiringSubscriptions } from "../api/expiringSubscriptionsApi";
import { ExpiringSubscriptionTable } from "../components/ExpiringSubscriptionTable";

const WITHIN_DAYS = 30;

export function ExpiringSubscriptionsPage() {
    const query = useQuery({
        queryKey: ["admin-expiring-subscriptions", WITHIN_DAYS],
        queryFn: () => getAdminExpiringSubscriptions(WITHIN_DAYS),
        retry: false,
    });

    return <main className="admin-page expiry-page" id="main-content">
        <header className="admin-page-heading">
            <div>
                <p className="page-eyebrow">Theo dõi thời hạn</p>
                <h1>Gói tập sắp hết hạn</h1>
                <p>Danh sách toàn hệ thống trong 30 ngày tới, ưu tiên hội viên còn ít ngày nhất</p>
            </div>
            <div className="result-count" aria-live="polite"><strong>{query.data?.length ?? 0}</strong><span>Gói cần theo dõi</span></div>
        </header>

        <div className="expiry-policy-note">
            <strong>Chỉ theo dõi và nhắc hạn</strong>
            <span>Hệ thống không tự khóa tài khoản và quản trị viên không gia hạn thay hội viên tại trang này</span>
        </div>

        {query.isLoading && <div className="admin-table-state" role="status"><h2>Đang tải danh sách sắp hết hạn</h2><p>Dữ liệu đang được đồng bộ từ hệ thống</p></div>}
        {query.isError && <div className="admin-notification admin-notification-error" role="alert"><div><strong>Không tải được danh sách sắp hết hạn</strong><p>{expiringSubscriptionsErrorMessage(query.error)}</p></div><button type="button" onClick={() => void query.refetch()}>Thử lại</button></div>}
        {query.isSuccess && query.data.length === 0 && <div className="admin-table-state"><h2>Chưa có gói tập sắp hết hạn</h2><p>Không có hội viên nào trong chu kỳ nhắc 30 ngày</p></div>}
        {query.isSuccess && query.data.length > 0 && <ExpiringSubscriptionTable items={query.data} />}
    </main>;
}
