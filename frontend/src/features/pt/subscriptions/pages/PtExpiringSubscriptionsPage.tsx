import { useQuery } from "@tanstack/react-query";
import { expiringSubscriptionsErrorMessage } from "../../../membership/subscription/api/expiringSubscriptionContract";
import { getPtExpiringSubscriptions } from "../api/ptExpiringSubscriptionsApi";
import { PtMemberExpiryTable } from "../components/PtMemberExpiryTable";

export function PtExpiringSubscriptionsPage() {
    const query = useQuery({
        queryKey: ["pt-expiring-subscriptions"],
        queryFn: getPtExpiringSubscriptions,
        retry: false,
    });

    return <main className="pt-page expiry-page" id="main-content">
        <header className="pt-page-heading">
            <div>
                <p className="page-eyebrow">Theo dõi hội viên</p>
                <h1>Hội viên cần theo dõi</h1>
                <p>Gói tập sắp hết hạn của các hội viên được phân công cho bạn</p>
            </div>
            <div className="result-count" aria-live="polite"><strong>{query.data?.length ?? 0}</strong><span>Hội viên sắp hết hạn</span></div>
        </header>

        <div className="expiry-policy-note">
            <strong>Danh sách chỉ đọc</strong>
            <span>Bạn chỉ xem dữ liệu do hệ thống phân công và không thể duyệt, hủy hoặc gia hạn gói tập tại đây</span>
        </div>

        {query.isLoading && <div className="pt-table-state" role="status"><h2>Đang tải hội viên được phân công</h2><p>Dữ liệu đang được đồng bộ từ hệ thống</p></div>}
        {query.isError && <div className="pt-notification-error" role="alert"><div><strong>Không tải được danh sách hội viên</strong><p>{expiringSubscriptionsErrorMessage(query.error)}</p></div><button type="button" onClick={() => void query.refetch()}>Thử lại</button></div>}
        {query.isSuccess && query.data.length === 0 && <div className="pt-table-state"><h2>Chưa có hội viên cần theo dõi</h2><p>Không có gói tập nào trong chu kỳ nhắc 30 ngày</p></div>}
        {query.isSuccess && query.data.length > 0 && <PtMemberExpiryTable items={query.data} />}
    </main>;
}
