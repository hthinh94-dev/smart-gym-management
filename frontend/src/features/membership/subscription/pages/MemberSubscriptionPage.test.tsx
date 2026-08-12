import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { MemberSubscriptionPage } from "./MemberSubscriptionPage";

const mocks = vi.hoisted(() => ({
    getCurrentMemberSubscription: vi.fn(),
    createMemberSubscription: vi.fn(),
    createRenewalRequest: vi.fn(),
    cancelPendingSubscription: vi.fn(),
    cancelPendingRenewal: vi.fn(),
    getMembershipPackages: vi.fn(),
    SubscriptionApiErrorMock: class extends Error {
        errorCode: string;
        details: Record<string, unknown>;

        constructor(response: { errorCode: string; message: string; details?: Record<string, unknown> }) {
            super(response.message);
            this.name = "MemberSubscriptionApiError";
            this.errorCode = response.errorCode;
            this.details = response.details ?? {};
        }
    },
}));

vi.mock("../api/memberSubscriptionApi", () => ({
    MemberSubscriptionApiError: mocks.SubscriptionApiErrorMock,
    getCurrentMemberSubscription: mocks.getCurrentMemberSubscription,
    createMemberSubscription: mocks.createMemberSubscription,
    createRenewalRequest: mocks.createRenewalRequest,
    cancelPendingSubscription: mocks.cancelPendingSubscription,
    cancelPendingRenewal: mocks.cancelPendingRenewal,
}));
vi.mock("../../api/membershipPackageApi", () => ({ getMembershipPackages: mocks.getMembershipPackages }));

const packages = [{ id: 2, name: "Gói Tiêu Chuẩn", durationMonths: 3, price: 1200000, description: "Lịch tập cơ bản" }];
const active = { subscriptionId: 4, memberId: 8, packageId: 2, packageName: "Gói Tiêu Chuẩn", status: "ACTIVE", startDate: "2026-08-08", endDate: "2026-11-06", daysRemaining: 90, approvedAt: "2026-08-08T09:00:00Z" };

function apiError(errorCode: string, details: Record<string, unknown> = {}) {
    return new mocks.SubscriptionApiErrorMock({ errorCode, message: "backend error", details });
}

function renderPage() {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    return render(<QueryClientProvider client={client}><MemberSubscriptionPage /></QueryClientProvider>);
}

beforeEach(() => {
    vi.clearAllMocks();
    mocks.getCurrentMemberSubscription.mockResolvedValue(active);
    mocks.getMembershipPackages.mockResolvedValue(packages);
    mocks.createMemberSubscription.mockResolvedValue({ subscriptionId: 9, memberId: 8, packageId: 2, packageName: "Gói Tiêu Chuẩn", price: 1200000, status: "PENDING", requestedAt: "2026-08-08T09:00:00Z" });
    mocks.createRenewalRequest.mockResolvedValue({ renewalRequestId: 12, renewalRequestStatus: "PENDING", activeSubscriptionId: 4, memberId: 8, packageId: 2, requestedAt: "2026-08-09T09:00:00Z" });
    mocks.cancelPendingSubscription.mockResolvedValue({ subscriptionId: 9, status: "CANCELLED", cancelledBy: "member@test.local", cancelledAt: "2026-08-09T10:00:00Z" });
    mocks.cancelPendingRenewal.mockResolvedValue({ renewalRequestId: 12, status: "CANCELLED", activeSubscriptionId: 4, cancelledBy: "member@test.local", cancelledAt: "2026-08-09T10:00:00Z" });
});

