import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useMemo, useState } from "react";
import {
    AdminSubscriptionsApiError,
    approveSubscription,
    cancelSubscription,
    cancelRenewalRequest,
    getAdminSubscriptions,
} from "../api/adminSubscriptionsApi";
import { ApproveSubscriptionDialog } from "../components/ApproveSubscriptionDialog";
import { CancelSubscriptionDialog } from "../components/CancelSubscriptionDialog";
import { SubscriptionRequestTable } from "../components/SubscriptionRequestTable";
import type { AdminSubscriptionRequest, SubscriptionRequestType } from "../types/adminSubscription.types";

const PAGE_SIZE = 20;

export function adminSubscriptionsQueryKey(page: number, requestType: SubscriptionRequestType | "", status: "PENDING" | "ACTIVE") {
    return ["admin-subscriptions", status, requestType || "ALL", page, PAGE_SIZE] as const;
}

function requestKey(item: AdminSubscriptionRequest) {
    return `${item.requestType}-${item.requestId}`;
}

export function adminSubscriptionErrorMessage(error: unknown) {
    if (!(error instanceof AdminSubscriptionsApiError)) {
        return "SYS-001 · Không thể xử lý yêu cầu, vui lòng thử lại";
    }
    const messages: Record<string, string> = {
        "SUB-003": "SUB-003 · Gói tập đã ngừng hoạt động nên không thể xử lý yêu cầu",
        "SUB-004": "SUB-004 · Hội viên đã có gói ACTIVE nên không thể duyệt đăng ký mới",
        "SUB-005": "SUB-005 · Subscription cần xử lý không còn tồn tại hoặc không còn hiệu lực",
        "SUB-006": "SUB-006 · Đã tồn tại một yêu cầu cùng loại đang chờ xử lý",
        "VAL-001": "VAL-001 · Yêu cầu không còn ở trạng thái PENDING hoặc dữ liệu không hợp lệ",
        "CON-001": "CON-001 · Dữ liệu vừa được cập nhật ở nơi khác, hãy tải lại danh sách",
        "ACC-004": "ACC-004 · Tài khoản quản trị đang bị khóa",
        "ACC-005": "ACC-005 · Phiên đăng nhập đã hết hạn",
        "ACC-006": "ACC-006 · Tài khoản quản trị đã bị vô hiệu hóa",
        "AUTH-002": "AUTH-002 · Tài khoản không có quyền xử lý yêu cầu",
        "NETWORK-001": "NETWORK-001 · Không thể kết nối đến hệ thống",
        "SYS-001": "SYS-001 · Phản hồi hệ thống không đúng contract",
    };
    return messages[error.errorCode] ?? `${error.errorCode} · ${error.message.replace(/[.]+$/, "")}`;
}

