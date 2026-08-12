import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { getMembershipPackages } from "../../api/membershipPackageApi";
import {
    MemberSubscriptionApiError,
    createMemberSubscription,
    createRenewalRequest,
    getCurrentMemberSubscription,
    cancelPendingSubscription,
    cancelPendingRenewal,
} from "../api/memberSubscriptionApi";
import { PackageSelectList } from "../components/PackageSelectList";
import { SubscriptionStatus } from "../components/SubscriptionStatus";
import type { PendingMemberSubscription, PendingRenewalState } from "../types/memberSubscription.types";

const CURRENT_SUBSCRIPTION_KEY = ["member-current-subscription"] as const;
const PENDING_SUBSCRIPTION_KEY = ["member-pending-subscription"] as const;
const PENDING_RENEWAL_KEY = ["member-pending-renewal"] as const;

export function memberSubscriptionErrorMessage(error: unknown, context: "registration" | "renewal" = "registration") {
    if (!(error instanceof MemberSubscriptionApiError)) return "Không thể thực hiện thao tác lúc này";
    const common: Record<string, string> = {
        "SUB-002": "Không tìm thấy gói tập, vui lòng chọn lại",
        "ACC-004": "Tài khoản đang bị khóa",
        "ACC-005": "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại",
        "ACC-006": "Tài khoản đã bị vô hiệu hóa",
        "AUTH-002": "Tài khoản không có quyền thực hiện thao tác này",
        "NETWORK-001": "Không thể kết nối đến hệ thống, vui lòng thử lại",
        "CON-001": "Dữ liệu vừa được cập nhật ở nơi khác, vui lòng tải lại",
        "SYS-001": "Phản hồi hệ thống không đúng contract",
    };
    const registration: Record<string, string> = {
        "SUB-003": "Gói tập đã ngừng hoạt động, vui lòng chọn gói khác",
        "SUB-004": "Bạn đang có một gói ACTIVE nên không thể đăng ký gói mới",
        "SUB-005": "Bạn chưa có gói ACTIVE",
        "SUB-006": "Bạn đã có một yêu cầu đăng ký đang chờ xử lý",
        "VAL-001": "Thông tin đăng ký gói tập không hợp lệ",
    };
    const renewal: Record<string, string> = {
        "SUB-003": "Gói tập hiện hành đã ngừng hoạt động nên không thể gia hạn",
        "SUB-005": "Gói ACTIVE không còn hiệu lực hoặc không thuộc tài khoản của bạn",
        "SUB-006": "Yêu cầu gia hạn đang chờ quản trị viên xử lý",
        "VAL-001": "Gói gia hạn không khớp với gói hiện hành",
    };
    return (context === "renewal" ? renewal : registration)[error.errorCode]
        ?? common[error.errorCode]
        ?? error.message.replace(/[.]+$/, "");
}

function isNoCurrentSubscription(error: unknown) {
    return error instanceof MemberSubscriptionApiError && error.errorCode === "SUB-005";
}

function isPendingRenewalConflict(error: unknown) {
    return error instanceof MemberSubscriptionApiError && error.errorCode === "SUB-006";
}