describe("MemberSubscriptionPage", () => {
    it("ẩn lựa chọn đăng ký khi Member đã có ACTIVE", async () => {
        renderPage();

        expect(await screen.findByText("Bạn đang có gói ACTIVE")).toBeInTheDocument();
        expect(screen.queryByRole("heading", { name: "Chọn gói tập phù hợp" })).not.toBeInTheDocument();
        expect(mocks.getMembershipPackages).not.toHaveBeenCalled();
    });

    it("cho phép tạo đăng ký mới và hiển thị snapshot PENDING", async () => {
        mocks.getCurrentMemberSubscription.mockRejectedValueOnce(apiError("SUB-005"));
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("radio", { name: /gói tiêu chuẩn/i }));
        await user.click(screen.getByRole("button", { name: "Đăng ký gói tập" }));

        expect(mocks.createMemberSubscription).toHaveBeenCalledWith(2);
        expect(await screen.findByText("Yêu cầu đang chờ duyệt")).toBeInTheDocument();
        expect(screen.getByText("PENDING")).toBeInTheDocument();
        expect(screen.getByText("Gói Tiêu Chuẩn")).toBeInTheDocument();
    });

    it("gửi renewal bằng chính subscription và package hiện hành", async () => {
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Gửi yêu cầu gia hạn" }));

        expect(mocks.createRenewalRequest).toHaveBeenCalledWith(4, 2);
        expect(await screen.findByText("Yêu cầu gia hạn đang PENDING")).toBeInTheDocument();
        expect(screen.getByText("Gói Tiêu Chuẩn")).toBeInTheDocument();
        expect(screen.queryByRole("button", { name: "Gửi yêu cầu gia hạn" })).not.toBeInTheDocument();
    });

    it("xác nhận trước khi hủy đăng ký PENDING và chỉ gửi một request", async () => {
        mocks.getCurrentMemberSubscription.mockRejectedValueOnce(apiError("SUB-005"));
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("radio", { name: /gói tiêu chuẩn/i }));
        await user.click(screen.getByRole("button", { name: "Đăng ký gói tập" }));
        await user.click(await screen.findByRole("button", { name: "Hủy yêu cầu đăng ký" }));
        expect(screen.getByRole("dialog", { name: "Xác nhận hủy yêu cầu" })).toBeInTheDocument();
        await user.click(screen.getByRole("button", { name: "Xác nhận hủy" }));

        expect(mocks.cancelPendingSubscription).toHaveBeenCalledOnce();
        expect(mocks.cancelPendingSubscription).toHaveBeenCalledWith(9);
    });

    it("hủy renewal PENDING nhưng vẫn giữ gói ACTIVE", async () => {
        const user = userEvent.setup();
        renderPage();
        await user.click(await screen.findByRole("button", { name: "Gửi yêu cầu gia hạn" }));
        await user.click(await screen.findByRole("button", { name: "Hủy yêu cầu gia hạn" }));
        await user.click(screen.getByRole("button", { name: "Xác nhận hủy" }));

        expect(mocks.cancelPendingRenewal).toHaveBeenCalledWith(12);
        expect(screen.getByText("Gói Tiêu Chuẩn")).toBeInTheDocument();
    });

    it.each([
        ["SUB-003", "Gói tập hiện hành đã ngừng hoạt động"],
        ["VAL-001", "Gói gia hạn không khớp với gói hiện hành"],
        ["SUB-005", "Gói ACTIVE không còn hiệu lực"],
    ])("hiển thị lỗi renewal %s và không làm mất gói hiện hành", async (code, message) => {
        mocks.createRenewalRequest.mockRejectedValueOnce(apiError(code));
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Gửi yêu cầu gia hạn" }));

        expect(await screen.findByRole("alert")).toHaveTextContent(message);
        expect(screen.getByText("Gói Tiêu Chuẩn")).toBeInTheDocument();
    });

    it("chuyển sang PENDING khi backend báo đã có renewal SUB-006", async () => {
        mocks.createRenewalRequest.mockRejectedValueOnce(apiError("SUB-006", { pendingRenewalRequestId: 18 }));
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Gửi yêu cầu gia hạn" }));

        expect(await screen.findByText("Yêu cầu gia hạn đang PENDING")).toBeInTheDocument();
        expect(screen.queryByRole("button", { name: "Gửi yêu cầu gia hạn" })).not.toBeInTheDocument();
    });

    it.each([
        ["SUB-004", "Bạn đang có một gói ACTIVE"],
        ["SUB-006", "Bạn đã có một yêu cầu đăng ký đang chờ xử lý"],
    ])("hiển thị trạng thái nghiệp vụ đăng ký mới %s", async (code, message) => {
        mocks.getCurrentMemberSubscription.mockRejectedValueOnce(apiError("SUB-005"));
        mocks.createMemberSubscription.mockRejectedValueOnce(apiError(code));
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("radio", { name: /gói tiêu chuẩn/i }));
        await user.click(screen.getByRole("button", { name: "Đăng ký gói tập" }));

        if (code === "SUB-006") {
            expect(await screen.findByText("Yêu cầu đang chờ duyệt")).toBeInTheDocument();
            expect(screen.getByText(/không thể tạo yêu cầu thứ hai/i)).toBeInTheDocument();
        } else {
            expect(await screen.findByRole("alert")).toHaveTextContent(message);
        }
    });
});