export function AdminSubscriptionsPage() {
    const queryClient = useQueryClient();
    const [page, setPage] = useState(0);
    const [requestType, setRequestType] = useState<SubscriptionRequestType | "">("");
    const [status, setStatus] = useState<"PENDING" | "ACTIVE">("PENDING");
    const [selected, setSelected] = useState<AdminSubscriptionRequest>();
    const [dialog, setDialog] = useState<"approve" | "cancel">();
    const [notice, setNotice] = useState("");
    const queryKey = useMemo(() => adminSubscriptionsQueryKey(page, requestType, status), [page, requestType, status]);
    const query = useQuery({
        queryKey,
        queryFn: () => getAdminSubscriptions({
            status,
            requestType: requestType || undefined,
            page,
            size: PAGE_SIZE,
        }),
        placeholderData: keepPreviousData,
    });
    const mutation = useMutation({
        mutationFn: ({ action, item }: { action: "approve" | "cancel"; item: AdminSubscriptionRequest }) => {
            if (action === "cancel") return item.requestType === "RENEWAL" ? cancelRenewalRequest(item.requestId) : cancelSubscription(item.requestId);
            return approveSubscription(item.requestId, item.requestType);
        },
        onSuccess: (_, variables) => {
            const successMessage = variables.action === "approve"
                ? "Đã duyệt yêu cầu gói tập"
                : variables.item.requestType === "RENEWAL"
                    ? "Đã hủy yêu cầu gia hạn"
                    : variables.item.status === "ACTIVE"
                        ? "Đã hủy gói đang hoạt động"
                        : "Đã hủy yêu cầu đăng ký";
            setNotice(successMessage);
            setSelected(undefined);
            setDialog(undefined);
            void queryClient.invalidateQueries({ queryKey: ["admin-subscriptions"] });
        },
    });
    const pageData = query.data;
    const pendingKey = mutation.isPending && mutation.variables ? requestKey(mutation.variables.item) : undefined;
    const mutationError = mutation.isError ? adminSubscriptionErrorMessage(mutation.error) : undefined;

    function openDialog(item: AdminSubscriptionRequest, nextDialog: "approve" | "cancel") {
        mutation.reset();
        setNotice("");
        setSelected(item);
        setDialog(nextDialog);
    }

    function closeDialog() {
        if (mutation.isPending) return;
        setDialog(undefined);
        setSelected(undefined);
        mutation.reset();
    }

    return <main className="admin-page admin-subscriptions-page" id="main-content">
        <header className="admin-page-heading">
            <div>
                <p className="page-eyebrow">Vận hành gói tập</p>
                <h1>Duyệt yêu cầu gói tập</h1>
                <p>Kiểm tra đăng ký mới và gia hạn trước khi cập nhật quyền lợi của hội viên</p>
            </div>
            <div className="result-count" aria-live="polite"><strong>{pageData?.totalElements ?? 0}</strong><span>{status === "ACTIVE" ? "Gói đang hoạt động" : "Yêu cầu chờ xử lý"}</span></div>
        </header>

        {notice && <div className="admin-notification admin-notification-success" role="status"><p>{notice}</p><button type="button" aria-label="Đóng thông báo" onClick={() => setNotice("")}>X</button></div>}
        {query.isError && <div className="admin-notification admin-notification-error" role="alert"><div><strong>Không tải được danh sách yêu cầu</strong><p>{adminSubscriptionErrorMessage(query.error)}</p></div><button type="button" onClick={() => void query.refetch()}>Thử lại</button></div>}

        <div className="admin-subscription-filters">
            <div className="admin-subscription-filter-group"><label htmlFor="subscriptionStatus">Trạng thái</label><select id="subscriptionStatus" value={status} onChange={(event) => {
                const nextStatus = event.target.value as "PENDING" | "ACTIVE";
                setStatus(nextStatus);
                if (nextStatus === "ACTIVE") setRequestType("");
                setPage(0);
            }}><option value="PENDING">Đang chờ xử lý</option><option value="ACTIVE">Đang hoạt động</option></select></div>
            <div className="admin-subscription-filter-group"><label htmlFor="subscriptionRequestType">Loại yêu cầu</label><select id="subscriptionRequestType" value={requestType} disabled={status === "ACTIVE"} onChange={(event) => {
                setRequestType(event.target.value as SubscriptionRequestType | "");
                setPage(0);
                setNotice("");
            }}>
                <option value="">Tất cả yêu cầu</option>
                <option value="NEW_SUBSCRIPTION">Đăng ký mới</option>
                <option value="RENEWAL">Gia hạn</option>
            </select></div>
        </div>

        {!query.isError && <SubscriptionRequestTable
            items={pageData?.content ?? []}
            isLoading={query.isLoading}
            pendingKey={pendingKey}
            onApprove={(item) => openDialog(item, "approve")}
            onCancel={(item) => openDialog(item, "cancel")}
        />}

        {!query.isError && <footer className="admin-pagination" aria-label="Phân trang yêu cầu gói tập">
            <p>Trang <strong>{(pageData?.currentPage ?? page) + 1}</strong> / <strong>{Math.max(pageData?.totalPages ?? 1, 1)}</strong></p>
            <div>
                <button type="button" disabled={page === 0 || query.isFetching} onClick={() => setPage((value) => value - 1)}>Trước</button>
                <button type="button" disabled={!pageData || page + 1 >= pageData.totalPages || query.isFetching} onClick={() => setPage((value) => value + 1)}>Sau</button>
            </div>
        </footer>}

        {selected && dialog === "approve" && <ApproveSubscriptionDialog
            item={selected}
            isPending={mutation.isPending}
            error={mutationError}
            onCancel={closeDialog}
            onConfirm={() => mutation.mutate({ action: "approve", item: selected })}
        />}
        {selected && dialog === "cancel" && <CancelSubscriptionDialog
            item={selected}
            isPending={mutation.isPending}
            error={mutationError}
            onCancel={closeDialog}
            onConfirm={() => mutation.mutate({ action: "cancel", item: selected })}
        />}
    </main>;
}