export function MemberSubscriptionPage() {
    const client = useQueryClient();
    const [selectedPackageId, setSelectedPackageId] = useState<number>();
    const [pendingDurationMonths, setPendingDurationMonths] = useState<number>();
    const [pendingRegistrationId, setPendingRegistrationId] = useState<number>();
    const [cancelTarget, setCancelTarget] = useState<"registration" | "renewal">();
    const [registrationError, setRegistrationError] = useState<string>();
    const [hasPendingRegistration, setHasPendingRegistration] = useState(false);
    const currentQuery = useQuery({
        queryKey: CURRENT_SUBSCRIPTION_KEY,
        queryFn: getCurrentMemberSubscription,
        retry: false,
    });
    const packageQuery = useQuery({
        queryKey: ["member-active-packages"],
        queryFn: getMembershipPackages,
        enabled: currentQuery.isError && isNoCurrentSubscription(currentQuery.error),
        retry: false,
    });
    const activeSubscription = currentQuery.data;
    const pendingSubscription = client.getQueryData<PendingMemberSubscription>(PENDING_SUBSCRIPTION_KEY);
    const cachedRenewal = client.getQueryData<PendingRenewalState>(PENDING_RENEWAL_KEY);
    const pendingRenewal = activeSubscription && cachedRenewal?.activeSubscriptionId === activeSubscription.subscriptionId
        ? cachedRenewal
        : undefined;

    const createMutation = useMutation({
        mutationFn: (packageId: number) => createMemberSubscription(packageId),
        onSuccess: (value) => {
            client.setQueryData(PENDING_SUBSCRIPTION_KEY, value);
            setPendingDurationMonths(packageQuery.data?.find((item) => item.id === value.packageId)?.durationMonths);
            setPendingRegistrationId(value.subscriptionId);
            setRegistrationError(undefined);
            setHasPendingRegistration(false);
        },
        onError: (error: unknown) => {
            setRegistrationError(memberSubscriptionErrorMessage(error));
            setHasPendingRegistration(error instanceof MemberSubscriptionApiError && error.errorCode === "SUB-006");
            if (error instanceof MemberSubscriptionApiError && error.errorCode === "SUB-006") {
                const pendingId = error.details.pendingRequestId;
                if (typeof pendingId === "number") setPendingRegistrationId(pendingId);
            }
            if (error instanceof MemberSubscriptionApiError && error.errorCode === "SUB-004") {
                void currentQuery.refetch();
            }
        },
    });
    const renewalMutation = useMutation({
        mutationFn: () => activeSubscription
            ? createRenewalRequest(activeSubscription.subscriptionId, activeSubscription.packageId)
            : Promise.reject(new Error("Subscription chưa sẵn sàng")),
        onSuccess: (value) => {
            client.setQueryData<PendingRenewalState>(PENDING_RENEWAL_KEY, {
                activeSubscriptionId: value.activeSubscriptionId,
                renewalRequestId: value.renewalRequestId,
                requestedAt: value.requestedAt,
            });
        },
        onError: (error: unknown) => {
            if (!activeSubscription || !(error instanceof MemberSubscriptionApiError) || error.errorCode !== "SUB-006") return;
            const requestId = error.details.pendingRenewalRequestId;
            client.setQueryData<PendingRenewalState>(PENDING_RENEWAL_KEY, {
                activeSubscriptionId: activeSubscription.subscriptionId,
                renewalRequestId: typeof requestId === "number" ? requestId : undefined,
            });
        },
    });
    const cancellationMutation = useMutation({
        mutationFn: () => cancelTarget === "registration"
            ? pendingRegistrationId
                ? cancelPendingSubscription(pendingRegistrationId)
                : Promise.reject(new Error("Thiếu mã yêu cầu đăng ký"))
            : pendingRenewal?.renewalRequestId
                ? cancelPendingRenewal(pendingRenewal.renewalRequestId)
                : Promise.reject(new Error("Thiếu mã yêu cầu gia hạn")),
        onSuccess: () => {
            if (cancelTarget === "registration") {
                client.removeQueries({ queryKey: PENDING_SUBSCRIPTION_KEY });
                setHasPendingRegistration(false);
                setPendingRegistrationId(undefined);
            } else {
                client.removeQueries({ queryKey: PENDING_RENEWAL_KEY });
            }
            setCancelTarget(undefined);
            void currentQuery.refetch();
        },
    });

    const canChoosePackage = currentQuery.isError
        && isNoCurrentSubscription(currentQuery.error)
        && !pendingSubscription
        && !hasPendingRegistration;
    const renewalError = renewalMutation.isError && !isPendingRenewalConflict(renewalMutation.error)
        ? memberSubscriptionErrorMessage(renewalMutation.error, "renewal")
        : undefined;

    function handleRegistrationSubmit() {
        if (selectedPackageId === undefined || createMutation.isPending) return;
        setRegistrationError(undefined);
        createMutation.mutate(selectedPackageId);
    }

    return <main className="member-page subscription-page" id="main-content">
        <header className="member-page-heading">
            <div><p className="page-eyebrow">Gói tập</p><h1>Gói tập của tôi</h1><p>Theo dõi gói hiện hành, đăng ký mới hoặc gửi yêu cầu gia hạn đến quản trị viên</p></div>
        </header>

        {registrationError && !hasPendingRegistration && <div className="subscription-api-error subscription-page-error" role="alert">{registrationError}</div>}

        {currentQuery.isLoading && <div className="subscription-loading" role="status">Đang tải trạng thái gói tập</div>}
        {currentQuery.isError && !isNoCurrentSubscription(currentQuery.error) && <div className="subscription-api-error subscription-page-error" role="alert"><span>{memberSubscriptionErrorMessage(currentQuery.error)}</span><button type="button" onClick={() => void currentQuery.refetch()}>Thử lại</button></div>}
        {!currentQuery.isLoading && activeSubscription && <SubscriptionStatus
            current={activeSubscription}
            pendingRenewal={pendingRenewal}
            onRenew={() => renewalMutation.mutate()}
            isRenewing={renewalMutation.isPending}
            error={renewalError}
            onCancelPending={pendingRenewal ? () => setCancelTarget("renewal") : undefined}
            isCancelling={cancellationMutation.isPending && cancelTarget === "renewal"}
        />}
        {!currentQuery.isLoading && pendingSubscription && <SubscriptionStatus pending={pendingSubscription} pendingDurationMonths={pendingDurationMonths} onCancelPending={() => setCancelTarget("registration")} isCancelling={cancellationMutation.isPending && cancelTarget === "registration"} />}
        {!currentQuery.isLoading && hasPendingRegistration && <section className="subscription-status subscription-status-pending" aria-labelledby="pendingConflictTitle"><div className="subscription-status-heading"><div><p className="page-eyebrow">Yêu cầu đăng ký</p><h2 id="pendingConflictTitle">Yêu cầu đang chờ duyệt</h2></div><span className="subscription-badge pending">PENDING</span></div><p className="subscription-status-note">Bạn đã có một yêu cầu đăng ký gói mới đang chờ xử lý, không thể tạo yêu cầu thứ hai</p><button className="danger-action subscription-cancel-button" type="button" onClick={() => setCancelTarget("registration")} disabled={cancellationMutation.isPending}>{cancellationMutation.isPending && cancelTarget === "registration" ? "Đang hủy yêu cầu" : "Hủy yêu cầu đăng ký"}</button></section>}
        {canChoosePackage && packageQuery.isLoading && <div className="subscription-loading" role="status">Đang tải danh sách gói tập</div>}
        {canChoosePackage && packageQuery.isError && <div className="subscription-api-error subscription-page-error" role="alert"><span>Không thể tải danh sách gói tập đang hoạt động</span><button type="button" onClick={() => void packageQuery.refetch()}>Thử lại</button></div>}
        {canChoosePackage && packageQuery.data?.length === 0 && <section className="subscription-empty"><h2>Chưa có gói tập đang hoạt động</h2><p>Hiện chưa có gói nào đang mở đăng ký, vui lòng quay lại sau</p></section>}
        {canChoosePackage && packageQuery.data && packageQuery.data.length > 0 && <PackageSelectList
            packages={packageQuery.data}
            selectedPackageId={selectedPackageId}
            onSelect={setSelectedPackageId}
            onSubmit={handleRegistrationSubmit}
            isSubmitting={createMutation.isPending}
            error={registrationError}
        />}
        {cancelTarget && <div className="subscription-confirm-dialog" role="dialog" aria-modal="true" aria-labelledby="cancelSubscriptionTitle"><div className="subscription-confirm-panel"><h2 id="cancelSubscriptionTitle">Xác nhận hủy yêu cầu</h2><p>Yêu cầu sẽ chuyển sang CANCELLED và snapshot gói tập vẫn được giữ lại.</p><div><button type="button" className="secondary-action" onClick={() => setCancelTarget(undefined)} disabled={cancellationMutation.isPending}>Đóng</button><button type="button" className="danger-action" onClick={() => cancellationMutation.mutate()} disabled={cancellationMutation.isPending}>{cancellationMutation.isPending ? "Đang hủy" : "Xác nhận hủy"}</button></div>{cancellationMutation.isError && <p role="alert">Không thể hủy yêu cầu. Vui lòng tải lại trạng thái.</p>}</div></div>}
    </main>;
}
